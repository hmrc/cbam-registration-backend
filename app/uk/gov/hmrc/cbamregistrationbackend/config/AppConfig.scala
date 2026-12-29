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

package uk.gov.hmrc.cbamregistrationbackend.config

import play.api.Configuration
import uk.gov.hmrc.play.bootstrap.config.ServicesConfig

import javax.inject.{Inject, Singleton}
import scala.util.Random

@Singleton
class AppConfig @Inject() (config: Configuration, servicesConfig: ServicesConfig) {
  val appName: String = config.get[String]("appName")

  val dbTimeToLiveInSeconds: Long = config.get[Int]("mongodb.timeToLiveInSeconds")

  val sectorInformationCacheTimeToLiveInSeconds: Long =
    config.get[Int]("mongodb.sectorInformationCacheTimeToLiveInSeconds")

  val cbamEnrolmentKey: String  = config.get[String]("enrolments.enrolmentKey.cbam")
  val cdsEnrolmentKey: String   = config.get[String]("enrolments.enrolmentKey.cds")
  val eoriIdentifierKey: String = config.get[String]("enrolments.identifierKey.eori")

  def bearerToken(serviceName: String): String = config.get[String](s"microservice.services.$serviceName.bearer-token")

  private val cdsSubscriptionHost: String    = servicesConfig.baseUrl("cds-subscription")
  private val cdsSubscriptionBaseUrl: String =
    s"$cdsSubscriptionHost${config.get[String]("microservice.services.cds-subscription.uri")}"
  private val cdsRegime: String              = config.get[String]("microservice.services.cds-subscription.regime")

  def getCdsSubscriptionUrl(eori: String): String = {
    val acknowledgementReference = Random.alphanumeric.take(32).mkString
    s"$cdsSubscriptionBaseUrl?regime=$cdsRegime&acknowledgementReference=$acknowledgementReference&EORI=$eori"
  }

  private val registrationHost: String           = servicesConfig.baseUrl("registration-details")
  private val registrationDetailsBaseUrl: String =
    s"$registrationHost${config.get[String]("microservice.services.registration-details.uri")}"

  def getRegistrationDetailsUrl(eori: String): String = s"$registrationDetailsBaseUrl?EORI=$eori"

  private val hawkHost: String                  = servicesConfig.baseUrl("hawk")
  private def hawkUrl(endpoint: String): String =
    s"$hawkHost${config.get[String](s"microservice.services.hawk.urls.$endpoint")}"

  val sectorInformationUrl: String = hawkUrl("sectorInformation")

}
