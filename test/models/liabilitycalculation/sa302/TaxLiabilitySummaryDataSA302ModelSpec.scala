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

package models.liabilitycalculation.sa302

import play.api.libs.json.*
import testConstants.TaxLiabilitySummaryDataSA302TestConstants.successTaxLiabilitySummaryDataSA302ModelFull
import testUtils.UnitSpec

class TaxLiabilitySummaryDataSA302ModelSpec extends UnitSpec {

  "TaxLiabilitySummaryDataSA302Model" when {

    "all fields are present" should {
      "convert from json to model" in {
        val json = Json.toJson(successTaxLiabilitySummaryDataSA302ModelFull)

        Json.fromJson[TaxLiabilitySummaryDataSA302Model](json).get shouldBe successTaxLiabilitySummaryDataSA302ModelFull
      }
    }

    "the response is empty" should {
      "convert from json to model" in {
        Json.fromJson[TaxLiabilitySummaryDataSA302Model](Json.obj()).get shouldBe TaxLiabilitySummaryDataSA302Model(None, None, None)
      }
    }

    "the data section is empty" should {
      "convert from json to model" in {
        val json = Json.obj("data" -> Json.obj())

        Json.fromJson[TaxLiabilitySummaryDataSA302Model](json).get shouldBe TaxLiabilitySummaryDataSA302Model(None, Some(Data()), None)
      }
    }
  }
}
