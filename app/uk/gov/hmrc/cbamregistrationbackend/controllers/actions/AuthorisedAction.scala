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

import com.google.inject.Inject
import play.api.Logging
import play.api.mvc.*
import play.api.mvc.Results.Unauthorized
import uk.gov.hmrc.auth.core.*
import uk.gov.hmrc.auth.core.AffinityGroup.Organisation
import uk.gov.hmrc.auth.core.AuthProvider.GovernmentGateway
import uk.gov.hmrc.auth.core.CredentialStrength.strong
import uk.gov.hmrc.auth.core.retrieve.v2.Retrievals.{allEnrolments, credentials}
import uk.gov.hmrc.auth.core.retrieve.~
import uk.gov.hmrc.cbamregistrationbackend.config.AppConfig
import uk.gov.hmrc.cbamregistrationbackend.models.requests.IdentifierRequest
import uk.gov.hmrc.http.HeaderCarrier
import uk.gov.hmrc.play.bootstrap.backend.controller.BackendHeaderCarrierProvider

import scala.concurrent.{ExecutionContext, Future}

trait AuthorisedAction
    extends ActionBuilder[IdentifierRequest, AnyContent]
    with BackendHeaderCarrierProvider
    with ActionFunction[Request, IdentifierRequest]

class BaseAuthorisedAction @Inject() (
    override val authConnector: AuthConnector,
    config: AppConfig,
    val parser: BodyParsers.Default
)(implicit val executionContext: ExecutionContext)
    extends AuthorisedAction
    with AuthorisedFunctions
    with Logging {

  override def invokeBlock[A](request: Request[A], block: IdentifierRequest[A] => Future[Result]): Future[Result] = {
    implicit val headerCarrier: HeaderCarrier = hc(request)

    authorised(
      AuthProviders(GovernmentGateway)
        and CredentialStrength(strong)
        and Organisation
        and User
        and ConfidenceLevel.L50
    ).retrieve(credentials and allEnrolments) { case maybeCredentials ~ enrolments =>
      val credId: String            =
        getOrElseFailWithUnauthorised(maybeCredentials.map(_.providerId), "Unable to retrieve credId")
      val maybeEori: Option[String] =
        getOptIdentifierValue(enrolments, config.cbamEnrolmentKey, config.eoriIdentifierKey)
          .orElse(getOptIdentifierValue(enrolments, config.cdsEnrolmentKey, config.eoriIdentifierKey))

      block(IdentifierRequest(request, credId, maybeEori))
    } recover { case e: AuthorisationException =>
      logger.warn(s"[AuthorisedAction][invokeBlock] Failed to authorise request: $e")
      Unauthorized(s"Failed to authorise request: $e")
    }
  }

  private def getOptIdentifierValue(
      enrolments: Enrolments,
      enrolmentKey: String,
      identifierKey: String
  ): Option[String] =
    enrolments.getEnrolment(enrolmentKey).flatMap(_.getIdentifier(identifierKey)).map(_.value)

  private def getOrElseFailWithUnauthorised[T](o: Option[T], failureMessage: String): T =
    o.getOrElse {
      logger.warn(
        s"[AuthorisedAction][getOrElseFailWithUnauthorised] AuthorisedAction failed with error: $failureMessage"
      )
      throw AuthorisationException.fromString(failureMessage)
    }
}
