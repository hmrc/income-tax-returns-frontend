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

package enums

import testUtils.TestSupport
import play.api.libs.json.*

class CalculationTypeSpec extends TestSupport {

  "CalculationType" should {

    "serialize to the expected JSON string" in {
      CalculationType.values.foreach { ct =>
        Json.toJson(ct) shouldBe JsString(ct.name)
      }
    }

    "deserialize from valid JSON strings" in {
      for ((expected, raw) <- Map(
        CalculationType.INTENT_TO_FINALISE -> "IF",
        CalculationType.DECLARE_FINALISATION -> "DF",
        CalculationType.INTENT_TO_AMEND -> " IA",
        CalculationType.CONFIRM_AMENDMENT -> "CA"
      )) {
        JsString(raw).validate[CalculationType] shouldBe JsSuccess(expected)
      }
    }

    "fail with a clear error for unknown strings" in {
      val result = JsString("UNKNOWN").validate[CalculationType]
      result shouldBe JsError("Unknown CalculationType: UNKNOWN")
    }

    "fail with a clear error for non-string JSON values" in {
      JsNumber(123).validate[CalculationType] shouldBe JsError("calculationType must be a string")
      JsNull.validate[CalculationType] shouldBe JsError("calculationType must be a string")
      Json.obj().validate[CalculationType] shouldBe JsError("calculationType must be a string")
    }

    "round-trip every enum value" in {
      CalculationType.values.foreach { ct =>
        Json.toJson(ct).as[CalculationType] shouldBe ct
      }
    }
  }
}