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

package views

import models.liabilitycalculation.sa302.Data
import models.liabilitycalculation.viewmodels.ProofOfYourIncomeCalculationViewModel
import testUtils.ViewSpec
import views.html.ProofOfYourIncomeCalculationView
import uk.gov.hmrc.auth.core.retrieve.Name

class ProofOfYourIncomeCalculationViewSpec extends ViewSpec {


  def proofOfYourIncomeCalculationView: ProofOfYourIncomeCalculationView = app.injector.instanceOf[ProofOfYourIncomeCalculationView]

  val backUrl = "testUrl"

  "Proof of your income calculation view" when {
    "provided with values in viewModel and calculation is confirmed" should {
      val viewModel = ProofOfYourIncomeCalculationViewModel(
        calculationType = "DF",
        name = Some(Name(Some("John"), Some("Doe"))),
        startYear = "2025",
        endYear = "2026",
        sa302Data = Some(Data(
          payFromAllEmployments = Some(BigDecimal(1_000)),
          benefitsAndExpensesReceived = Some(BigDecimal(2_000)),
          allowableExpenses = Some(BigDecimal(1_500)),
          totalFromAllEmployments = Some(500),
          shareSchemes = Some(BigDecimal(1_000)),
          selfEmploymentProfit = Some(2_000),
          profitFromPartnerships = Some(BigDecimal(1_000)),
          interestFromPartnerships = Some(BigDecimal(3_000)),
          dividendsFromPartnerships = Some(BigDecimal(800)),
          ukLandAndPropertyProfit = Some(2_200),
          foreignProperty = Some(550),
          foreignIncome = Some(750),
          dividendsFromForeignCompanies = Some(1_000),
          foreignSavings = Some(250),
          foreignGainsOnLifePoliciesAsTaxPaid = Some(250),
          interestFromUKBanks = Some(800),
          dividendsFromUKCompanies = Some(1_250),
          ukPensionsAndStateBenefits = Some(1_350),
          gainsOnLifeInsurancePolicies = Some(2_550),
          gainsOnLifeInsurancePoliciesAsTaxPaid = Some(3_050),
          otherIncome = Some(BigDecimal(1_000)),
          redundancyLumpSumsAndCompensation = Some(BigDecimal(1_300)),
          totalAllowancesAndDeductions = 100,
          totalTaxableIncomeDue = 300,
          totalChargedTaxableIncome = 200,
          totalIncomeReceived = 29_700
        )),

        utr = Some("utr-123"))
      lazy val view = proofOfYourIncomeCalculationView(backUrl = Some(backUrl), isAgent = false, viewModel = viewModel)

      "have correct header" in new Setup(view) {
        document.getElementById("heading").text shouldBe messages("proof-of-your-income.calculation.title")
      }
      "have correct paragraph about completed return" in new Setup(view) {
        document.getElementById("calculation-complete-p").text shouldBe messages("proof-of-your-income.calculation.completed.p")
      }
      "have table present" in new Setup(view) {
        Option(document.getElementById("income-received-table")).isDefined shouldBe true
      }
      "have all rows in the first table" in new Setup(view) {
      val rows = document.select("tbody tr")
      rows.size() shouldBe 23

      rows.get(0).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.payFromAllEmployments")
      rows.get(0).select("td").get(1).text shouldBe "£1,000.00"

      rows.get(1).select("td").get(0).text shouldBe "plus Benefits and expenses received"
      rows.get(1).select("td").get(1).text shouldBe "£2,000.00"

      rows.get(2).select("td").get(0).text shouldBe "minus Allowable expenses"
      rows.get(2).select("td").get(1).text shouldBe "£1,500.00"

      rows.get(3).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.totalFromAllEmployments")
      rows.get(3).select("td").get(1).text shouldBe "£500.00"

      rows.get(4).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.shareSchemes")
      rows.get(4).select("td").get(1).text shouldBe "£1,000.00"

      rows.get(5).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.selfEmploymentProfit")
      rows.get(5).select("td").get(1).text shouldBe "£2,000.00"

      rows.get(6).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.profitFromPartnerships")
      rows.get(6).select("td").get(1).text shouldBe "£1,000.00"

      rows.get(7).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.interestFromPartnerships")
      rows.get(7).select("td").get(1).text shouldBe "£3,000.00"

      rows.get(8).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromPartnerships")
      rows.get(8).select("td").get(1).text shouldBe "£800.00"

      rows.get(9).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.ukLandAndPropertyProfit")
      rows.get(9).select("td").get(1).text shouldBe "£2,200.00"

      rows.get(10).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.foreignProperty")
      rows.get(10).select("td").get(1).text shouldBe "£550.00"

      rows.get(11).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.foreignIncome")
      rows.get(11).select("td").get(1).text shouldBe "£750.00"

      rows.get(12).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromForeignCompanies")
      rows.get(12).select("td").get(1).text shouldBe "£1,000.00"

      rows.get(13).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.foreignSavings")
      rows.get(13).select("td").get(1).text shouldBe "£250.00"

      rows.get(14).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.foreignGainsOnLifePoliciesAsTaxPaid")
      rows.get(14).select("td").get(1).text shouldBe "£250.00"

      rows.get(15).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.interestFromUKBanks")
      rows.get(15).select("td").get(1).text shouldBe "£800.00"

      rows.get(16).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromUKCompanies")
      rows.get(16).select("td").get(1).text shouldBe "£1,250.00"

      rows.get(17).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.ukPensionsAndStateBenefits")
      rows.get(17).select("td").get(1).text shouldBe "£1,350.00"

      rows.get(18).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifeInsurancePolicies")
      rows.get(18).select("td").get(1).text shouldBe "£2,550.00"

      rows.get(19).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifeInsurancePoliciesAsTaxPaid")
      rows.get(19).select("td").get(1).text shouldBe "£3,050.00"

      rows.get(20).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.otherIncome")
      rows.get(20).select("td").get(1).text shouldBe "£1,000.00"

      rows.get(21).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.redundancyLumpSumsAndCompensation")
      rows.get(21).select("td").get(1).text shouldBe "£1,300.00"

      rows.get(22).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.totalIncomeReceived")
      rows.get(22).select("td").get(1).text shouldBe "£29,700.00"
      }
    }
    "provided with values in viewModel and calculation is not confirmed" should {
      val viewModel = ProofOfYourIncomeCalculationViewModel(
        calculationType = "IF",
        name = Some(Name(Some("John"), Some("Doe"))),
        startYear = "2025",
        endYear = "2026",
        sa302Data = Some(Data(
          payFromAllEmployments = Some(BigDecimal(1_000)),
          benefitsAndExpensesReceived = Some(BigDecimal(2_000)),
          allowableExpenses = Some(BigDecimal(1_500)),
          totalFromAllEmployments = Some(500),
          shareSchemes = Some(BigDecimal(1_000)),
          selfEmploymentProfit = Some(2_000),
          profitFromPartnerships = Some(BigDecimal(1_000)),
          interestFromPartnerships = Some(BigDecimal(3_000)),
          dividendsFromPartnerships = Some(BigDecimal(800)),
          ukLandAndPropertyProfit = Some(2_200),
          foreignProperty = Some(550),
          foreignIncome = Some(750),
          dividendsFromForeignCompanies = Some(1_000),
          foreignSavings = Some(250),
          foreignGainsOnLifePoliciesAsTaxPaid = Some(250),
          interestFromUKBanks = Some(800),
          dividendsFromUKCompanies = Some(1_250),
          ukPensionsAndStateBenefits = Some(1_350),
          gainsOnLifeInsurancePolicies = Some(2_550),
          gainsOnLifeInsurancePoliciesAsTaxPaid = Some(3_050),
          otherIncome = Some(BigDecimal(1_000)),
          redundancyLumpSumsAndCompensation = Some(BigDecimal(1_300)),
          totalAllowancesAndDeductions = 100,
          totalTaxableIncomeDue = 300,
          totalChargedTaxableIncome = 200,
          totalIncomeReceived = 29_700
        )),

        utr = Some("utr-123"))
      lazy val view = proofOfYourIncomeCalculationView(backUrl = Some(backUrl), isAgent = false, viewModel = viewModel)

      "have correct header" in new Setup(view) {
        document.getElementById("heading").text shouldBe messages("proof-of-your-income.calculation.title")
      }
      "have correct paragraph about completed return" in new Setup(view) {
        document.getElementById("calculation-not-complete-p").text shouldBe messages("proof-of-your-income.calculation.not-completed.p")
      }
      "have table present" in new Setup(view) {
        Option(document.getElementById("income-received-table")).isDefined shouldBe true
      }
      "have warning since return is not complete" in new Setup(view) {
        document.getElementById("not-completed-warning").text shouldBe s"! Warning ${messages("proof-of-your-income.calculation.incomplete.warning")}"
      }
      "have all rows in the first table" in new Setup(view) {
        val rows = document.select("tbody tr")
        rows.size() shouldBe 23

        rows.get(0).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.payFromAllEmployments")
        rows.get(0).select("td").get(1).text shouldBe "£1,000.00"

        rows.get(1).select("td").get(0).text shouldBe "plus Benefits and expenses received"
        rows.get(1).select("td").get(1).text shouldBe "£2,000.00"

        rows.get(2).select("td").get(0).text shouldBe "minus Allowable expenses"
        rows.get(2).select("td").get(1).text shouldBe "£1,500.00"

        rows.get(3).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.totalFromAllEmployments")
        rows.get(3).select("td").get(1).text shouldBe "£500.00"

        rows.get(4).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.shareSchemes")
        rows.get(4).select("td").get(1).text shouldBe "£1,000.00"

        rows.get(5).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.selfEmploymentProfit")
        rows.get(5).select("td").get(1).text shouldBe "£2,000.00"

        rows.get(6).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.profitFromPartnerships")
        rows.get(6).select("td").get(1).text shouldBe "£1,000.00"

        rows.get(7).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.interestFromPartnerships")
        rows.get(7).select("td").get(1).text shouldBe "£3,000.00"

        rows.get(8).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromPartnerships")
        rows.get(8).select("td").get(1).text shouldBe "£800.00"

        rows.get(9).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.ukLandAndPropertyProfit")
        rows.get(9).select("td").get(1).text shouldBe "£2,200.00"

        rows.get(10).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.foreignProperty")
        rows.get(10).select("td").get(1).text shouldBe "£550.00"

        rows.get(11).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.foreignIncome")
        rows.get(11).select("td").get(1).text shouldBe "£750.00"

        rows.get(12).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromForeignCompanies")
        rows.get(12).select("td").get(1).text shouldBe "£1,000.00"

        rows.get(13).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.foreignSavings")
        rows.get(13).select("td").get(1).text shouldBe "£250.00"

        rows.get(14).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.foreignGainsOnLifePoliciesAsTaxPaid")
        rows.get(14).select("td").get(1).text shouldBe "£250.00"

        rows.get(15).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.interestFromUKBanks")
        rows.get(15).select("td").get(1).text shouldBe "£800.00"

        rows.get(16).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromUKCompanies")
        rows.get(16).select("td").get(1).text shouldBe "£1,250.00"

        rows.get(17).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.ukPensionsAndStateBenefits")
        rows.get(17).select("td").get(1).text shouldBe "£1,350.00"

        rows.get(18).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifeInsurancePolicies")
        rows.get(18).select("td").get(1).text shouldBe "£2,550.00"

        rows.get(19).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifeInsurancePoliciesAsTaxPaid")
        rows.get(19).select("td").get(1).text shouldBe "£3,050.00"

        rows.get(20).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.otherIncome")
        rows.get(20).select("td").get(1).text shouldBe "£1,000.00"

        rows.get(21).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.redundancyLumpSumsAndCompensation")
        rows.get(21).select("td").get(1).text shouldBe "£1,300.00"

        rows.get(22).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.totalIncomeReceived")
        rows.get(22).select("td").get(1).text shouldBe "£29,700.00"
      }
    }

  }

}
