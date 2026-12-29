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

package uk.gov.hmrc.cbamregistrationbackend.controllers

import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{reset, times, verify, when}
import play.api.http.Status.{INTERNAL_SERVER_ERROR, NOT_FOUND, OK}
import play.api.libs.json.Json
import play.api.mvc.Result
import play.api.test.Helpers.{contentAsJson, status}
import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase
import uk.gov.hmrc.cbamregistrationbackend.connectors.RegistrationDetailsConnector
import uk.gov.hmrc.cbamregistrationbackend.models.errors.{InternalServerError, JsonValidationError, NotFoundError}
import uk.gov.hmrc.cbamregistrationbackend.types.ResultT

import scala.concurrent.Future

class RegistrationDetailsControllerSpec extends SpecBase {

  val mockRegistrationConnector: RegistrationDetailsConnector = mock[RegistrationDetailsConnector]

  val controller = new RegistrationDetailsController(
    cc,
    fakeAuthorisedAction,
    fakeCheckEoriAction,
    mockRegistrationConnector
  )

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockRegistrationConnector)
  }

  ".getRegistrationDetails" must {

    "return 200 with RegistrationDetails when returned by the connector" in {
      when(mockRegistrationConnector.getRegistrationDetails(any())(any()))
        .thenReturn(ResultT.fromValue(testRegistrationDetails))

      val result: Future[Result] = controller.getRegistrationDetails(testEori)(fakeRequest)

      status(result)        mustBe OK
      contentAsJson(result) mustBe Json.toJson(testRegistrationDetails)

      verify(mockRegistrationConnector, times(1)).getRegistrationDetails(eqTo(testEori))(any())
    }

    "return 404 when the connector returns NotFoundError" in {
      when(mockRegistrationConnector.getRegistrationDetails(any())(any()))
        .thenReturn(ResultT.fromError(NotFoundError))

      val result: Future[Result] = controller.getRegistrationDetails(testEori)(fakeRequest)

      status(result) mustBe NOT_FOUND

      verify(mockRegistrationConnector, times(1)).getRegistrationDetails(eqTo(testEori))(any())
    }

    "return 500 when the connector returns JsonValidationError" in {
      when(mockRegistrationConnector.getRegistrationDetails(any())(any()))
        .thenReturn(ResultT.fromError(JsonValidationError))

      val result: Future[Result] = controller.getRegistrationDetails(testEori)(fakeRequest)

      status(result) mustBe INTERNAL_SERVER_ERROR

      verify(mockRegistrationConnector, times(1)).getRegistrationDetails(eqTo(testEori))(any())
    }

    "return 500 when the connector returns InternalServerError" in {
      when(mockRegistrationConnector.getRegistrationDetails(any())(any()))
        .thenReturn(ResultT.fromError(InternalServerError))

      val result: Future[Result] = controller.getRegistrationDetails(testEori)(fakeRequest)

      status(result) mustBe INTERNAL_SERVER_ERROR

      verify(mockRegistrationConnector, times(1)).getRegistrationDetails(eqTo(testEori))(any())
    }
  }
}
