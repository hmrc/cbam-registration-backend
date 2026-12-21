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

package uk.gov.hmrc.cbamregistrationbackend.utils

import uk.gov.hmrc.cbamregistrationbackend.base.SpecBase
import uk.gov.hmrc.cbamregistrationbackend.utils.Extensions.mapFutOpt

import scala.concurrent.Future

class ExtensionsSpec extends SpecBase {

  ".mapFutOpt" when {
    "the future succeeds with Some" must {
      "apply the function to the value" in {
        Future.successful(Some(2)).mapFutOpt(_ * 10).futureValue mustBe Some(20)
      }

      "allow the function to change the type of the value" in {
        Future.successful(Some(testAllSectorInformation)).mapFutOpt(_.countryCodes).futureValue mustBe Some(
          testCountryCodes
        )
      }
    }

    "the future succeeds with None" must {
      "return None without calling the function" in {
        var called = false

        val result = Future.successful(Option.empty[Int]).mapFutOpt { value =>
          called = true
          value * 10
        }

        result.futureValue mustBe None
        called             mustBe false
      }
    }

    "the future fails" must {
      "return the same failure without calling the function" in {
        val failure = new RuntimeException("boom")
        var called  = false

        val result = Future.failed[Option[Int]](failure).mapFutOpt { value =>
          called = true
          value * 10
        }

        result.failed.futureValue mustBe failure
        called                    mustBe false
      }
    }

    "the function throws" must {
      "return a failed future containing the exception" in {
        val failure = new IllegalStateException("bad value")

        val result = Future.successful(Some(1)).mapFutOpt(_ => (throw failure): Int)

        result.failed.futureValue mustBe failure
      }
    }
  }
}
