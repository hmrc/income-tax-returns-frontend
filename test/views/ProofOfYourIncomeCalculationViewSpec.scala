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
import org.jsoup.nodes.Element
import testConstants.TaxLiabilitySummaryDataSA302TestConstants.successTaxLiabilitySummaryDataSA302ModelFull
import testUtils.ViewSpec
import uk.gov.hmrc.auth.core.retrieve.Name
import views.html.ProofOfYourIncomeCalculationView

class ProofOfYourIncomeCalculationViewSpec extends ViewSpec {


  val backUrl = "testUrl"

  def proofOfYourIncomeCalculationView: ProofOfYourIncomeCalculationView = app.injector.instanceOf[ProofOfYourIncomeCalculationView]

  "Proof of your income calculation view" when {
    "provided with values in viewModel and calculation is confirmed" should {
      val viewModel = ProofOfYourIncomeCalculationViewModel(
        calculationType = Some("DF"),
        name = Some(Name(Some("John"), Some("Doe"))),
        startYear = "2025",
        endYear = "2026",
        sa302Data = successTaxLiabilitySummaryDataSA302ModelFull.data,
        messages = successTaxLiabilitySummaryDataSA302ModelFull.messages,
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
        val incomeReceivedTable: Element = document.selectById("income-received-table")

        incomeReceivedTable.select("> tbody > tr:nth-child(1) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.payFromAllEmployments")
        incomeReceivedTable.select("> tbody > tr:nth-child(1) > td:nth-child(2)").text shouldBe "£1,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(2) > td:nth-child(1)").text shouldBe "plus Benefits and expenses received"
        incomeReceivedTable.select("> tbody > tr:nth-child(2) > td:nth-child(2)").text shouldBe "£300.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(3) > td:nth-child(1)").text shouldBe "minus Allowable expenses"
        incomeReceivedTable.select("> tbody > tr:nth-child(3) > td:nth-child(2)").text shouldBe "£1,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(4) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.totalFromAllEmployments")
        incomeReceivedTable.select("> tbody > tr:nth-child(4) > td:nth-child(2)").text shouldBe "£12,500.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(5) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.shareSchemes")
        incomeReceivedTable.select("> tbody > tr:nth-child(5) > td:nth-child(2)").text shouldBe "£2,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(6) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.selfEmploymentProfit")
        incomeReceivedTable.select("> tbody > tr:nth-child(6) > td:nth-child(2)").text shouldBe "£4,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(7) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.profitFromPartnerships")
        incomeReceivedTable.select("> tbody > tr:nth-child(7) > td:nth-child(2)").text shouldBe "£2,200.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(8) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.interestFromPartnerships")
        incomeReceivedTable.select("> tbody > tr:nth-child(8) > td:nth-child(2)").text shouldBe "£400.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(9) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromPartnerships")
        incomeReceivedTable.select("> tbody > tr:nth-child(9) > td:nth-child(2)").text shouldBe "£900.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(10) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.ukLandAndPropertyProfit")
        incomeReceivedTable.select("> tbody > tr:nth-child(10) > td:nth-child(2)").text shouldBe "£7,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(11) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.foreignProperty")
        incomeReceivedTable.select("> tbody > tr:nth-child(11) > td:nth-child(2)").text shouldBe "£600.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(12) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.foreignIncome")
        incomeReceivedTable.select("> tbody > tr:nth-child(12) > td:nth-child(2)").text shouldBe "£600.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(13) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromForeignCompanies")
        incomeReceivedTable.select("> tbody > tr:nth-child(13) > td:nth-child(2)").text shouldBe "£800.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(14) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.foreignSavings")
        incomeReceivedTable.select("> tbody > tr:nth-child(14) > td:nth-child(2)").text shouldBe "£4,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(15) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.foreignGainsOnLifePoliciesAsTaxPaid")
        incomeReceivedTable.select("> tbody > tr:nth-child(15) > td:nth-child(2)").text shouldBe "£1,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(16) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.interestFromUKBanks")
        incomeReceivedTable.select("> tbody > tr:nth-child(16) > td:nth-child(2)").text shouldBe "£300.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(17) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromUKCompanies")
        incomeReceivedTable.select("> tbody > tr:nth-child(17) > td:nth-child(2)").text shouldBe "£2,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(18) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.ukPensionsAndStateBenefits")
        incomeReceivedTable.select("> tbody > tr:nth-child(18) > td:nth-child(2)").text shouldBe "£8,000.25"

        incomeReceivedTable.select("> tbody > tr:nth-child(19) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifeInsurancePolicies")
        incomeReceivedTable.select("> tbody > tr:nth-child(19) > td:nth-child(2)").text shouldBe "£9,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(20) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifeInsurancePoliciesAsTaxPaid")
        incomeReceivedTable.select("> tbody > tr:nth-child(20) > td:nth-child(2)").text shouldBe "£300.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(21) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.otherIncome")
        incomeReceivedTable.select("> tbody > tr:nth-child(21) > td:nth-child(2)").text shouldBe "£3,500.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(22) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.redundancyLumpSumsAndCompensation")
        incomeReceivedTable.select("> tbody > tr:nth-child(22) > td:nth-child(2)").text shouldBe "£12,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(23) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.totalIncomeReceived")
        incomeReceivedTable.select("> tbody > tr:nth-child(23) > td:nth-child(2)").text shouldBe "£65,000.00"

        //Empty row - separator - required by Design
        incomeReceivedTable.select("> tbody > tr:nth-child(24) > td:nth-child(1)").text shouldBe ""
        incomeReceivedTable.select("> tbody > tr:nth-child(24) > td:nth-child(2)").text shouldBe ""

        incomeReceivedTable.select("> tbody > tr:nth-child(25) > td:nth-child(1)").text shouldBe "minus Payments into a retirement annuity contract"
        incomeReceivedTable.select("> tbody > tr:nth-child(25) > td:nth-child(2)").text shouldBe "£400.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(26) > td:nth-child(1)").text shouldBe "minus Income tax relief"
        incomeReceivedTable.select("> tbody > tr:nth-child(26) > td:nth-child(2)").text shouldBe "£12,500.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(27) > td:nth-child(1)").text shouldBe "minus Capital Gains losses"
        incomeReceivedTable.select("> tbody > tr:nth-child(27) > td:nth-child(2)").text shouldBe "£4,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(28) > td:nth-child(1)").text shouldBe "minus Trade Union Death Benefits Payments"
        incomeReceivedTable.select("> tbody > tr:nth-child(28) > td:nth-child(2)").text shouldBe "£8,000.12"

        incomeReceivedTable.select("> tbody > tr:nth-child(29) > td:nth-child(1)").text shouldBe "minus Post-cessation trade receipts"
        incomeReceivedTable.select("> tbody > tr:nth-child(29) > td:nth-child(2)").text shouldBe "£1,000.33"

        incomeReceivedTable.select("> tbody > tr:nth-child(30) > td:nth-child(1)").text shouldBe "minus Qualifying loan interest payments"
        incomeReceivedTable.select("> tbody > tr:nth-child(30) > td:nth-child(2)").text shouldBe "£550.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(31) > td:nth-child(1)").text shouldBe "minus Annuities"
        incomeReceivedTable.select("> tbody > tr:nth-child(31) > td:nth-child(2)").text shouldBe "£260.10"

        incomeReceivedTable.select("> tbody > tr:nth-child(32) > td:nth-child(1)").text shouldBe "minus Gift of investments and property to charity"
        incomeReceivedTable.select("> tbody > tr:nth-child(32) > td:nth-child(2)").text shouldBe "£6,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(33) > td:nth-child(1)").text shouldBe "minus Personal Allowance"
        incomeReceivedTable.select("> tbody > tr:nth-child(33) > td:nth-child(2)").text shouldBe "£12,500.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(34) > td:nth-child(1)").text shouldBe "minus Reduced Personal Allowance"
        incomeReceivedTable.select("> tbody > tr:nth-child(34) > td:nth-child(2)").text shouldBe "£2,000.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(35) > td:nth-child(1)").text shouldBe "less Marriage Allowance transfer"
        incomeReceivedTable.select("> tbody > tr:nth-child(35) > td:nth-child(2)").text shouldBe "£4,300.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(36) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.totalAllowancesAndDeductions")
        incomeReceivedTable.select("> tbody > tr:nth-child(36) > td:nth-child(2)").text shouldBe "£4,300.00"

        incomeReceivedTable.select("> tbody > tr:nth-child(37) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.totalTaxableIncomeDue")
        incomeReceivedTable.select("> tbody > tr:nth-child(37) > td:nth-child(2)").text shouldBe "£85,000.00"

        // How we have worked out your Income Tax section
        document.selectById("how-we-have-worked-out-your-income-tax-heading").text shouldBe messages("proof-of-your-income.calculation.howWeHaveWorkedOutYourIncomeTax")
        document.selectById("how-we-have-worked-out-your-income-inset-text").text shouldBe "Your Basic Rate limit has been increased by £540.00 to £125.55 for Gift Aid payments."

        val payPensionAndProfitTable: Element = document.selectById("pay-pension-and-profit-table")

        payPensionAndProfitTable.select("> thead > tr:nth-child(1)").text shouldBe "Amount Percentage Total"

        payPensionAndProfitTable.firstElementChild().text shouldBe messages("proof-of-your-income.calculation.table.payPensionsAndProfit.header")
        payPensionAndProfitTable.select("> tbody > tr:nth-child(1) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.payPensionsAndProfit.starterRate")
        payPensionAndProfitTable.select("> tbody > tr:nth-child(1) > td:nth-child(2)").text shouldBe "£4,500.00"
        payPensionAndProfitTable.select("> tbody > tr:nth-child(1) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 0)
        payPensionAndProfitTable.select("> tbody > tr:nth-child(1) > td:nth-child(4)").text shouldBe "£0.00"

        payPensionAndProfitTable.select("> tbody > tr:nth-child(2) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.payPensionsAndProfit.basicRate")
        payPensionAndProfitTable.select("> tbody > tr:nth-child(2) > td:nth-child(2)").text shouldBe "£37,500.00"
        payPensionAndProfitTable.select("> tbody > tr:nth-child(2) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 20)
        payPensionAndProfitTable.select("> tbody > tr:nth-child(2) > td:nth-child(4)").text shouldBe "£7,500.00"

        payPensionAndProfitTable.select("> tbody > tr:nth-child(3) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.payPensionsAndProfit.higherRate")
        payPensionAndProfitTable.select("> tbody > tr:nth-child(3) > td:nth-child(2)").text shouldBe "£65,000.00"
        payPensionAndProfitTable.select("> tbody > tr:nth-child(3) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 40)
        payPensionAndProfitTable.select("> tbody > tr:nth-child(3) > td:nth-child(4)").text shouldBe "£12,000.00"

        payPensionAndProfitTable.select("> tbody > tr:nth-child(4) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.payPensionsAndProfit.additionalRate")
        payPensionAndProfitTable.select("> tbody > tr:nth-child(4) > td:nth-child(2)").text shouldBe "£133,000.00"
        payPensionAndProfitTable.select("> tbody > tr:nth-child(4) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 45)
        payPensionAndProfitTable.select("> tbody > tr:nth-child(4) > td:nth-child(4)").text shouldBe "£32,000.00"

        // Savings And Gains Table
        val savingsAndGainsTable: Element = document.selectById("savings-and-gains-table")

        savingsAndGainsTable.select("> thead > tr:nth-child(1)").text shouldBe ""

        savingsAndGainsTable.firstElementChild().text shouldBe messages("proof-of-your-income.calculation.table.savingsAndGains.header")
        savingsAndGainsTable.select("> tbody > tr:nth-child(1) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.savingsAndGains.startingRate")
        savingsAndGainsTable.select("> tbody > tr:nth-child(1) > td:nth-child(2)").text shouldBe "£4,500.00"
        savingsAndGainsTable.select("> tbody > tr:nth-child(1) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 0)
        savingsAndGainsTable.select("> tbody > tr:nth-child(1) > td:nth-child(4)").text shouldBe "£0.00"

        savingsAndGainsTable.select("> tbody > tr:nth-child(2) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.savingsAndGains.basicRate")
        savingsAndGainsTable.select("> tbody > tr:nth-child(2) > td:nth-child(2)").text shouldBe "£14,300.00"
        savingsAndGainsTable.select("> tbody > tr:nth-child(2) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 20)
        savingsAndGainsTable.select("> tbody > tr:nth-child(2) > td:nth-child(4)").text shouldBe "£350.00"

        // Dividends from companies
        val dividendsFromCompaniesTable: Element = document.selectById("dividends-from-companies-table")

        dividendsFromCompaniesTable.select("> thead > tr:nth-child(1)").text shouldBe ""

        dividendsFromCompaniesTable.firstElementChild().text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromCompanies.header")
        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(1) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromCompanies.basicRate")
        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(1) > td:nth-child(2)").text shouldBe "£18,000.00"
        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(1) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 10.75)
        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(1) > td:nth-child(4)").text shouldBe "£200.50"

        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(2) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromCompanies.higherRate")
        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(2) > td:nth-child(2)").text shouldBe "£63,000.00"
        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(2) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 33.75)
        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(2) > td:nth-child(4)").text shouldBe "£4,500.00"

        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(3) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.dividendsFromCompanies.additionalRate")
        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(3) > td:nth-child(2)").text shouldBe "£153,000.00"
        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(3) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 39.35)
        dividendsFromCompaniesTable.select("> tbody > tr:nth-child(3) > td:nth-child(4)").text shouldBe "£12,200.20"

        // Redundancy and Lump Sums and Compensation
        val redundancyAndLumpSumsAndCompensationTable: Element = document.selectById("redundancy-lump-sums-and-compensation-gains-table")

        redundancyAndLumpSumsAndCompensationTable.select("> thead > tr:nth-child(1)").text shouldBe ""

        redundancyAndLumpSumsAndCompensationTable.firstElementChild().text shouldBe messages("proof-of-your-income.calculation.table.redundancyAndLumpSumsAndCompensation.header")
        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(1) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.redundancyAndLumpSumsAndCompensation.basicRate")
        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(1) > td:nth-child(2)").text shouldBe "£32,510.00"
        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(1) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 20)
        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(1) > td:nth-child(4)").text shouldBe "£6,100.00"

        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(2) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.redundancyAndLumpSumsAndCompensation.higherRate")
        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(2) > td:nth-child(2)").text shouldBe "£72,000.00"
        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(2) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 40)
        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(2) > td:nth-child(4)").text shouldBe "£20,000.00"

        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(3) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.redundancyAndLumpSumsAndCompensation.additionalRate")
        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(3) > td:nth-child(2)").text shouldBe "£145,000.00"
        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(3) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 45)
        redundancyAndLumpSumsAndCompensationTable.select("> tbody > tr:nth-child(3) > td:nth-child(4)").text shouldBe "£41,000.00"

        // Gains on life insurance policies with tax treated as paid
        val gainsOnLifePoliciesTable: Element = document.selectById("gains-on-life-policies-table")

        gainsOnLifePoliciesTable.select("> thead > tr:nth-child(1)").text shouldBe ""

        gainsOnLifePoliciesTable.firstElementChild().text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.header")
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(1) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.basicRate")
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(1) > td:nth-child(2)").text shouldBe "£2,000.00"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(1) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 20)
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(1) > td:nth-child(4)").text shouldBe "£400.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(2) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.higherRate")
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(2) > td:nth-child(2)").text shouldBe "£8,000.00"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(2) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 40)
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(2) > td:nth-child(4)").text shouldBe "£3,600.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(3) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.additionalRate")
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(3) > td:nth-child(2)").text shouldBe "£10,000.00"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(3) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 45)
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(3) > td:nth-child(4)").text shouldBe "£4,500.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(4) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(4) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.totalChargedTaxableIncome")
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(4) > td:nth-child(4)").text shouldBe "£95,000.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(5) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(5) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.incomeTaxDueAfterAllowancesAndReliefs")
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(5) > td:nth-child(4)").text shouldBe "£62,000.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(6) > td:nth-child(1)").text shouldBe "plus Tax due on transition profit of £transition profit"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(6) > td:nth-child(4)").text shouldBe "£1,000.34"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(7) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(7) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.totalIncomeTaxDueAfterAllowancesAndReliefs")
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(7) > td:nth-child(4)").text shouldBe "£18,000.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(9) > td:nth-child(1)").text shouldBe "minus Deficiency Relief"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(9) > td:nth-child(4)").text shouldBe "£200.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(10) > td:nth-child(1)").text shouldBe "minus Top Slicing Relief"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(10) > td:nth-child(4)").text shouldBe "£350.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(11) > td:nth-child(1)").text shouldBe "minus Venture Capital Trust relief"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(11) > td:nth-child(4)").text shouldBe "£1,000.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(12) > td:nth-child(1)").text shouldBe "minus Enterprise Investment Scheme relief"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(12) > td:nth-child(4)").text shouldBe "£500.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(13) > td:nth-child(1)").text shouldBe "minus Seed Enterprise Investment Scheme relief"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(13) > td:nth-child(4)").text shouldBe "£1,200.10"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(14) > td:nth-child(1)").text shouldBe "minus Community Investment Tax Relief"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(14) > td:nth-child(4)").text shouldBe "£340.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(15) > td:nth-child(1)").text shouldBe "minus Maintenance and alimony paid"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(15) > td:nth-child(4)").text shouldBe "£2,000.30"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(16) > td:nth-child(1)").text shouldBe "minus Marriage Allowance Transfer"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(16) > td:nth-child(2)").text shouldBe "£5,300.13"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(16) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 20)
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(16) > td:nth-child(4)").text shouldBe "£4,500.12"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(17) > td:nth-child(1)").text shouldBe "minus Relief for finance costs"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(17) > td:nth-child(2)").text shouldBe "£1,234.20"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(17) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 20)
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(17) > td:nth-child(4)").text shouldBe "£1,500.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(18) > td:nth-child(1)").text shouldBe "minus Basic rate difference Tax Reduction"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(18) > td:nth-child(4)").text shouldBe "£3,000.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(19) > td:nth-child(1)").text shouldBe "minus Foreign Tax Credit Relief"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(19) > td:nth-child(4)").text shouldBe "£2,300.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(20) > td:nth-child(1)").text shouldBe "minus Relief claimed on a qualifying distribution"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(20) > td:nth-child(4)").text shouldBe "£4,000.30"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(21) > td:nth-child(1)").text shouldBe "minus Notional tax from gains on life policies"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(21) > td:nth-child(4)").text shouldBe "£300.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(22) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(22) > td:nth-child(1)").text shouldBe "Income Tax due after tax reductions"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(22) > td:nth-child(4)").text shouldBe "£18,000.20"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(23) > td:nth-child(1)").text shouldBe "plus Tax due on Gift Aid payments"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(23) > td:nth-child(2)").text shouldBe "£340.00"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(23) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 20)
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(23) > td:nth-child(4)").text shouldBe "£1,200.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(24) > td:nth-child(1)").text shouldBe "plus Basic rate difference Tax Charge"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(24) > td:nth-child(4)").text shouldBe "£300.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(25) > td:nth-child(1)").text shouldBe "plus Total pension savings charges (££5,000.00 minus tax treated as paid ££1,400.00)"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(25) > td:nth-child(4)").text shouldBe "£5,000.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(26) > td:nth-child(1)").text shouldBe "plus State Pension lump sum payment"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(26) > td:nth-child(2)").text shouldBe "£3,500.00"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(26) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 20)
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(26) > td:nth-child(4)").text shouldBe "£750.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(27) > td:nth-child(1)").text shouldBe "plus High Income Child Benefit Charge"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(27) > td:nth-child(4)").text shouldBe "£1,400.00"

        //TODO this one using stub data. As the field is not available for this version of the API.
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(28) > td:nth-child(1)").text shouldBe "Winter Fuel Payment Charge"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(28) > td:nth-child(4)").text shouldBe "£999.90"
        //TODO Check if we have a mapping for it
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(29) > td:nth-child(1)").text shouldBe "Underpaid tax for earlier years in your tax code for {0}"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(29) > td:nth-child(4)").text shouldBe "£400.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(30) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(30) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.incomeTaxLiability")
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(30) > td:nth-child(4)").text shouldBe "£2,400.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(31) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(31) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.incomeTaxDue")
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(31) > td:nth-child(4)").text shouldBe "£1,800.12"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(33) > td:nth-child(1)").text shouldBe "plus Class 4 National Insurance contributions"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(33) > td:nth-child(2)").text shouldBe "£32,000.00"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(33) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 6)
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(33) > td:nth-child(4)").text shouldBe "£1,920.00"

        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(34) > td:nth-child(1)").text shouldBe ""
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(34) > td:nth-child(2)").text shouldBe "£75,000.00"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(34) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 2)
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(34) > td:nth-child(4)").text shouldBe "£1,500.00"
        //TODO Check if we have a mapping for it
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(35) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(35) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.class4NationalInsuranceContributionsDue")
        gainsOnLifePoliciesTable.select("> tbody > tr:nth-child(35) > td:nth-child(4)").text shouldBe "£999.90"

        document.selectById("C22214-inset-message").text shouldBe messages("taxCal_breakdown.message.C22214")

        val nicPartTable: Element = document.selectById("nic-part-table")
        nicPartTable.select("> thead > tr:nth-child(1)").text shouldBe ""

        nicPartTable.select("> tbody > tr:nth-child(1) > td:nth-child(1)").text shouldBe "plus Class 2 National Insurance contributions"
        nicPartTable.select("> tbody > tr:nth-child(1) > td:nth-child(4)").text shouldBe "£720.00"

        nicPartTable.select("> tbody > tr:nth-child(2) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        nicPartTable.select("> tbody > tr:nth-child(2) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.totalClass2NationalInsuranceContributionsDue")
        nicPartTable.select("> tbody > tr:nth-child(2) > td:nth-child(4)").text shouldBe "£720.00"

        nicPartTable.select("> tbody > tr:nth-child(3) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        nicPartTable.select("> tbody > tr:nth-child(3) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.totalClass4NationalInsuranceContributionsDue")
        nicPartTable.select("> tbody > tr:nth-child(3) > td:nth-child(4)").text shouldBe "£6,500.00"

        nicPartTable.select("> tbody > tr:nth-child(4) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        nicPartTable.select("> tbody > tr:nth-child(4) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.totalClass2AndClass4NicsDue")
        nicPartTable.select("> tbody > tr:nth-child(4) > td:nth-child(4)").text shouldBe "£1,234.00"

        document.selectById("C22220-inset-message").text shouldBe "If your taxable profits are £6,845 or above you will not need to pay Class 2 National Insurance. Your entitlement to the State Pension, and certain benefits will still apply."

        val nicPart2Table: Element = document.selectById("nic-part-2-table")
        nicPart2Table.select("> thead > tr:nth-child(1)").text shouldBe ""

        nicPart2Table.select("> tbody > tr:nth-child(1) > td:nth-child(1)").text shouldBe "plus Student Loan repayments (plan 01)"
        nicPart2Table.select("> tbody > tr:nth-child(1) > td:nth-child(4)").text shouldBe "£5,000.99"

        nicPart2Table.select("> tbody > tr:nth-child(2) > td:nth-child(1)").text shouldBe "plus Student Loan repayments (plan 02)"
        nicPart2Table.select("> tbody > tr:nth-child(2) > td:nth-child(4)").text shouldBe "£3,090.00"

        nicPart2Table.select("> tbody > tr:nth-child(3) > td:nth-child(1)").text shouldBe "plus Postgraduate Loan repayments"
        nicPart2Table.select("> tbody > tr:nth-child(3) > td:nth-child(4)").text shouldBe "£6,280.20"

        nicPart2Table.select("> tbody > tr:nth-child(4) > td:nth-child(1)").text shouldBe "plus Student Loan repayments (plan 04)"
        nicPart2Table.select("> tbody > tr:nth-child(4) > td:nth-child(4)").text shouldBe "£7,600.50"

        nicPart2Table.select("> tbody > tr:nth-child(5) > td:nth-child(1)").text shouldBe "plus Student Loan repayments (plan 05)"
        nicPart2Table.select("> tbody > tr:nth-child(5) > td:nth-child(4)").text shouldBe "£9,800.50"

        nicPart2Table.select("> tbody > tr:nth-child(6) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        nicPart2Table.select("> tbody > tr:nth-child(6) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.incomeTaxAndClass2NicsCharged")
        nicPart2Table.select("> tbody > tr:nth-child(6) > td:nth-child(4)").text shouldBe "£1,450.00"

        nicPart2Table.select("> tbody > tr:nth-child(7) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        nicPart2Table.select("> tbody > tr:nth-child(7) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.incomeTaxAndClass4NicsCharged")
        nicPart2Table.select("> tbody > tr:nth-child(7) > td:nth-child(4)").text shouldBe "£780.00"

        nicPart2Table.select("> tbody > tr:nth-child(8) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        nicPart2Table.select("> tbody > tr:nth-child(8) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.incomeTaxAndClass2NicsAndClass4NicsCharged")
        nicPart2Table.select("> tbody > tr:nth-child(8) > td:nth-child(4)").text shouldBe "£2,150.00"

        nicPart2Table.select("> tbody > tr:nth-child(9) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        nicPart2Table.select("> tbody > tr:nth-child(9) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.gainsOnLifePolicies.totalIncomeTaxDue")
        nicPart2Table.select("> tbody > tr:nth-child(9) > td:nth-child(4)").text shouldBe "£64,500.00"

        // Tax deducted section
        val taxDeductedTable: Element = document.selectById("tax-deducted-table")
        taxDeductedTable.select("> thead > tr:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.head")

        taxDeductedTable.select("> tbody > tr:nth-child(1) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.taxDeductedFromAllEmploymentsAndUkPensionsAndStateBenefits")
        taxDeductedTable.select("> tbody > tr:nth-child(1) > td:nth-child(4)").text shouldBe "£3,200.00"

        taxDeductedTable.select("> tbody > tr:nth-child(2) > td:nth-child(1)").text shouldBe "minus Self Assessment underpayments coded out"
        taxDeductedTable.select("> tbody > tr:nth-child(2) > td:nth-child(4)").text shouldBe "£460.10"

        taxDeductedTable.select("> tbody > tr:nth-child(3) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.balanceOfPayeTax")
        taxDeductedTable.select("> tbody > tr:nth-child(3) > td:nth-child(4)").text shouldBe "£1,220.00"

        taxDeductedTable.select("> tbody > tr:nth-child(4) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.stateBenefits")
        taxDeductedTable.select("> tbody > tr:nth-child(4) > td:nth-child(4)").text shouldBe "£12,500.00"

        taxDeductedTable.select("> tbody > tr:nth-child(5) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.cisAndTradingIncome")
        taxDeductedTable.select("> tbody > tr:nth-child(5) > td:nth-child(4)").text shouldBe "£1,100.00"

        taxDeductedTable.select("> tbody > tr:nth-child(6) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.partnerships")
        taxDeductedTable.select("> tbody > tr:nth-child(6) > td:nth-child(4)").text shouldBe "£400.00"

        taxDeductedTable.select("> tbody > tr:nth-child(7) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.ukLandAndProperty")
        taxDeductedTable.select("> tbody > tr:nth-child(7) > td:nth-child(4)").text shouldBe "£1,600.00"

        taxDeductedTable.select("> tbody > tr:nth-child(8) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.specialWithholdingTaxOrUkTaxPaid")
        taxDeductedTable.select("> tbody > tr:nth-child(8) > td:nth-child(4)").text shouldBe "£800.00"

        taxDeductedTable.select("> tbody > tr:nth-child(9) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.interestReceivedFromUkBanksAndBuildingSocieties")
        taxDeductedTable.select("> tbody > tr:nth-child(9) > td:nth-child(4)").text shouldBe "£2,600.00"

        taxDeductedTable.select("> tbody > tr:nth-child(10) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.voidISAs")
        taxDeductedTable.select("> tbody > tr:nth-child(10) > td:nth-child(4)").text shouldBe "£200.00"

        taxDeductedTable.select("> tbody > tr:nth-child(11) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.taxPaidOther")
        taxDeductedTable.select("> tbody > tr:nth-child(11) > td:nth-child(4)").text shouldBe "£999.90"

        taxDeductedTable.select("> tbody > tr:nth-child(12) > td:nth-child(1)").text shouldBe "Underpaid tax for 2,025 included in your tax code for 2,026"
        taxDeductedTable.select("> tbody > tr:nth-child(12) > td:nth-child(4)").text shouldBe "£1,500.00"

        taxDeductedTable.select("> tbody > tr:nth-child(13) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        taxDeductedTable.select("> tbody > tr:nth-child(13) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.totalTaxDeducted")
        taxDeductedTable.select("> tbody > tr:nth-child(13) > td:nth-child(4)").text shouldBe "£2,100.00"

        taxDeductedTable.select("> tbody > tr:nth-child(15) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        taxDeductedTable.select("> tbody > tr:nth-child(15) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.IncomeTaxOverPaid")
        taxDeductedTable.select("> tbody > tr:nth-child(15) > td:nth-child(4)").text shouldBe "£3,000.00"

        taxDeductedTable.select("> tbody > tr:nth-child(16) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        taxDeductedTable.select("> tbody > tr:nth-child(16) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.incomeTaxAndClass2NicsDue")
        taxDeductedTable.select("> tbody > tr:nth-child(16) > td:nth-child(4)").text shouldBe "£1,450.00"

        taxDeductedTable.select("> tbody > tr:nth-child(17) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        taxDeductedTable.select("> tbody > tr:nth-child(17) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.incomeTaxAndClass4NicsDue")
        taxDeductedTable.select("> tbody > tr:nth-child(17) > td:nth-child(4)").text shouldBe "£780.00"

        taxDeductedTable.select("> tbody > tr:nth-child(18) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        taxDeductedTable.select("> tbody > tr:nth-child(18) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.incomeTaxAndClass2NicsAndClass4NicsDue")
        taxDeductedTable.select("> tbody > tr:nth-child(18) > td:nth-child(4)").text shouldBe "£2,150.00"

        taxDeductedTable.select("> tbody > tr:nth-child(19) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        taxDeductedTable.select("> tbody > tr:nth-child(19) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.taxDeducted.totalIncomeTaxDue")
        taxDeductedTable.select("> tbody > tr:nth-child(19) > td:nth-child(4)").text shouldBe "£64,500.00"

        //  Capital Gains Tax section
        val capitalGainsTaxTable: Element = document.selectById("capital-gains-tax-table")
        capitalGainsTaxTable.select("> thead > tr:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.heading")

        capitalGainsTaxTable.select("> tbody > tr:nth-child(1) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.businessAssetsDisposalAndInvestorsRelief")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(1) > td:nth-child(2)").text shouldBe "£1,200.12"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(1) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 20)
        capitalGainsTaxTable.select("> tbody > tr:nth-child(1) > td:nth-child(4)").text shouldBe "£300.10"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(2) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.residentialPropertyBasicRate")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(2) > td:nth-child(2)").text shouldBe "£5,000.99"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(2) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 20)
        capitalGainsTaxTable.select("> tbody > tr:nth-child(2) > td:nth-child(4)").text shouldBe "£1,700.20"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(3) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.residentialProperty")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(3) > td:nth-child(2)").text shouldBe "£35,000.00"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(3) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 40)
        capitalGainsTaxTable.select("> tbody > tr:nth-child(3) > td:nth-child(4)").text shouldBe "£14,000.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(4) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.otherGainsBasicRate")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(4) > td:nth-child(2)").text shouldBe "£3,300.00"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(4) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 20)
        capitalGainsTaxTable.select("> tbody > tr:nth-child(4) > td:nth-child(4)").text shouldBe "£615.10"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(5) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.otherGains")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(5) > td:nth-child(2)").text shouldBe "£22,400.00"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(5) > td:nth-child(3)").text shouldBe messages("proof-of-your-income.calculation.table.percentage", 40)
        capitalGainsTaxTable.select("> tbody > tr:nth-child(5) > td:nth-child(4)").text shouldBe "£8,960.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(6) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(6) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.taxableCapitalGains")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(6) > td:nth-child(4)").text shouldBe "£1,100.20"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(8) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(8) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.capitalGainsTax")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(8) > td:nth-child(4)").text shouldBe "£200.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(9) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.capitalGainsTaxAdjustment")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(9) > td:nth-child(4)").text shouldBe "£35.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(10) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(10) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.capitalGainsTaxDue")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(10) > td:nth-child(4)").text shouldBe "£940.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(11) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.foreignTaxCreditReliefOnCapitalGains")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(11) > td:nth-child(4)").text shouldBe "£100.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(12) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(12) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.capitalGainsTaxLiability")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(12) > td:nth-child(4)").text shouldBe "£120.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(13) > td:nth-child(1)").text shouldBe "minus Tax on Capital Gains already paid"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(13) > td:nth-child(4)").text shouldBe "£300.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(14) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(14) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.totalCapitalGainsTaxDue")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(14) > td:nth-child(4)").text shouldBe "£200.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(15) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(15) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.capitalGainsTaxOverpaid")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(15) > td:nth-child(4)").text shouldBe "£140.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(17) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(17) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.incomeTaxAndNics2AndCgtDue")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(17) > td:nth-child(4)").text shouldBe "£102.10"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(18) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(18) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.incomeTaxAndNics4AndCgtDue")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(18) > td:nth-child(4)").text shouldBe "£300.50"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(19) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(19) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.incomeTaxAndNics2AndNics4AndCgtDue")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(19) > td:nth-child(4)").text shouldBe "£400.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(20) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(20) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.incomeTaxAndCgtDue")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(20) > td:nth-child(4)").text shouldBe "£1,200.00"
        // TODO this valus is missing in the current API version
        capitalGainsTaxTable.select("> tbody > tr:nth-child(21) > td:nth-child(1)").text shouldBe "plus Tax already refunded in the year"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(21) > td:nth-child(4)").text shouldBe "£999.90"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(22) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(22) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.taxOverpaid")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(22) > td:nth-child(4)").text shouldBe "£3,000.00"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(23) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(23) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.totalTaxAndNationalInsuranceContributionsDue")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(23) > td:nth-child(4)").text shouldBe "£2,500.30"

        capitalGainsTaxTable.select("> tbody > tr:nth-child(24) > td:nth-child(1)") hasClass "govuk-table__cell govuk-table__cell govuk-!-font-weight-bold"
        capitalGainsTaxTable.select("> tbody > tr:nth-child(24) > td:nth-child(1)").text shouldBe messages("proof-of-your-income.calculation.table.capitalGainsTax.totalTaxDue")
        capitalGainsTaxTable.select("> tbody > tr:nth-child(24) > td:nth-child(4)").text shouldBe "£19,300.30"
      }
    }
    "provided with values in viewModel and calculation is not confirmed" should {
      val viewModel = ProofOfYourIncomeCalculationViewModel(
        calculationType = Some("IF"),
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
          totalIncomeReceived = Some(29_100)
        )),
        messages = None,
        utr = Some("utr-123"))
      lazy val view = proofOfYourIncomeCalculationView(backUrl = Some(backUrl), isAgent = false, viewModel = viewModel)

      "have correct header" in new Setup(view) {
        document.getElementById("heading").text shouldBe messages("proof-of-your-income.calculation.title")
      }
      "have correct paragraph about completed return" in new Setup(view) {
        document.getElementById("calculation-not-complete-p").text shouldBe messages("proof-of-your-income.calculation.not-completed.p")
      }
      "have table present" in new Setup(view) {
        document.select(Selectors.id("income-received-table")).nonEmpty shouldBe true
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
        rows.get(22).select("td").get(1).text shouldBe "£29,100.00"
      }
    }

  }

}
