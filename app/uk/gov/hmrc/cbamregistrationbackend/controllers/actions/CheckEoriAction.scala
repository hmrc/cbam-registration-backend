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

package uk.gov.hmrc.cbamregistrationbackend.controllers.actions

import play.api.mvc.*
import play.api.mvc.Results.Unauthorized
import uk.gov.hmrc.cbamregistrationbackend.models.requests.IdentifierRequest

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class CheckEoriActionImpl(eori: String)(implicit val executionContext: ExecutionContext)
    extends ActionFilter[IdentifierRequest] {

  private val unauthorizedResponse: Future[Option[Result]] =
    Future.successful(Some(Unauthorized("EORI missing or does not match")))

  override protected def filter[A](request: IdentifierRequest[A]): Future[Option[Result]] =
    request.eori.fold(unauthorizedResponse) { eoriFromAuth =>
      if (eoriFromAuth == eori) Future.successful(None) else unauthorizedResponse
    }
}

class CheckEoriAction @Inject() (implicit val executionContext: ExecutionContext) {
  def apply(eori: String): ActionFilter[IdentifierRequest] =
    new CheckEoriActionImpl(eori)
}
