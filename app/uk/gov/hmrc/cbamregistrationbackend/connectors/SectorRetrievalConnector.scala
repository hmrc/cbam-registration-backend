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

package uk.gov.hmrc.cbamregistrationbackend.connectors

import play.api.Logging
import play.api.http.Status.*
import uk.gov.hmrc.cbamregistrationbackend.config.AppConfig
import uk.gov.hmrc.cbamregistrationbackend.models.errors.*
import uk.gov.hmrc.cbamregistrationbackend.models.sectorRetrieval.AllSectorInformation
import uk.gov.hmrc.cbamregistrationbackend.types.ResultT
import uk.gov.hmrc.http.HttpReads.Implicits.*
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{HeaderCarrier, HttpResponse, StringContextOps}

import javax.inject.Inject
import scala.concurrent.ExecutionContext
import scala.util.{Failure, Success, Try}

class SectorRetrievalConnector @Inject() (config: AppConfig, http: HttpClientV2)(implicit ec: ExecutionContext)
    extends Logging {

  def getAllSectorInformation()(implicit hc: HeaderCarrier): ResultT[AllSectorInformation] =
    ResultT.fromFuture {
      http
        .get(url"${config.sectorInformationUrl}")
        .execute[HttpResponse]
        .map { httpResponse =>
          httpResponse.status match {
            case OK          =>
              Try(httpResponse.json.as[AllSectorInformation]) match {
                case Success(response) => Right(response)
                case Failure(_)        =>
                  logger.error(
                    "[SectorRetrievalConnector][getAllSectorInformation] Error parsing response as AllSectorInformation"
                  )
                  Left(JsonValidationError)
              }
            case otherStatus =>
              logger.error(
                s"[SectorRetrievalConnector][getAllSectorInformation] Unexpected response with status $otherStatus"
              )
              Left(InternalServerError)
          }
        }
    }
}
