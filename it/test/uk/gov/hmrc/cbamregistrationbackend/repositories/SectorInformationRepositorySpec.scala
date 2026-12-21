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

import org.mockito.Mockito.when
import org.mongodb.scala.ObservableFuture
import org.scalatest.OptionValues
import org.scalatest.concurrent.{IntegrationPatience, ScalaFutures}
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.mockito.MockitoSugar
import uk.gov.hmrc.cbamregistrationbackend.base.TestData
import uk.gov.hmrc.cbamregistrationbackend.config.AppConfig
import uk.gov.hmrc.cbamregistrationbackend.models.sectorRetrieval.{AllSectorInformation, CachedSectorInformation}
import uk.gov.hmrc.mongo.test.DefaultPlayMongoRepositorySupport

import java.time.temporal.ChronoUnit
import java.time.{Clock, Instant, ZoneId}
import scala.concurrent.ExecutionContext
import scala.jdk.CollectionConverters.*

class SectorInformationRepositorySpec
    extends AnyWordSpec
    with Matchers
    with DefaultPlayMongoRepositorySupport[CachedSectorInformation]
    with ScalaFutures
    with IntegrationPatience
    with OptionValues
    with MockitoSugar
    with TestData {

  private val instant: Instant = Instant.now.truncatedTo(ChronoUnit.MILLIS)
  private val stubClock: Clock = Clock.fixed(instant, ZoneId.systemDefault)

  private val cacheId = "sector-information"

  private val timeToLiveInSeconds = 2592000L

  private val mockAppConfig = mock[AppConfig]
  when(mockAppConfig.sectorInformationCacheTimeToLiveInSeconds) thenReturn timeToLiveInSeconds

  implicit val ec: ExecutionContext = scala.concurrent.ExecutionContext.global

  protected override val repository: SectorInformationRepository = new SectorInformationRepository(
    mongoComponent = mongoComponent,
    appConfig = mockAppConfig,
    clock = stubClock
  )

  private val updatedSectorInformation: AllSectorInformation =
    testAllSectorInformation.copy(countryCodes = Seq("FR"))

  "SectorInformationRepository" must {
    "have a TTL index on lastUpdated using the configured time to live" in {
      val ttlIndex = repository.collection
        .listIndexes()
        .toFuture()
        .futureValue
        .find(_.get("name").exists(_.asString.getValue == "lastUpdatedIdx"))
        .value

      ttlIndex.get("key").value.asDocument.keySet.asScala         mustBe Set("lastUpdated")
      ttlIndex.get("expireAfterSeconds").value.asNumber.longValue mustBe timeToLiveInSeconds
    }
  }

  ".get" when {
    "sector information is cached" must {
      "return it" in {
        insert(CachedSectorInformation(cacheId, testAllSectorInformation, instant)).futureValue

        repository.get().futureValue.value mustBe testAllSectorInformation
      }
    }

    "nothing is cached" must {
      "return None" in {
        repository.get().futureValue must not be defined
      }
    }
  }

  ".set" when {
    "nothing is cached" must {
      "cache the sector information with the current time" in {
        repository.set(testAllSectorInformation).futureValue mustBe true

        findAll().futureValue mustBe Seq(CachedSectorInformation(cacheId, testAllSectorInformation, instant))
      }
    }

    "sector information is already cached" must {
      "replace it, leaving a single cached instance" in {
        insert(CachedSectorInformation(cacheId, testAllSectorInformation, Instant.ofEpochSecond(1))).futureValue

        repository.set(updatedSectorInformation).futureValue mustBe true

        findAll().futureValue mustBe Seq(CachedSectorInformation(cacheId, updatedSectorInformation, instant))
      }
    }

    "called repeatedly" must {
      "only ever hold a single cached instance" in {
        repository.set(testAllSectorInformation).futureValue
        repository.set(updatedSectorInformation).futureValue
        repository.set(testAllSectorInformation).futureValue

        count().futureValue                mustBe 1L
        repository.get().futureValue.value mustBe testAllSectorInformation
      }
    }
  }

  ".clear" must {
    "remove the cached sector information" in {
      insert(CachedSectorInformation(cacheId, testAllSectorInformation, instant)).futureValue

      repository.clear().futureValue mustBe true

      repository.get().futureValue must not be defined
    }

    "remove every document in the collection" in {
      insert(CachedSectorInformation(cacheId, testAllSectorInformation, instant)).futureValue
      insert(CachedSectorInformation("another-id", updatedSectorInformation, instant)).futureValue

      repository.clear().futureValue mustBe true

      count().futureValue mustBe 0L
    }

    "return true when nothing is cached" in {
      repository.clear().futureValue mustBe true
    }
  }
}
