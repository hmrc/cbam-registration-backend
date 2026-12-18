/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.cbamregistrationbackend.services

import play.api.Logging
import uk.gov.hmrc.cbamregistrationbackend.connectors.SectorRetrievalConnector
import uk.gov.hmrc.cbamregistrationbackend.models.errors.InternalServerError
import uk.gov.hmrc.cbamregistrationbackend.models.sectorRetrieval.AllSectorInformation
import uk.gov.hmrc.cbamregistrationbackend.repositories.SectorInformationRepository
import uk.gov.hmrc.cbamregistrationbackend.types.ResultT
import uk.gov.hmrc.http.HeaderCarrier

import javax.inject.Inject
import scala.concurrent.ExecutionContext
import scala.util.control.NonFatal

class SectorInformationService @Inject() (
    connector: SectorRetrievalConnector,
    repository: SectorInformationRepository
)(implicit ec: ExecutionContext)
    extends Logging {

  private def refreshCache()(implicit hc: HeaderCarrier): ResultT[Unit] =
    for {
      _                 <- clearCacheT()
      sectorInformation <- connector.getAllSectorInformation().leftMap { error =>
                             logger.warn(
                               s"[SectorInformationService][refreshCache] Error getting sector information from HAWK: $error"
                             )
                             error
                           }
      _                 <- setCacheT(sectorInformation)
    } yield ()

  private def clearCacheT(): ResultT[Unit] =
    ResultT.fromFuture(
      repository
        .clear()
        .map(_ => Right(()))
        .recover { case NonFatal(e) =>
          logger.error(
            s"[SectorInformationService][refreshCache] Error clearing sector information cache: ${e.getMessage}"
          )
          Left(InternalServerError)
        }
    )

  private def setCacheT(sectorInformation: AllSectorInformation) =
    ResultT.fromFuture(
      repository
        .set(sectorInformation)
        .map(_ => Right(()))
        .recover { case NonFatal(e) =>
          logger.error(
            s"[SectorInformationService][refreshCache] Error caching sector information: ${e.getMessage}"
          )
          Left(InternalServerError)
        }
    )

  def getAllSectorInformation()(implicit hc: HeaderCarrier): ResultT[AllSectorInformation] = {
    def getFromCache: ResultT[Option[AllSectorInformation]] =
      ResultT.fromFuture(
        repository
          .get()
          .recover { case NonFatal(e) =>
            logger.error(
              s"[SectorInformationService][getAllSectorInformation] Error reading sector information from cache: ${e.getMessage}"
            )
            None
          }
          .map(Right(_))
      )

    getFromCache.flatMap {
      case Some(cachedSectorInformation) => ResultT.fromValue(cachedSectorInformation)
      case None                          =>
        refreshCache()
          .flatMap(_ => getFromCache)
          .subflatMap {
            case Some(sectorInformation) => Right(sectorInformation)
            case None                    =>
              logger.error(
                "[SectorInformationService][getAllSectorInformation] Sector information not found in cache after refresh"
              )
              Left(InternalServerError)
          }
    }
  }
}
