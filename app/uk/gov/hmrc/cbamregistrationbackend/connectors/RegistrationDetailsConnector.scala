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

package uk.gov.hmrc.cbamregistrationbackend.connectors

import play.api.Logging
import play.api.http.Status.{NOT_FOUND, OK}
import uk.gov.hmrc.cbamregistrationbackend.config.AppConfig
import uk.gov.hmrc.cbamregistrationbackend.models.errors.{InternalServerError, JsonValidationError, NotFoundError}
import uk.gov.hmrc.cbamregistrationbackend.models.responses.RegistrationDetails
import uk.gov.hmrc.cbamregistrationbackend.types.ResultT
import uk.gov.hmrc.http.HttpReads.Implicits.readRaw
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{HeaderCarrier, HttpResponse, StringContextOps}

import javax.inject.Inject
import scala.concurrent.ExecutionContext
import scala.util.{Failure, Success, Try}

class RegistrationDetailsConnector @Inject() (config: AppConfig, http: HttpClientV2)(implicit ec: ExecutionContext)
    extends Logging {

  def getRegistrationDetails(eori: String)(implicit hc: HeaderCarrier): ResultT[RegistrationDetails] = {
    val url = url"${config.getRegistrationDetailsUrl(eori)}"

    ResultT.fromFuture {
      http
        .get(url)
        .setHeader(addHeaders(config, "registration-details"): _*)
        .execute[HttpResponse]
        .map { httpResponse =>
          httpResponse.status match {
            case OK          =>
              Try(httpResponse.json.as[RegistrationDetails]) match {
                case Success(response) => Right(response)
                case Failure(_)        =>
                  logger.error(
                    s"[RegistrationStatusConnector][getRegistrationDetails] Error parsing response as RegistrationDetails for $eori"
                  )
                  Left(JsonValidationError)
              }
            case NOT_FOUND   =>
              Left(NotFoundError)
            case otherStatus =>
              logger.error(
                s"[RegistrationStatusConnector][getRegistrationDetails] Unexpected response for $eori with status $otherStatus"
              )
              Left(InternalServerError)
          }
        }
    }
  }
}
