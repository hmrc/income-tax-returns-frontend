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

package models.liabilitycalculation.viewmodels

import models.liabilitycalculation.sa302.Data
import uk.gov.hmrc.auth.core.retrieve.Name

case class DefinedField(name: String, value: BigDecimal)

case class ProofOfYourIncomeCalculationViewModel(
                                                calculationType: Option[String],
                                                name: Option[Name],
                                                startYear: String,
                                                endYear: String,
                                                sa302Data: Option[Data],
                                                utr: Option[String]
                                                ) {

  val isCalculationConfirmed: Boolean = calculationType.exists(t => t == "DF" || t == "CA")

  val usersName: Option[String] =
    name.flatMap: record =>
      val parts = Seq(record.name, record.lastName).flatten
      Option.when(parts.nonEmpty)(parts.mkString(" "))

  def incomeReceivedRowData: Seq[(String, BigDecimal, Boolean)] = {
    def amountRow(
      messageKey: String,
      amountOpt: Option[BigDecimal],
      bold: Boolean = false
    ): Option[(String, BigDecimal, Boolean)] =
      amountOpt.filter(_ > 0).map { amount =>
        (messageKey, amount, bold)
      }

    if (sa302Data.isDefined) {
      Seq(
        amountRow("payFromAllEmployments", sa302Data.flatMap(_.payFromAllEmployments)),
        amountRow("benefitsAndExpensesReceived", sa302Data.flatMap(_.benefitsAndExpensesReceived)),
        amountRow("allowableExpenses", sa302Data.flatMap(_.allowableExpenses)),
        amountRow("totalFromAllEmployments", sa302Data.flatMap(_.totalFromAllEmployments).map(BigDecimal(_))),
        amountRow("shareSchemes", sa302Data.flatMap(_.shareSchemes)),
        amountRow("selfEmploymentProfit", sa302Data.flatMap(_.selfEmploymentProfit).map(BigDecimal(_))),
        amountRow("profitFromPartnerships", sa302Data.flatMap(_.profitFromPartnerships)),
        amountRow("interestFromPartnerships", sa302Data.flatMap(_.interestFromPartnerships)),
        amountRow("dividendsFromPartnerships", sa302Data.flatMap(_.dividendsFromPartnerships)),
        amountRow("ukLandAndPropertyProfit", sa302Data.flatMap(_.ukLandAndPropertyProfit).map(BigDecimal(_))),
        amountRow("foreignProperty", sa302Data.flatMap(_.foreignProperty).map(BigDecimal(_))),
        amountRow("foreignIncome", sa302Data.flatMap(_.foreignIncome)),
        amountRow("dividendsFromForeignCompanies", sa302Data.flatMap(_.dividendsFromForeignCompanies).map(BigDecimal(_))),
        amountRow("foreignSavings", sa302Data.flatMap(_.foreignSavings).map(BigDecimal(_))),
        amountRow("foreignGainsOnLifePoliciesAsTaxPaid", sa302Data.flatMap(_.foreignGainsOnLifePoliciesAsTaxPaid).map(BigDecimal(_))),
        amountRow("interestFromUKBanks", sa302Data.flatMap(_.interestFromUKBanks).map(BigDecimal(_))),
        amountRow("dividendsFromUKCompanies", sa302Data.flatMap(_.dividendsFromUKCompanies).map(BigDecimal(_))),
        amountRow("ukPensionsAndStateBenefits", sa302Data.flatMap(_.ukPensionsAndStateBenefits)),
        amountRow("gainsOnLifeInsurancePolicies", sa302Data.flatMap(_.gainsOnLifeInsurancePolicies).map(BigDecimal(_))),
        amountRow("gainsOnLifeInsurancePoliciesAsTaxPaid", sa302Data.flatMap(_.gainsOnLifeInsurancePoliciesAsTaxPaid).map(BigDecimal(_))),
        amountRow("otherIncome", sa302Data.flatMap(_.otherIncome)),
        amountRow("redundancyLumpSumsAndCompensation", sa302Data.flatMap(_.redundancyLumpSumsAndCompensation)),
        amountRow("totalIncomeReceived", sa302Data.flatMap(_.totalIncomeReceived).map(BigDecimal(_)), bold = true)
      ).flatten
    } else {
      Seq.empty
    }
  }
}