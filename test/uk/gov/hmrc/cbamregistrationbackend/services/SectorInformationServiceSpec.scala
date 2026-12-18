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
import org.mockito.Mockito
import org.mockito.Mockito.{never, reset, times, verify, when}
import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase
import uk.gov.hmrc.cbamregistrationbackend.connectors.SectorRetrievalConnector
import uk.gov.hmrc.cbamregistrationbackend.models.errors.{InternalServerError, JsonValidationError}
import uk.gov.hmrc.cbamregistrationbackend.repositories.SectorInformationRepository
import uk.gov.hmrc.cbamregistrationbackend.types.ResultT

import scala.concurrent.Future

class SectorInformationServiceSpec extends SpecBase {

  val mockConnector: SectorRetrievalConnector     = mock[SectorRetrievalConnector]
  val mockRepository: SectorInformationRepository = mock[SectorInformationRepository]

  val service = new SectorInformationService(mockConnector, mockRepository)

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockConnector, mockRepository)
  }

  private val mongoFailure = new RuntimeException("Mongo unavailable")

  private def stubEmptyCacheThenCached(): Unit =
    when(mockRepository.get())
      .thenReturn(Future.successful(None))
      .thenReturn(Future.successful(Some(testAllSectorInformation)))

  ".getAllSectorInformation" when {
    "the sector information is cached" must {
      "return the cached sector information without refreshing the cache" in {
        when(mockRepository.get()).thenReturn(Future.successful(Some(testAllSectorInformation)))

        service.getAllSectorInformation().value.futureValue mustBe Right(testAllSectorInformation)

        verify(mockRepository, times(1)).get()
        verify(mockRepository, never()).clear()
        verify(mockRepository, never()).set(any())
        verify(mockConnector, never()).getAllSectorInformation()(any())
      }
    }

    "nothing is cached" must {
      "clear the cache, retrieve the sector information, cache it, then return it from the cache" in {
        stubEmptyCacheThenCached()
        when(mockRepository.clear()).thenReturn(Future.successful(true))
        when(mockConnector.getAllSectorInformation()(any())).thenReturn(ResultT.fromValue(testAllSectorInformation))
        when(mockRepository.set(any())).thenReturn(Future.successful(true))

        service.getAllSectorInformation().value.futureValue mustBe Right(testAllSectorInformation)

        val order = Mockito.inOrder(mockRepository, mockConnector)
        order.verify(mockRepository).get()
        order.verify(mockRepository).clear()
        order.verify(mockConnector).getAllSectorInformation()(any())
        order.verify(mockRepository).set(eqTo(testAllSectorInformation))
        order.verify(mockRepository).get()
      }

      "return the connector error and not update the cache when the connector fails" in {
        when(mockRepository.get()).thenReturn(Future.successful(None))
        when(mockRepository.clear()).thenReturn(Future.successful(true))
        when(mockConnector.getAllSectorInformation()(any())).thenReturn(ResultT.fromError(JsonValidationError))

        service.getAllSectorInformation().value.futureValue mustBe Left(JsonValidationError)

        verify(mockRepository, times(1)).get()
        verify(mockRepository, times(1)).clear()
        verify(mockRepository, never()).set(any())
      }

      "return InternalServerError and not call the connector when clearing the cache fails" in {
        when(mockRepository.get()).thenReturn(Future.successful(None))
        when(mockRepository.clear()).thenReturn(Future.failed(mongoFailure))

        service.getAllSectorInformation().value.futureValue mustBe Left(InternalServerError)

        verify(mockConnector, never()).getAllSectorInformation()(any())
        verify(mockRepository, never()).set(any())
      }

      "return InternalServerError when updating the cache fails" in {
        when(mockRepository.get()).thenReturn(Future.successful(None))
        when(mockRepository.clear()).thenReturn(Future.successful(true))
        when(mockConnector.getAllSectorInformation()(any())).thenReturn(ResultT.fromValue(testAllSectorInformation))
        when(mockRepository.set(any())).thenReturn(Future.failed(mongoFailure))

        service.getAllSectorInformation().value.futureValue mustBe Left(InternalServerError)

        verify(mockRepository, times(1)).get()
      }

      "return InternalServerError when the cache is still empty after a successful refresh" in {
        when(mockRepository.get()).thenReturn(Future.successful(None))
        when(mockRepository.clear()).thenReturn(Future.successful(true))
        when(mockConnector.getAllSectorInformation()(any())).thenReturn(ResultT.fromValue(testAllSectorInformation))
        when(mockRepository.set(any())).thenReturn(Future.successful(true))

        service.getAllSectorInformation().value.futureValue mustBe Left(InternalServerError)

        verify(mockRepository, times(2)).get()
      }
    }

    "reading the cache fails after a successful refresh" must {
      "return InternalServerError" in {
        when(mockRepository.get())
          .thenReturn(Future.successful(None))
          .thenReturn(Future.failed(mongoFailure))
        when(mockRepository.clear()).thenReturn(Future.successful(true))
        when(mockConnector.getAllSectorInformation()(any())).thenReturn(ResultT.fromValue(testAllSectorInformation))
        when(mockRepository.set(any())).thenReturn(Future.successful(true))

        service.getAllSectorInformation().value.futureValue mustBe Left(InternalServerError)

        verify(mockRepository, times(2)).get()
        verify(mockRepository, times(1)).set(eqTo(testAllSectorInformation))
      }
    }

    "reading the cache fails" must {
      "treat the cache as empty and refresh it" in {
        when(mockRepository.get())
          .thenReturn(Future.failed(mongoFailure))
          .thenReturn(Future.successful(Some(testAllSectorInformation)))
        when(mockRepository.clear()).thenReturn(Future.successful(true))
        when(mockConnector.getAllSectorInformation()(any())).thenReturn(ResultT.fromValue(testAllSectorInformation))
        when(mockRepository.set(any())).thenReturn(Future.successful(true))

        service.getAllSectorInformation().value.futureValue mustBe Right(testAllSectorInformation)

        verify(mockRepository, times(1)).clear()
        verify(mockConnector, times(1)).getAllSectorInformation()(any())
        verify(mockRepository, times(1)).set(eqTo(testAllSectorInformation))
      }
    }
  }
}
