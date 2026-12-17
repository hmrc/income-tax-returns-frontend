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

package models

import testUtils.TestSupport

class ProofOfYourIncomeCardViewModelSpec extends TestSupport{

  val baseModel = ProofOfYourIncomeCardViewModel(2022, "DF", 2026, false, None)
  "tax year values" should {
    "use the following year as the end year and retain the short range" in {
      baseModel.taxYearEnd shouldBe 2023
      baseModel.taxYear shouldBe "22-23"
    }
  }

  "getCardHeader" should {
    "return correct value if isLegacy = false and itsCurrentTaxYear = false" in{
      baseModel.getCardHeader() shouldBe messages("newHome.overview.tax-year.proofOfIncome.card.previousTY.header",
        baseModel.taxYearStart.toString, (baseModel.taxYearStart + 1).toString)
    }
    "return correct value if isLegacy = true and itsCurrentTaxYear = false" in {
      val model = baseModel.copy(isLegacy = true, saUtr = Some("1234567890"))
      model.getCardHeader() shouldBe messages("newHome.overview.tax-year.proofOfIncome.card.legacy.header",
        model.taxYearStart.toString, (model.taxYearStart + 1).toString)
    }

    "return correct value if isLegacy = false and itsCurrentTaxYear = true" in {
      val model = baseModel.copy(currentYear = 2022)
      model.getCardHeader() shouldBe messages("newHome.overview.tax-year.proofOfIncome.card.currentTY.header",
        model.taxYearStart.toString, (model.taxYearStart + 1).toString)
    }

    "return correct value if isLegacy = true and itsCurrentTaxYear = true" in {
      val model = baseModel.copy(isLegacy = true, saUtr = Some("1234567890"), currentYear = 2022)
      model.getCardHeader() shouldBe messages("newHome.overview.tax-year.proofOfIncome.card.legacy.header",
        model.taxYearStart.toString, (model.taxYearStart + 1).toString)
    }
  }

  "getCardRows" should {
    "return correct value if isLegacy = false and calculationType supports proof of income" in {
      baseModel.getCardRows() shouldBe Seq(
        CardRow(messages("newHome.overview.tax-year.proofOfIncome.card.sa302key"),
          messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.proof"),
          RowType.Income,
          Some(messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.action"))),
        CardRow(messages("newHome.overview.tax-year.proofOfIncome.card.taxYearOverviewKey"),
          messages("newHome.overview.tax-year.proofOfIncome.card.taxYearOverviewValue.proof"),
          RowType.Tax,
          Some(messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.action")))
      )
    }
    "return correct value if isLegacy = false and calculationType supports incomplete journey" in {
      val model = baseModel.copy(calculationType = "IC")
      model.getCardRows() shouldBe Seq(
        CardRow(messages("newHome.overview.tax-year.proofOfIncome.card.sa302key"),
          messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.incomplete"),
          RowType.Income,
          Some(messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.action"))),
        CardRow(messages("newHome.overview.tax-year.proofOfIncome.card.taxYearOverviewKey"),
          messages("newHome.overview.tax-year.proofOfIncome.card.taxYearOverviewValue.notAvailable"),
          RowType.Tax,
          None)
      )
    }

    "return correct value if isLegacy = true" in {
      val model = baseModel.copy(isLegacy = true)
      model.getCardRows() shouldBe Seq(CardRow(messages("newHome.overview.tax-year.proofOfIncome.card.legacy"),
        messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.legacy"),
        RowType.Income,
        Some(messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.action"))))
    }

    "return no rows for an unsupported calculation type" in {
      baseModel.copy(calculationType = "unknown").getCardRows() shouldBe empty
    }
  }
}
