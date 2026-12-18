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

package uk.gov.hmrc.cbamregistrationbackend.models.sectorRetrieval

import play.api.libs.json.{JsSuccess, Json}
import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase

import java.time.Instant

class CachedSectorInformationSpec extends SpecBase {

  "CachedSectorInformation" must {
    val cachedSectorInformation =
      CachedSectorInformation("sector-information", testAllSectorInformation, Instant.now(clock))

    val json = Json.obj(
      "_id"               -> "sector-information",
      "sectorInformation" -> Json.toJson(testAllSectorInformation),
      "lastUpdated"       -> Json.obj("$date" -> Json.obj("$numberLong" -> "1718118467838"))
    )

    "write to json, using _id and the Mongo date format" in {
      Json.toJson(cachedSectorInformation) mustBe json
    }

    "read from json" in {
      json.validate[CachedSectorInformation] mustBe JsSuccess(cachedSectorInformation)
    }

    "fail to read from json when _id is missing" in {
      (json - "_id").validate[CachedSectorInformation].isError mustBe true
    }

    "fail to read from json when lastUpdated is missing" in {
      (json - "lastUpdated").validate[CachedSectorInformation].isError mustBe true
    }
  }
}
