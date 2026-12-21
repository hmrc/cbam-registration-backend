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

package uk.gov.hmrc.cbamregistrationbackend.services

import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{reset, times, verify, when}
import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase
import uk.gov.hmrc.cbamregistrationbackend.connectors.CdsSubscriptionConnector
import uk.gov.hmrc.cbamregistrationbackend.models.errors.{InternalServerError, JsonValidationError}
import uk.gov.hmrc.cbamregistrationbackend.models.responses.SubscriptionResponseDetail
import uk.gov.hmrc.cbamregistrationbackend.services.CdsContactDetailsService
import uk.gov.hmrc.cbamregistrationbackend.types.ResultT

class CdsContactDetailsServiceSpec extends SpecBase {

  val mockConnector: CdsSubscriptionConnector = mock[CdsSubscriptionConnector]

  val service = new CdsContactDetailsService(mockConnector)

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockConnector)
  }

  val responseDetail: SubscriptionResponseDetail =
    cdsSubscriptionResponse().subscriptionDisplayResponse.responseDetail.get

  ".getContactInformation" must {
    "return contact information when the API response contains responseDetail" in {
      when(mockConnector.getContactInformation(any())(any()))
        .thenReturn(ResultT.fromValue(cdsSubscriptionResponse()))

      val result = service.getContactInformation(testEori)

      result.value.futureValue mustBe Right(responseDetail)

      verify(mockConnector, times(1)).getContactInformation(eqTo(testEori))(any())
    }

    "return InternalServerError when the API response has no responseDetail (business error)" in {
      when(mockConnector.getContactInformation(any())(any()))
        .thenReturn(ResultT.fromValue(cdsSubscriptionResponse(maybeContactInfo = None)))

      val result = service.getContactInformation(testEori)

      result.value.futureValue mustBe Left(InternalServerError)

      verify(mockConnector, times(1)).getContactInformation(eqTo(testEori))(any())
    }

    "return an error when the connector returns an error" in {
      when(mockConnector.getContactInformation(any())(any())).thenReturn(ResultT.fromError(JsonValidationError))

      val result = service.getContactInformation(testEori)

      result.value.futureValue mustBe Left(JsonValidationError)

      verify(mockConnector, times(1)).getContactInformation(eqTo(testEori))(any())
    }
  }
}
