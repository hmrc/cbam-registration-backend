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

class CheckCredIdActionImpl(credId: String)(implicit val executionContext: ExecutionContext)
    extends ActionFilter[IdentifierRequest] {

  override protected def filter[A](request: IdentifierRequest[A]): Future[Option[Result]] =
    if (request.credId == credId) Future.successful(None)
    else Future.successful(Some(Unauthorized("credId does not match")))
}

class CheckCredIdAction @Inject() (implicit val executionContext: ExecutionContext) {
  def apply(credId: String): ActionFilter[IdentifierRequest] =
    new CheckCredIdActionImpl(credId)
}
