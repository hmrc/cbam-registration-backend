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

package uk.gov.hmrc.cbamregistrationbackend.models.responses

import play.api.libs.json.{Json, OFormat}

case class CdsSubscriptionResponse(subscriptionDisplayResponse: SubscriptionDisplayResponse)

object CdsSubscriptionResponse {
  implicit val format: OFormat[CdsSubscriptionResponse] = Json.format[CdsSubscriptionResponse]
}

case class SubscriptionDisplayResponse(
    responseCommon: SubscriptionResponseCommon,
    responseDetail: Option[SubscriptionResponseDetail]
)

object SubscriptionDisplayResponse {
  implicit val format: OFormat[SubscriptionDisplayResponse] = Json.format[SubscriptionDisplayResponse]
}

case class SubscriptionResponseCommon(
    statusText: Option[String]
)

object SubscriptionResponseCommon {
  implicit val format: OFormat[SubscriptionResponseCommon] = Json.format[SubscriptionResponseCommon]
}

case class SubscriptionResponseDetail(
    contactInformation: ContactInformation,
    CDSFullName: String
)

object SubscriptionResponseDetail {
  implicit val format: OFormat[SubscriptionResponseDetail] = Json.format[SubscriptionResponseDetail]
}

case class ContactInformation(
    streetAndNumber: String,
    city: String,
    postalCode: Option[String],
    countryCode: String,
    telephoneNumber: Option[String],
    emailAddress: String
)

object ContactInformation {
  implicit val format: OFormat[ContactInformation] = Json.format[ContactInformation]
}
