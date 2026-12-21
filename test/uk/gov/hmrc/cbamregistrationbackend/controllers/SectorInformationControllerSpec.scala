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

import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.{reset, times, verify, when}
import play.api.http.Status.*
import play.api.libs.json.Json
import play.api.mvc.Result
import play.api.test.Helpers.{contentAsJson, status}
import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase
import uk.gov.hmrc.cbamregistrationbackend.models.errors.{InternalServerError, JsonValidationError, NotFoundError}
import uk.gov.hmrc.cbamregistrationbackend.models.sectorRetrieval.Sector
import uk.gov.hmrc.cbamregistrationbackend.services.SectorInformationService
import uk.gov.hmrc.cbamregistrationbackend.types.ResultT

import scala.concurrent.Future

class SectorInformationControllerSpec extends SpecBase {

  val mockSectorInformationService: SectorInformationService = mock[SectorInformationService]

  val controller = new SectorInformationController(
    cc,
    mockSectorInformationService
  )

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockSectorInformationService)
  }

  private val serviceErrors = Seq(InternalServerError, JsonValidationError, NotFoundError)

  ".getSectors" must {
    "return 200 with the sector names" in {
      when(mockSectorInformationService.getAllSectorInformation()(any()))
        .thenReturn(ResultT.fromValue(testAllSectorInformation))

      val result: Future[Result] = controller.getSectors(fakeRequest)

      status(result)        mustBe OK
      contentAsJson(result) mustBe Json.arr("Aluminium", "Cement")

      verify(mockSectorInformationService, times(1)).getAllSectorInformation()(any())
    }

    "return 200 with an empty list when there are no sectors" in {
      when(mockSectorInformationService.getAllSectorInformation()(any()))
        .thenReturn(ResultT.fromValue(testAllSectorInformation.copy(sectors = Seq.empty)))

      val result: Future[Result] = controller.getSectors(fakeRequest)

      status(result)        mustBe OK
      contentAsJson(result) mustBe Json.arr()
    }

    serviceErrors.foreach { error =>
      s"return 500 when the service returns $error" in {
        when(mockSectorInformationService.getAllSectorInformation()(any()))
          .thenReturn(ResultT.fromError(error))

        val result: Future[Result] = controller.getSectors(fakeRequest)

        status(result) mustBe INTERNAL_SERVER_ERROR
      }
    }
  }

  ".getCommodities" must {
    "return 200 with the commodities for the requested sector" in {
      when(mockSectorInformationService.getAllSectorInformation()(any()))
        .thenReturn(ResultT.fromValue(testAllSectorInformation))

      val result: Future[Result] = controller.getCommodities("Cement")(fakeRequest)

      status(result)        mustBe OK
      contentAsJson(result) mustBe Json.toJson(Seq(testCementCommodity))

      verify(mockSectorInformationService, times(1)).getAllSectorInformation()(any())
    }

    "match the sector name ignoring case" in {
      when(mockSectorInformationService.getAllSectorInformation()(any()))
        .thenReturn(ResultT.fromValue(testAllSectorInformation))

      val result: Future[Result] = controller.getCommodities("aLUMINIUM")(fakeRequest)

      status(result)        mustBe OK
      contentAsJson(result) mustBe Json.toJson(Seq(testAluminiumCommodity))
    }

    "replace spaces in the requested sector name with hyphens before matching" in {
      val hyphenatedSector = Sector("Iron-and-steel", Seq(testAluminiumCommodity))

      when(mockSectorInformationService.getAllSectorInformation()(any()))
        .thenReturn(ResultT.fromValue(testAllSectorInformation.copy(sectors = Seq(hyphenatedSector))))

      val result: Future[Result] = controller.getCommodities("Iron and steel")(fakeRequest)

      status(result)        mustBe OK
      contentAsJson(result) mustBe Json.toJson(Seq(testAluminiumCommodity))
    }

    "return 404 when the requested sector name only matches a sector name containing spaces" in {
      val spacedSector = Sector("Iron and steel", Seq(testAluminiumCommodity))

      when(mockSectorInformationService.getAllSectorInformation()(any()))
        .thenReturn(ResultT.fromValue(testAllSectorInformation.copy(sectors = Seq(spacedSector))))

      val result: Future[Result] = controller.getCommodities("Iron and steel")(fakeRequest)

      status(result) mustBe NOT_FOUND
    }

    "return 404 when the sector does not exist" in {
      when(mockSectorInformationService.getAllSectorInformation()(any()))
        .thenReturn(ResultT.fromValue(testAllSectorInformation))

      val result: Future[Result] = controller.getCommodities("Unknown")(fakeRequest)

      status(result) mustBe NOT_FOUND
    }

    serviceErrors.foreach { error =>
      s"return 500 when the service returns $error" in {
        when(mockSectorInformationService.getAllSectorInformation()(any()))
          .thenReturn(ResultT.fromError(error))

        val result: Future[Result] = controller.getCommodities("Cement")(fakeRequest)

        status(result) mustBe INTERNAL_SERVER_ERROR
      }
    }
  }

  ".getCountryCodes" must {
    "return 200 with the country codes" in {
      when(mockSectorInformationService.getAllSectorInformation()(any()))
        .thenReturn(ResultT.fromValue(testAllSectorInformation))

      val result: Future[Result] = controller.getCountryCodes(fakeRequest)

      status(result)        mustBe OK
      contentAsJson(result) mustBe Json.toJson(testCountryCodes)

      verify(mockSectorInformationService, times(1)).getAllSectorInformation()(any())
    }

    serviceErrors.foreach { error =>
      s"return 500 when the service returns $error" in {
        when(mockSectorInformationService.getAllSectorInformation()(any()))
          .thenReturn(ResultT.fromError(error))

        val result: Future[Result] = controller.getCountryCodes(fakeRequest)

        status(result) mustBe INTERNAL_SERVER_ERROR
      }
    }
  }
}
