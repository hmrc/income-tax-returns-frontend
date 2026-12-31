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
import play.api.libs.json.*
import testUtils.TestSupport

class MTDUserRoleSpec extends TestSupport {

  private val allRoles: Seq[(MTDUserRole, String, Boolean)] = Seq(
    (MTDPrimaryAgent, "MTDPrimaryAgent", true),
    (MTDSupportingAgent, "MTDSupportingAgent", true),
    (MTDIndividual, "MTDIndividual", false)
  )

  "MTDUserRole" should {

    "return the expected value for isAgent" in {
      allRoles.foreach { (role, _, expectedIsAgent) =>
        role.isAgent shouldBe expectedIsAgent
      }
    }

    "serialize each role to the expected JSON string" in {
      allRoles.foreach { (role, expectedJson, _) =>
        Json.toJson(role) shouldBe JsString(expectedJson)
      }
    }

    "deserialize valid JSON strings to the expected role" in {
      allRoles.foreach { (expectedRole, raw, _) =>
        JsString(raw).validate[MTDUserRole] shouldBe JsSuccess(expectedRole)
      }
    }

    "round-trip every role using Format" in {
      allRoles.foreach { (role, _, _) =>
        Json.toJson(role).as[MTDUserRole] shouldBe role
      }
    }

    "fail with a clear error for unknown string values" in {
      val result = JsString("UnknownRole").validate[MTDUserRole]
      result shouldBe JsError("""Unknown MTDUserRole: "UnknownRole"""")
    }

    "fail with a clear error for non-string JSON values" in {
      JsNumber(42).validate[MTDUserRole] shouldBe JsError("Unknown MTDUserRole: 42")
      JsNull.validate[MTDUserRole] shouldBe JsError("Unknown MTDUserRole: null")
      Json.obj().validate[MTDUserRole] shouldBe JsError("Unknown MTDUserRole: {}")
    }
  }
}