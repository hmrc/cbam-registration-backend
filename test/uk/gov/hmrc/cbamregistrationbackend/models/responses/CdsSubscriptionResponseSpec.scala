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

package uk.gov.hmrc.cbamregistrationbackend.models.responses

import play.api.libs.json.Json
import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase

class CdsSubscriptionResponseSpec extends SpecBase {

  "OrganisationContactDetails" should {

    "read from JSON" when {

      "all fields are populated" in {
        val json = Json.obj(
          "subscriptionDisplayResponse" -> Json.obj(
            "responseCommon" -> Json.obj(
              "statusText" -> "Optional status text from ETMP"
            ),
            "responseDetail" -> Json.obj(
              "contactInformation" -> Json.obj(
                "streetAndNumber" -> "18 Arundel Mews",
                "city"            -> "Worthing",
                "postalCode"      -> "BN11 5RG",
                "countryCode"     -> "GB",
                "emailAddress"    -> testEmail,
                "telephoneNumber" -> testPhone
              ),
              "CDSFullName"        -> "Donald Duck"
            )
          )
        )

        val model = cdsSubscriptionResponse()

        json.as[CdsSubscriptionResponse] mustBe model
      }

      "minimal fields are populated" in {
        val json = Json.obj(
          "subscriptionDisplayResponse" -> Json.obj(
            "responseCommon" -> Json.obj(
              "statusText" -> "Optional status text from ETMP"
            )
          )
        )

        val model = cdsSubscriptionResponse(None)

        json.as[CdsSubscriptionResponse] mustBe model
      }
    }

    "write to JSON" when {

      "all fields are populated" in {
        val model = cdsSubscriptionResponse()

        val expectedJson = Json.obj(
          "subscriptionDisplayResponse" -> Json.obj(
            "responseCommon" -> Json.obj(
              "statusText" -> "Optional status text from ETMP"
            ),
            "responseDetail" -> Json.obj(
              "contactInformation" -> Json.obj(
                "streetAndNumber" -> "18 Arundel Mews",
                "city"            -> "Worthing",
                "postalCode"      -> "BN11 5RG",
                "countryCode"     -> "GB",
                "emailAddress"    -> testEmail,
                "telephoneNumber" -> testPhone
              ),
              "CDSFullName"        -> "Donald Duck"
            )
          )
        )

        Json.toJson(model) mustBe expectedJson
      }

      "minimal fields are populated" in {
        val model = cdsSubscriptionResponse(None)

        val expectedJson = Json.obj(
          "subscriptionDisplayResponse" -> Json.obj(
            "responseCommon" -> Json.obj(
              "statusText" -> "Optional status text from ETMP"
            )
          )
        )

        Json.toJson(model) mustBe expectedJson
      }
    }
  }
}
