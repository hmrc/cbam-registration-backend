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

class SectorSpec extends SpecBase {

  "Sector" must {
    val json = Json.obj(
      "sectorName"  -> "Aluminium",
      "commodities" -> Json.arr(
        Json.obj(
          "commodityCode"        -> "7601100000",
          "commodityDescription" -> "Unwrought non-alloy aluminium",
          "defaultValue"         -> 3.25
        )
      )
    )

    "write to json" in {
      Json.toJson(testAluminiumSector) mustBe json
    }

    "read from json" in {
      json.validate[Sector] mustBe JsSuccess(testAluminiumSector)
    }

    "read from json with no commodities" in {
      (json + ("commodities" -> Json.arr())).validate[Sector] mustBe JsSuccess(Sector("Aluminium", Seq.empty))
    }

    "fail to read from json when sectorName is missing" in {
      (json - "sectorName").validate[Sector].isError mustBe true
    }

    "fail to read from json when commodities is missing" in {
      (json - "commodities").validate[Sector].isError mustBe true
    }
  }
}
