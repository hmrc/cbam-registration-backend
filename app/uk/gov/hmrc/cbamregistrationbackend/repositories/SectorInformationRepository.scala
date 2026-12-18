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

package uk.gov.hmrc.cbamregistrationbackend.repositories

import org.mongodb.scala.model.*
import uk.gov.hmrc.cbamregistrationbackend.config.AppConfig
import uk.gov.hmrc.cbamregistrationbackend.models.sectorRetrieval.{AllSectorInformation, CachedSectorInformation}
import uk.gov.hmrc.mongo.MongoComponent
import uk.gov.hmrc.mongo.play.json.PlayMongoRepository
import uk.gov.hmrc.cbamregistrationbackend.utils.Extensions.mapFutOpt

import java.time.{Clock, Instant}
import java.util.concurrent.TimeUnit
import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class SectorInformationRepository @Inject() (
    mongoComponent: MongoComponent,
    appConfig: AppConfig,
    clock: Clock
)(implicit ec: ExecutionContext)
    extends PlayMongoRepository[CachedSectorInformation](
      collectionName = "sector-information",
      mongoComponent = mongoComponent,
      domainFormat = CachedSectorInformation.format,
      indexes = Seq(
        IndexModel(
          Indexes.ascending("lastUpdated"),
          IndexOptions()
            .name("lastUpdatedIdx")
            .expireAfter(appConfig.sectorInformationCacheTimeToLiveInSeconds, TimeUnit.SECONDS)
        )
      ),
      replaceIndexes = true
    ) {

  private val cacheId: String = "sector-information"

  private val byCacheId = Filters.equal("_id", cacheId)

  def get(): Future[Option[AllSectorInformation]] =
    collection
      .find(byCacheId)
      .headOption()
      .mapFutOpt(_.sectorInformation)

  def set(sectorInformation: AllSectorInformation): Future[Boolean] =
    collection
      .replaceOne(
        filter = byCacheId,
        replacement = CachedSectorInformation(cacheId, sectorInformation, Instant.now(clock)),
        options = ReplaceOptions().upsert(true)
      )
      .toFuture()
      .map(_.wasAcknowledged())

  def clear(): Future[Boolean] =
    collection
      .deleteMany(Filters.empty())
      .toFuture()
      .map(_ => true)
}
