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
import play.api.libs.json.Json
import uk.gov.hmrc.cbamregistrationbackend.itutil.ApplicationWithWiremock
import uk.gov.hmrc.cbamregistrationbackend.models.errors.{InternalServerError, JsonValidationError}

class SectorRetrievalConnectorISpec
    extends ApplicationWithWiremock
    with ScalaFutures
    with IntegrationPatience
    with Matchers {

  val connector: SectorRetrievalConnector = app.injector.instanceOf[SectorRetrievalConnector]

  ".getAllSectorInformation" must {

    val testUrl = "/sectors/information"

    "return the sector information for a 200 OK with a valid body" in {
      stubFor(
        get(urlEqualTo(testUrl))
          .willReturn(aResponse().withStatus(OK).withBody(Json.toJson(testAllSectorInformation).toString))
      )

      connector.getAllSectorInformation().value.futureValue mustBe Right(testAllSectorInformation)

      verify(1, getRequestedFor(urlEqualTo(testUrl)))
    }

    "return JsonValidationError for a 200 OK with an invalid body" in {
      stubFor(
        get(urlEqualTo(testUrl))
          .willReturn(aResponse().withStatus(OK).withBody("""{"sectors": "not a list"}"""))
      )

      connector.getAllSectorInformation().value.futureValue mustBe Left(JsonValidationError)
    }

    "return JsonValidationError for a 200 OK with a body that is not json" in {
      stubFor(
        get(urlEqualTo(testUrl))
          .willReturn(aResponse().withStatus(OK).withBody("not json"))
      )

      connector.getAllSectorInformation().value.futureValue mustBe Left(JsonValidationError)
    }

    Seq(BAD_REQUEST, NOT_FOUND, INTERNAL_SERVER_ERROR, SERVICE_UNAVAILABLE).foreach { status =>
      s"return InternalServerError for a $status response" in {
        stubFor(
          get(urlEqualTo(testUrl))
            .willReturn(aResponse().withStatus(status))
        )

        connector.getAllSectorInformation().value.futureValue mustBe Left(InternalServerError)
      }
    }
  }
}
