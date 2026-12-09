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

package uk.gov.hmrc.cbamregistrationbackend.services

import play.api.Logging
import uk.gov.hmrc.cbamregistrationbackend.connectors.CdsSubscriptionConnector
import uk.gov.hmrc.cbamregistrationbackend.models.errors.InternalServerError
import uk.gov.hmrc.cbamregistrationbackend.models.responses.ContactInformation
import uk.gov.hmrc.cbamregistrationbackend.types.ResultT
import uk.gov.hmrc.http.HeaderCarrier

import javax.inject.Inject
import scala.concurrent.ExecutionContext

class CdsContactDetailsService @Inject() (
    connector: CdsSubscriptionConnector
)(implicit ec: ExecutionContext)
    extends Logging {

  def getContactInformation(eori: String)(implicit hc: HeaderCarrier): ResultT[ContactInformation] =
    connector
      .getContactInformation(eori)
      .leftMap { error =>
        logger.warn(s"[CdsContactDetailsService][getContactInformation] Error getting contact details from CDS: $error")
        error
      }
      .subflatMap { cdsSubscriptionResponse =>
        cdsSubscriptionResponse.subscriptionDisplayResponse.responseDetail.fold {
          val statusText = cdsSubscriptionResponse.subscriptionDisplayResponse.responseCommon.statusText
          logger.error(
            s"[CdsContactDetailsService][getContactInformation] CdsSubscriptionResponse retrieved with business error: ${statusText
                .getOrElse("statusText not available")}"
          )
          Left(InternalServerError)
        } { responseDetail =>
          Right(responseDetail.contactInformation)
        }
      }

}
