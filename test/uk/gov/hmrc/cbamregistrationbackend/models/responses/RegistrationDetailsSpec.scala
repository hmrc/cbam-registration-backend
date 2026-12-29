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

import play.api.libs.json.{JsObject, JsResultException, Json}
import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase

class RegistrationDetailsSpec extends SpecBase {

  val json: JsObject             = Json.obj("cbamRef" -> "ABCDE1234567890")
  val model: RegistrationDetails = testRegistrationDetails

  "RegistrationDetails" should {

    "read from JSON" in {
      json.as[RegistrationDetails] mustBe model
    }

    "fail to read from invalid JSON" in {
      intercept[JsResultException](Json.obj("randomInt" -> 110).as[RegistrationDetails])
    }

    "write to JSON" in {
      Json.toJson(model) mustBe json
    }
  }
}
