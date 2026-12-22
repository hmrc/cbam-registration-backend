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

package uk.gov.hmrc.cbamregistrationbackend.controllers.actions

import play.api.mvc.Result
import play.api.test.Helpers.*
import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase
import uk.gov.hmrc.cbamregistrationbackend.models.requests.IdentifierRequest

import scala.concurrent.Future

class CheckEoriActionSpec extends SpecBase {

  class Harness(eori: String) extends CheckEoriActionImpl(eori) {
    def callFilter[A](request: IdentifierRequest[A]): Future[Option[Result]] = filter(request)
  }

  private def identifierRequest(eori: Option[String]): IdentifierRequest[_] =
    IdentifierRequest(fakeRequest, testCredId, eori)

  "CheckEoriAction" must {

    "return None to let the request continue" when {
      "the EORI in the request matches the expected EORI" in {
        val action  = new Harness(testEori)
        val request = identifierRequest(Some(testEori))

        val result = action.callFilter(request).futureValue

        result mustBe None
      }
    }

    "block the request and return Unauthorized" when {
      "the EORI is missing from the request" in {
        val action  = new Harness(testEori)
        val request = identifierRequest(None)

        val result = action.callFilter(request).futureValue

        result mustBe defined

        val unauthorizedResult = Future.successful(result.get)

        status(unauthorizedResult)          mustEqual UNAUTHORIZED
        contentAsString(unauthorizedResult) mustEqual "EORI missing or does not match"
      }

      "the EORI in the request does not match the expected EORI" in {
        val action  = new Harness(testEori)
        val request = identifierRequest(Some("different-eori"))

        val result = action.callFilter(request).futureValue

        result mustBe defined

        val unauthorizedResult = Future.successful(result.get)

        status(unauthorizedResult)          mustEqual UNAUTHORIZED
        contentAsString(unauthorizedResult) mustEqual "EORI missing or does not match"
      }
    }
  }
}
