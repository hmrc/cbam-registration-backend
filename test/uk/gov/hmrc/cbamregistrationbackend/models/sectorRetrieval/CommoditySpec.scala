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

class CommoditySpec extends SpecBase {

  "Commodity" must {
    val json = Json.obj(
      "commodityCode"        -> "7601100000",
      "commodityDescription" -> "Unwrought non-alloy aluminium",
      "defaultValue"         -> 3.25
    )

    "write to json" in {
      Json.toJson(testAluminiumCommodity) mustBe json
    }

    "read from json" in {
      json.validate[Commodity] mustBe JsSuccess(testAluminiumCommodity)
    }

    "read from json when defaultValue is a whole number" in {
      (json + ("defaultValue" -> Json.toJson(3))).validate[Commodity] mustBe JsSuccess(
        testAluminiumCommodity.copy(defaultValue = 3)
      )
    }

    "fail to read from json when a field is missing" in {
      (json - "defaultValue").validate[Commodity].isError mustBe true
    }

    "fail to read from json when defaultValue is not a number" in {
      (json + ("defaultValue" -> Json.toJson("three"))).validate[Commodity].isError mustBe true
    }
  }
}
