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
import uk.gov.hmrc.cbamregistrationbackend.controllers.actions.{AuthorisedAction, CheckEoriAction}
import uk.gov.hmrc.cbamregistrationbackend.models.errors.NotFoundError
import uk.gov.hmrc.cbamregistrationbackend.services.CdsContactDetailsService
import uk.gov.hmrc.play.bootstrap.backend.controller.BackendController

import javax.inject.Inject
import scala.concurrent.ExecutionContext

class CdsContactDetailsController @Inject (
    cc: ControllerComponents,
    authorise: AuthorisedAction,
    checkEori: CheckEoriAction,
    cdsContactDetailsService: CdsContactDetailsService
)(implicit ec: ExecutionContext)
    extends BackendController(cc) {

  def getContactInformation(eori: String): Action[AnyContent] =
    (authorise andThen checkEori(eori)).async { implicit request =>
      cdsContactDetailsService.getContactInformation(eori).value.map {
        case Right(contactInformation) => Ok(Json.toJson(contactInformation))
        case Left(NotFoundError)       => NotFound
        case Left(_)                   => InternalServerError
      }
    }

}
