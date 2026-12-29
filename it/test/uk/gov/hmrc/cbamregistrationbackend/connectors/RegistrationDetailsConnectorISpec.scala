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

import com.github.tomakehurst.wiremock.client.WireMock.*
import org.scalatest.concurrent.{IntegrationPatience, ScalaFutures}
import org.scalatest.matchers.must.Matchers
import play.api.http.Status.{INTERNAL_SERVER_ERROR, NOT_FOUND, OK}
import uk.gov.hmrc.cbamregistrationbackend.itutil.ApplicationWithWiremock
import uk.gov.hmrc.cbamregistrationbackend.models.errors.{InternalServerError, JsonValidationError, NotFoundError}

class RegistrationDetailsConnectorISpec extends ApplicationWithWiremock
  with ScalaFutures
  with IntegrationPatience
  with Matchers {

  val connector: RegistrationDetailsConnector = app.injector.instanceOf[RegistrationDetailsConnector]

  ".getContactInformation" must {

    val testUrl = "/registration-details"

    val testErrorDetailJson: String =
      """{
        |  "errorCode": "503",
        |  "errorMessage": "Failure"
        |}""".stripMargin

    val testRegistrationDetailsJson: String =
      s"""{
         |  "cbamRef": "ABCDE1234567890"
         |}""".stripMargin

    "successfully retrieve the API response for a 200 OK" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(OK).withBody(testRegistrationDetailsJson))
      )

      val result = connector.getRegistrationDetails(testEori).value.futureValue
      result mustBe Right(testRegistrationDetails)
    }

    "return JsonValidationError if the API returns 200 but response cannot be parsed" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(OK).withBody("""{"incorrect": "structure"}"""))
      )

      val result = connector.getRegistrationDetails(testEori).value.futureValue
      result mustBe Left(JsonValidationError)
    }

    "return NotFoundError if the API returns 404" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(NOT_FOUND))
      )

      val result = connector.getRegistrationDetails(testEori).value.futureValue
      result mustBe Left(NotFoundError)
    }

    "return InternalServerError if the API returns an unexpected status" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(INTERNAL_SERVER_ERROR).withBody(testErrorDetailJson))
      )

      val result = connector.getRegistrationDetails(testEori).value.futureValue
      result mustBe Left(InternalServerError)
    }
  }
}

