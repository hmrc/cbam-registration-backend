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

class AllSectorInformationSpec extends SpecBase {

  "AllSectorInformation" must {
    val json = Json.obj(
      "sectors"      -> Json.arr(
        Json.obj(
          "sectorName"  -> "Aluminium",
          "commodities" -> Json.arr(
            Json.obj(
              "commodityCode"        -> "7601100000",
              "commodityDescription" -> "Unwrought non-alloy aluminium",
              "defaultValue"         -> 3.25
            )
          )
        ),
        Json.obj(
          "sectorName"  -> "Cement",
          "commodities" -> Json.arr(
            Json.obj(
              "commodityCode"        -> "2523100000",
              "commodityDescription" -> "Cement clinkers",
              "defaultValue"         -> 2.5
            )
          )
        )
      ),
      "countryCodes" -> Json.arr("AT", "BE", "UK")
    )

    "write to json" in {
      Json.toJson(testAllSectorInformation) mustBe json
    }

    "read from json" in {
      json.validate[AllSectorInformation] mustBe JsSuccess(testAllSectorInformation)
    }

    "fail to read from json when sectors is missing" in {
      (json - "sectors").validate[AllSectorInformation].isError mustBe true
    }

    "fail to read from json when countryCodes is missing" in {
      (json - "countryCodes").validate[AllSectorInformation].isError mustBe true
    }
  }
}
