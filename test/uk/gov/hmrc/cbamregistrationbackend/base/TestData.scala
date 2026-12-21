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

package uk.gov.hmrc.cbamregistrationbackend.base

import uk.gov.hmrc.cbamregistrationbackend.models.UserAnswers
import uk.gov.hmrc.cbamregistrationbackend.models.responses.*

import java.time.{Clock, Instant, ZoneId}

trait TestData {

  val clock: Clock = Clock.fixed(Instant.ofEpochMilli(1718118467838L), ZoneId.of("UTC"))

  val testCredId: String = "cred0"
  val testEori: String   = "GB12345612345678"

  val testEmail: String = "john.doe@example.com"
  val testPhone: String = "07123456789"

  val testContactInformation: ContactInformation =
    ContactInformation(
      streetAndNumber = "18 Arundel Mews",
      city = "Worthing",
      postalCode = Some("BN11 5RG"),
      countryCode = "GB",
      telephoneNumber = Some(testPhone),
      emailAddress = testEmail
    )

  val testResponseCommon: SubscriptionResponseCommon =
    SubscriptionResponseCommon(
      statusText = Some("Optional status text from ETMP")
    )

  def cdsSubscriptionResponse(
      maybeContactInfo: Option[ContactInformation] = Some(testContactInformation),
      responseCommon: SubscriptionResponseCommon = testResponseCommon
  ): CdsSubscriptionResponse =
    CdsSubscriptionResponse(
      subscriptionDisplayResponse = SubscriptionDisplayResponse(
        responseCommon = responseCommon,
        responseDetail = maybeContactInfo.map(SubscriptionResponseDetail(_, "Donald Duck"))
      )
    )

  def emptyUserAnswers: UserAnswers = UserAnswers(testCredId, lastUpdated = Instant.now(clock))

}
