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

import play.api.libs.json.*
import play.api.mvc.{Action, AnyContent, ControllerComponents}
import uk.gov.hmrc.cbamregistrationbackend.controllers.actions.AuthorisedAction
import uk.gov.hmrc.cbamregistrationbackend.services.SectorInformationService
import uk.gov.hmrc.play.bootstrap.backend.controller.BackendController

import javax.inject.Inject
import scala.concurrent.ExecutionContext

class SectorInformationController @Inject (
    cc: ControllerComponents,
    authorise: AuthorisedAction,
    sectorInformationService: SectorInformationService
)(implicit ec: ExecutionContext)
    extends BackendController(cc) {

  def getSectors: Action[AnyContent] = authorise.async { implicit request =>
    sectorInformationService.getAllSectorInformation().value.map {
      case Right(sectorInformation) => Ok(Json.toJson(sectorInformation.sectors.map(_.sectorName)))
      case Left(_)                  => InternalServerError
    }
  }

  def getCommodities(sectorName: String): Action[AnyContent] = authorise.async { implicit request =>
    sectorInformationService.getAllSectorInformation().value.map {
      case Right(sectorInformation) =>
        sectorInformation.sectors
          .find(_.sectorName.equalsIgnoreCase(sectorName.replace('-', ' ')))
          .fold(NotFound)(sector => Ok(Json.toJson(sector.commodities)))
      case Left(_)                  => InternalServerError
    }
  }

  def getCountryCodes: Action[AnyContent] = authorise.async { implicit request =>
    sectorInformationService.getAllSectorInformation().value.map {
      case Right(sectorInformation) => Ok(Json.toJson(sectorInformation.countryCodes))
      case Left(_)                  => InternalServerError
    }
  }

}
