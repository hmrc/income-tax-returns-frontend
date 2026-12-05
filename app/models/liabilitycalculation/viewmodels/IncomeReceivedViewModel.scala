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

case class IncomeReceivedViewModel(
                           payFromAllEmployments: Option[BigDecimal],
                           benefitsAndExpensesReceived: Option[BigDecimal],
                           allowableExpenses: Option[BigDecimal],
                           totalFromAllEmployments: Option[Int],
                           shareSchemes: Option[BigDecimal],
                           selfEmploymentProfit: Option[Int],
                           profitFromPartnerships: Option[BigDecimal],
                           interestFromPartnerships: Option[BigDecimal],
                           dividendsFromPartnerships: Option[BigDecimal],
                           ukLandAndPropertyProfit: Option[Int],
                           foreignProperty: Option[Int],
                           foreignIncome: Option[BigDecimal],
                           dividendsFromForeignCompanies: Option[Int],
                           foreignSavings: Option[Int],
                           foreignGainsOnLifePoliciesAsTaxPaid: Option[Int],
                           interestFromUKBanks: Option[Int],
                           dividendsFromUKCompanies: Option[Int],
                           ukPensionsAndStateBenefits: Option[BigDecimal],
                           gainsOnLifeInsurancePolicies: Option[Int],
                           gainsOnLifeInsurancePoliciesAsTaxPaid: Option[Int],
                           otherIncome: Option[BigDecimal],
                           redundancyLumpSumsAndCompensation: Option[BigDecimal],
                           totalIncomeReceived: Option[Int]
                         ){}
object IncomeReceivedViewModel {

  def empty: IncomeReceivedViewModel = IncomeReceivedViewModel(Some(0),Some(0),Some(0),Some(0),Some(0),Some(0),Some(0),
    Some(0),Some(0),Some(0),Some(0),Some(0),Some(0),Some(0),Some(0),Some(0),Some(0),Some(0),Some(0),Some(0),Some(0),
    Some(0),Some(0))

  def apply(data: Data): IncomeReceivedViewModel = IncomeReceivedViewModel(
    data.payFromAllEmployments,
    data.benefitsAndExpensesReceived,
    data.allowableExpenses,
    data.totalFromAllEmployments,
    data.shareSchemes,
    data.selfEmploymentProfit,
    data.profitFromPartnerships,
    data.interestFromPartnerships,
    data.dividendsFromPartnerships,
    data.ukLandAndPropertyProfit,
    data.foreignProperty,
    data.foreignIncome,
    data.dividendsFromForeignCompanies,
    data.foreignSavings,
    data.foreignGainsOnLifePoliciesAsTaxPaid,
    data.interestFromUKBanks,
    data.dividendsFromUKCompanies,
    data.ukPensionsAndStateBenefits,
    data.gainsOnLifeInsurancePolicies,
    data.gainsOnLifeInsurancePoliciesAsTaxPaid,
    data.otherIncome,
    data.redundancyLumpSumsAndCompensation,
    data.totalIncomeReceived
  )
}
