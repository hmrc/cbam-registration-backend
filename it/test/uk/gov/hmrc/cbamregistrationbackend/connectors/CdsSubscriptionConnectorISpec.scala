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
import play.api.http.Status.*
import uk.gov.hmrc.cbamregistrationbackend.itutil.ApplicationWithWiremock
import uk.gov.hmrc.cbamregistrationbackend.models.errors.{InternalServerError, JsonValidationError, NotFoundError}
import uk.gov.hmrc.cbamregistrationbackend.models.responses.SubscriptionResponseCommon

class CdsSubscriptionConnectorISpec
    extends ApplicationWithWiremock
    with ScalaFutures
    with IntegrationPatience
    with Matchers {

  val connector: CdsSubscriptionConnector = app.injector.instanceOf[CdsSubscriptionConnector]

  ".getContactInformation" must {

    val testUrl = "/subscriptions/subscriptiondisplay/v1"

    val testErrorDetailJson: String =
      """{
        |  "errorDetail": {
        |    "errorCode": "400",
        |    "errorMessage": "Test Error Message",
        |    "source": "Test",
        |    "sourceFaultDetail": {
        |      "detail": [
        |        "Test Error Detail"
        |      ]
        |    },
        |    "timestamp": "2020-09-25T21:54:12.015Z",
        |    "correlationId": "1ae81b45-41b4-4642-ae1c-db1126900001"
        |  }
        |}""".stripMargin

    val testCdsSubscriptionResponseJson: String =
      s"""{
        |  "subscriptionDisplayResponse": {
        |    "responseCommon": {
        |      "status": "OK",
        |      "statusText": "Optional status text from ETMP",
        |      "processingDate": "2016-09-17T19:33:47Z",
        |      "returnParameters": [
        |        {
        |          "paramName": "POSITION",
        |          "paramValue": "LINK"
        |        }
        |      ]
        |    },
        |    "responseDetail": {
        |      "EORINo": "$testEori",
        |      "CDSFullName": "Donald Duck",
        |      "CDSEstablishmentAddress": {
        |        "streetAndNumber": "9 Mysore Road",
        |        "city": "London",
        |        "postalCode": "SW12 5RZ",
        |        "countryCode": "GB"
        |      },
        |      "typeOfLegalEntity": "0001",
        |      "contactInformation": {
        |        "personOfContact": "Daffy Duck",
        |        "streetAndNumber": "${testContactInformation.streetAndNumber}",
        |        "city": "${testContactInformation.city}",
        |        "postalCode": "${testContactInformation.postalCode.get}",
        |        "countryCode": "${testContactInformation.countryCode}",
        |        "telephoneNumber": "$testPhone",
        |        "faxNumber": "01702215002",
        |        "emailAddress": "$testEmail",
        |        "emailVerificationTimestamp": "2019-09-06T12:30:59Z"
        |      },
        |      "thirdCountryUniqueIdentificationNumber": [
        |        "321",
        |        "222"
        |      ],
        |      "consentToDisclosureOfPersonalData": "1",
        |      "shortName": "Robinson",
        |      "dateOfEstablishment": "1963-04-01",
        |      "typeOfPerson": "1",
        |      "principalEconomicActivity": "2000",
        |      "ETMP_Master_Indicator": true
        |    }
        |  }
        |}""".stripMargin

    "successfully retrieve the API response for a 200 OK with responseDetail" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("regime", matching("CDS"))
          .withQueryParam("acknowledgementReference", matching("[a-zA-Z0-9]{32}"))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(OK).withBody(testCdsSubscriptionResponseJson))
      )

      val result = connector.getContactInformation(testEori).value.futureValue
      result mustBe Right(cdsSubscriptionResponse())
    }

    "successfully retrieve the API response for a 200 OK without responseDetail (business error)" in {
      val testBusinessErrorResponseJson: String =
        """{
          |	"subscriptionDisplayResponse": {
          |		"responseCommon": {
          |			"status": "OK",
          |			"statusText":"005 - No form bundle found",
          |			"processingDate": "2016-08-17T19:33:47Z",
          |			"returnParameters": [{
          |				"paramName": "POSITION",
          |				"paramValue": "FAIL"
          |			}]
          |		}
          |	}
          |}""".stripMargin

      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("regime", matching("CDS"))
          .withQueryParam("acknowledgementReference", matching("[a-zA-Z0-9]{32}"))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(OK).withBody(testBusinessErrorResponseJson))
      )

      val result = connector.getContactInformation(testEori).value.futureValue
      result mustBe Right(
        cdsSubscriptionResponse(
          maybeContactInfo = None,
          responseCommon = SubscriptionResponseCommon(
            statusText = Some("005 - No form bundle found")
          )
        )
      )
    }

    "return JsonValidationError if the API returns 200 but response cannot be parsed" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("regime", matching("CDS"))
          .withQueryParam("acknowledgementReference", matching("[a-zA-Z0-9]{32}"))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(OK).withBody("""{"incorrect": "structure"}"""))
      )

      val result = connector.getContactInformation(testEori).value.futureValue
      result mustBe Left(JsonValidationError)
    }

    "return NotFoundError if the API returns 404 with ErrorDetail" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("regime", matching("CDS"))
          .withQueryParam("acknowledgementReference", matching("[a-zA-Z0-9]{32}"))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(NOT_FOUND).withBody(testErrorDetailJson))
      )

      val result = connector.getContactInformation(testEori).value.futureValue
      result mustBe Left(NotFoundError)
    }

    "return JsonValidationError if the API returns 404 but error response cannot be parsed" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("regime", matching("CDS"))
          .withQueryParam("acknowledgementReference", matching("[a-zA-Z0-9]{32}"))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(
            aResponse()
              .withStatus(NOT_FOUND)
              .withBody("""{
                          |  "errorDetail": {
                          |    "errorMessage": "Invalid json",
                          |  }
                          |}""".stripMargin)
          )
      )

      val result = connector.getContactInformation(testEori).value.futureValue
      result mustBe Left(JsonValidationError)
    }

    "return InternalServerError if the API returns 500 with ErrorDetail" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("regime", matching("CDS"))
          .withQueryParam("acknowledgementReference", matching("[a-zA-Z0-9]{32}"))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(INTERNAL_SERVER_ERROR).withBody(testErrorDetailJson))
      )

      val result = connector.getContactInformation(testEori).value.futureValue
      result mustBe Left(InternalServerError)
    }

    "return JsonValidationError if the API returns 500 but error response cannot be parsed" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("regime", matching("CDS"))
          .withQueryParam("acknowledgementReference", matching("[a-zA-Z0-9]{32}"))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(
            aResponse()
              .withStatus(INTERNAL_SERVER_ERROR)
              .withBody("""{
                  |  "errorDetail": {
                  |    "errorMessage": "Invalid json",
                  |  }
                  |}""".stripMargin)
          )
      )

      val result = connector.getContactInformation(testEori).value.futureValue
      result mustBe Left(JsonValidationError)
    }

    "return InternalServerError if the API returns 400" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("regime", matching("CDS"))
          .withQueryParam("acknowledgementReference", matching("[a-zA-Z0-9]{32}"))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(BAD_REQUEST))
      )

      val result = connector.getContactInformation(testEori).value.futureValue
      result mustBe Left(InternalServerError)
    }

    "return InternalServerError if the API returns 403" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("regime", matching("CDS"))
          .withQueryParam("acknowledgementReference", matching("[a-zA-Z0-9]{32}"))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(FORBIDDEN))
      )

      val result = connector.getContactInformation(testEori).value.futureValue
      result mustBe Left(InternalServerError)
    }

    "return InternalServerError if the API returns 405" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("regime", matching("CDS"))
          .withQueryParam("acknowledgementReference", matching("[a-zA-Z0-9]{32}"))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(METHOD_NOT_ALLOWED))
      )

      val result = connector.getContactInformation(testEori).value.futureValue
      result mustBe Left(InternalServerError)
    }

    "return InternalServerError if the API returns another unexpected status" in {
      stubFor(
        get(urlPathMatching(testUrl))
          .withQueryParam("regime", matching("CDS"))
          .withQueryParam("acknowledgementReference", matching("[a-zA-Z0-9]{32}"))
          .withQueryParam("EORI", matching(testEori))
          .willReturn(aResponse().withStatus(BAD_GATEWAY))
      )

      val result = connector.getContactInformation(testEori).value.futureValue
      result mustBe Left(InternalServerError)
    }
  }
}
