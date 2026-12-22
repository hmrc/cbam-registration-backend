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
import play.api.http.Status.*
import play.api.libs.json.Json
import play.api.mvc.Result
import play.api.test.Helpers.{contentAsJson, status}
import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase
import uk.gov.hmrc.cbamregistrationbackend.models.errors.{InternalServerError, JsonValidationError, NotFoundError}
import uk.gov.hmrc.cbamregistrationbackend.models.responses.SubscriptionResponseDetail
import uk.gov.hmrc.cbamregistrationbackend.services.CdsContactDetailsService
import uk.gov.hmrc.cbamregistrationbackend.types.ResultT

import scala.concurrent.Future

class CdsContactDetailsControllerSpec extends SpecBase {

  val mockCdsContactDetailsService: CdsContactDetailsService = mock[CdsContactDetailsService]

  val controller = new CdsContactDetailsController(
    cc,
    fakeAuthorisedAction,
    fakeCheckEoriAction,
    mockCdsContactDetailsService
  )

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockCdsContactDetailsService)
  }

  val responseDetail: SubscriptionResponseDetail =
    cdsSubscriptionResponse().subscriptionDisplayResponse.responseDetail.get

  ".getContactInformation" must {
    "return 200 with contact information when returned by the service" in {
      when(mockCdsContactDetailsService.getContactInformation(any())(any()))
        .thenReturn(ResultT.fromValue(responseDetail))

      val result: Future[Result] = controller.getContactInformation(testEori)(fakeRequest)

      status(result)        mustBe OK
      contentAsJson(result) mustBe Json.toJson(responseDetail)

      verify(mockCdsContactDetailsService, times(1)).getContactInformation(eqTo(testEori))(any())
    }

    "return 404 when the service returns NotFoundError" in {
      when(mockCdsContactDetailsService.getContactInformation(any())(any()))
        .thenReturn(ResultT.fromError(NotFoundError))

      val result: Future[Result] = controller.getContactInformation(testEori)(fakeRequest)

      status(result) mustBe NOT_FOUND

      verify(mockCdsContactDetailsService, times(1)).getContactInformation(eqTo(testEori))(any())
    }

    "return 500 when the service returns JsonValidationError" in {
      when(mockCdsContactDetailsService.getContactInformation(any())(any()))
        .thenReturn(ResultT.fromError(JsonValidationError))

      val result: Future[Result] = controller.getContactInformation(testEori)(fakeRequest)

      status(result) mustBe INTERNAL_SERVER_ERROR

      verify(mockCdsContactDetailsService, times(1)).getContactInformation(eqTo(testEori))(any())
    }

    "return 500 when the service returns InternalServerError" in {
      when(mockCdsContactDetailsService.getContactInformation(any())(any()))
        .thenReturn(ResultT.fromError(InternalServerError))

      val result: Future[Result] = controller.getContactInformation(testEori)(fakeRequest)

      status(result) mustBe INTERNAL_SERVER_ERROR

      verify(mockCdsContactDetailsService, times(1)).getContactInformation(eqTo(testEori))(any())
    }
  }
}
