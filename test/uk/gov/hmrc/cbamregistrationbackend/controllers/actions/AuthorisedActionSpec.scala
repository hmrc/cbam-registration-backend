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

import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{reset, when}
import play.api.mvc.Results.Ok
import play.api.mvc.{BodyParsers, Request, Result}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.auth.core.*
import uk.gov.hmrc.auth.core.AffinityGroup.Organisation
import uk.gov.hmrc.auth.core.AuthProvider.GovernmentGateway
import uk.gov.hmrc.auth.core.CredentialStrength.strong
import uk.gov.hmrc.auth.core.retrieve.v2.Retrievals.{allEnrolments, credentials}
import uk.gov.hmrc.auth.core.retrieve.{~, Credentials}
import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase
import uk.gov.hmrc.cbamregistrationbackend.config.AppConfig
import uk.gov.hmrc.cbamregistrationbackend.models.requests.IdentifierRequest

import scala.concurrent.Future

class AuthorisedActionSpec extends SpecBase {
  val mockAuthConnector: AuthConnector       = mock[AuthConnector]
  val mockAppConfig: AppConfig               = mock[AppConfig]
  val defaultBodyParser: BodyParsers.Default = app.injector.instanceOf[BodyParsers.Default]

  val someCredentials  = Some(Credentials(testCredId, "GovernmentGateway"))
  val cbamEnrolmentKey = "HMRC-CBAM-ORG"
  val cdsEnrolmentKey  = "HMRC-CUS-ORG"
  val identifierKey    = "EORINumber"
  val state            = "Activated"
  val testContent      = "Test"

  val cdsAndCbamEnrolments: Enrolments = Enrolments(
    Set(
      Enrolment(cdsEnrolmentKey, Seq(EnrolmentIdentifier(identifierKey, testEori)), state),
      Enrolment(cbamEnrolmentKey, Seq(EnrolmentIdentifier(identifierKey, testEori)), state)
    )
  )
  val cdsEnrolment: Enrolments         = Enrolments(
    Set(Enrolment(cdsEnrolmentKey, Seq(EnrolmentIdentifier(identifierKey, testEori)), state))
  )
  val otherEoriEnrolment: Enrolments   = Enrolments(
    Set(Enrolment("HMRC-ATAR-ORG", Seq(EnrolmentIdentifier(identifierKey, testEori)), state))
  )
  val emptyEnrolments: Enrolments      = Enrolments(Set.empty[Enrolment])

  val authorisedAction =
    new BaseAuthorisedAction(mockAuthConnector, mockAppConfig, defaultBodyParser)

