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

import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase

class AppConfigSpec extends SpecBase {

  val appConfig: AppConfig = app.injector.instanceOf[AppConfig]

  "AppConfig" must {
    "build the HAWK sector information url" in {
      appConfig.sectorInformationUrl mustBe "http://localhost:11014/sectors/information"
    }

    "read the sector information cache time to live" in {
      appConfig.sectorInformationCacheTimeToLiveInSeconds mustBe 604800L
    }
  }
}