  val testAction: Request[_] => Future[Result] = { _ =>
    Future.successful(Ok(testContent))
  }

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockAuthConnector, mockAppConfig)
    when(mockAppConfig.cdsEnrolmentKey).thenReturn(cdsEnrolmentKey)
    when(mockAppConfig.cbamEnrolmentKey).thenReturn(cbamEnrolmentKey)
    when(mockAppConfig.eoriIdentifierKey).thenReturn(identifierKey)
  }

  "invokeBlock" must {
    "execute the block and return OK if authorised with no enrolments" in {
      when(
        mockAuthConnector.authorise(
          eqTo(
            AuthProviders(GovernmentGateway)
              and CredentialStrength(strong)
              and Organisation
              and User
              and ConfidenceLevel.L50
          ),
          eqTo(credentials and allEnrolments)
        )(any(), any())
      )
        .thenReturn(Future(new ~(someCredentials, emptyEnrolments)))

      val result: Future[Result] = authorisedAction.invokeBlock(
        FakeRequest(),
        { (request: IdentifierRequest[_]) =>
          request.credId mustBe testCredId
          request.eori   mustBe None
          Future.successful(Ok(testContent))
        }
      )

      status(result)          mustBe OK
      contentAsString(result) mustBe testContent
    }

    "execute the block and return OK if authorised with an enrolment but not CDS or CBAM" in {
      when(
        mockAuthConnector.authorise(
          eqTo(
            AuthProviders(GovernmentGateway)
              and CredentialStrength(strong)
              and Organisation
              and User
              and ConfidenceLevel.L50
          ),
          eqTo(credentials and allEnrolments)
        )(any(), any())
      )
        .thenReturn(Future(new ~(someCredentials, otherEoriEnrolment)))

      val result: Future[Result] = authorisedAction.invokeBlock(
        FakeRequest(),
        { (request: IdentifierRequest[_]) =>
          request.credId mustBe testCredId
          request.eori   mustBe None
          Future.successful(Ok(testContent))
        }
      )

      status(result)          mustBe OK
      contentAsString(result) mustBe testContent
    }

    "execute the block and return OK if authorised with a CDS enrolment only" in {
      when(
        mockAuthConnector.authorise(
          eqTo(
            AuthProviders(GovernmentGateway)
              and CredentialStrength(strong)
              and Organisation
              and User
              and ConfidenceLevel.L50
          ),
          eqTo(credentials and allEnrolments)
        )(any(), any())
      )
        .thenReturn(Future(new ~(someCredentials, cdsEnrolment)))

      val result: Future[Result] = authorisedAction.invokeBlock(
        FakeRequest(),
        { (request: IdentifierRequest[_]) =>
          request.credId mustBe testCredId
          request.eori   mustBe Some(testEori)
          Future.successful(Ok(testContent))
        }
      )

      status(result)          mustBe OK
      contentAsString(result) mustBe testContent
    }

    "execute the block and return OK if authorised with CDS and CBAM enrolments" in {
      when(
        mockAuthConnector.authorise(
          eqTo(
            AuthProviders(GovernmentGateway)
              and CredentialStrength(strong)
              and Organisation
              and User
              and ConfidenceLevel.L50
          ),
          eqTo(credentials and allEnrolments)
        )(any(), any())
      )
        .thenReturn(Future(new ~(someCredentials, cdsAndCbamEnrolments)))

      val result: Future[Result] = authorisedAction.invokeBlock(
        FakeRequest(),
        { (request: IdentifierRequest[_]) =>
          request.credId mustBe testCredId
          request.eori   mustBe Some(testEori)
          Future.successful(Ok(testContent))
        }
      )

      status(result)          mustBe OK
      contentAsString(result) mustBe testContent
    }

    "execute the block and return 401 Unauthorized if unable to get the credId" in {
      when(
        mockAuthConnector.authorise(
          eqTo(
            AuthProviders(GovernmentGateway)
              and CredentialStrength(strong)
              and Organisation
              and User
              and ConfidenceLevel.L50
          ),
          eqTo(credentials and allEnrolments)
        )(any(), any())
      )
        .thenReturn(Future(new ~(None, emptyEnrolments)))

      val result: Future[Result] = authorisedAction.invokeBlock(fakeRequest, testAction)

      status(result) mustBe UNAUTHORIZED
    }

    "throw an exception when the auth connector call fails" in {
      val msg = "Test Exception"

      when(mockAuthConnector.authorise(any(), any())(any(), any()))
        .thenReturn(Future.failed(new RuntimeException(msg)))

      val result = intercept[RuntimeException] {
        await(authorisedAction.invokeBlock(fakeRequest, testAction))
      }

      result.getMessage mustBe msg
    }

    "return 401 Unauthorized if there is an authorisation exception" in
      List(
        InsufficientConfidenceLevel(),
        InsufficientEnrolments(),
        UnsupportedAffinityGroup(),
        UnsupportedCredentialRole(),
        UnsupportedAuthProvider(),
        IncorrectCredentialStrength(),
        InternalError(),
        BearerTokenExpired(),
        MissingBearerToken(),
        InvalidBearerToken(),
        SessionRecordNotFound()
      ).foreach { exception =>
        when(mockAuthConnector.authorise(any(), any())(any(), any())).thenReturn(Future.failed(exception))

        val result: Future[Result] = authorisedAction.invokeBlock(fakeRequest, testAction)

        status(result) mustBe UNAUTHORIZED
      }
  }
}
