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

import enums.{CalculationReasonType, CalculationType, PlanType, TaxRegimeType}
import models.liabilitycalculation.*
import play.api.libs.json.{Json, OFormat}

sealed trait TaxLiabilitySummaryDataSA302ResponseModel

case class TaxLiabilitySummaryDataSA302Error(status: Int, message: String) extends TaxLiabilitySummaryDataSA302ResponseModel

case class TaxLiabilitySummaryDataSA302Model(
                                              metadata: Metadata,
                                              data: Option[Data],
                                              messages: Option[Messages]) extends TaxLiabilitySummaryDataSA302ResponseModel

object TaxLiabilitySummaryDataSA302Model {
  given format: OFormat[TaxLiabilitySummaryDataSA302Model] = Json.format[TaxLiabilitySummaryDataSA302Model]
}

case class Metadata(
                     calculationId: String,
                     taxYear: Int,
                     calculationReason: CalculationReasonType,
                     calculationTimestamp: String,
                     calculationType: CalculationType,
                     taxRegime: TaxRegimeType,
                     uniqueTaxpayerReference: String
                   )

object Metadata {
  given format: OFormat[Metadata] = Json.format[Metadata]
}

case class Data(
                 payFromAllEmployments: Option[BigDecimal] = None,
                 benefitsAndExpensesReceived: Option[BigDecimal] = None,
                 allowableExpenses: Option[BigDecimal] = None,
                 totalFromAllEmployments: Option[Int] = None,
                 shareSchemes: Option[BigDecimal] = None,
                 selfEmploymentProfit: Option[Int] = None,
                 profitFromPartnerships: Option[BigDecimal] = None,
                 interestFromPartnerships: Option[BigDecimal] = None,
                 dividendsFromPartnerships: Option[BigDecimal] = None,
                 ukLandAndPropertyProfit: Option[Int] = None,
                 foreignProperty: Option[Int] = None,
                 foreignIncome: Option[BigDecimal] = None,
                 dividendsFromForeignCompanies: Option[Int] = None,
                 foreignSavings: Option[Int] = None,
                 foreignGainsOnLifePoliciesAsTaxPaid: Option[Int] = None,
                 interestFromUKBanks: Option[Int] = None,
                 dividendsFromUKCompanies: Option[Int] = None,
                 ukPensionsAndStateBenefits: Option[BigDecimal] = None,
                 gainsOnLifeInsurancePolicies: Option[Int] = None,
                 gainsOnLifeInsurancePoliciesAsTaxPaid: Option[Int] = None,
                 otherIncome: Option[BigDecimal] = None,
                 redundancyLumpSumsAndCompensation: Option[BigDecimal] = None,
                 totalIncomeReceived: Int = 0,
                 paymentsToRetirementAnnuityContract: Option[BigDecimal] = None,
                 incomeTaxRelief: Option[Int] = None,
                 capitalGainLosses: Option[Int] = None,
                 tradeUnionDeathBenefitsPayments: Option[BigDecimal] = None,
                 postCessationTradeReceipts: Option[BigDecimal] = None,
                 qualifyingLoanInterestPayments: Option[BigDecimal] = None,
                 annuities: Option[BigDecimal] = None,
                 giftOfInvestmentsAndPropertyToCharity: Option[Int] = None,
                 personalAllowance: Option[Int] = None,
                 reducedPersonalAllowance: Option[Int] = None,
                 marriageAllowanceTransfer: Option[BigDecimal] = None,
                 totalAllowancesAndDeductions: Int = 0,
                 totalTaxableIncomeDue: Int = 0,
                 basicRateLimitExtension: Option[BasicRateLimitExtension] = None,
                 payPensionsProfit: Option[PayPensionsProfit] = None,
                 property: Option[Property] = None,
                 savingsAndGains: Option[SavingsAndGains] = None,
                 dividends: Option[Dividends] = None,
                 redundancyAndLumpSumsAndCompensation: Option[RedundancyAndLumpSumsAndCompensation] = None,
                 gainsOnLifePolicies: Option[GainsOnLifePolicies] = None,
                 totalChargedTaxableIncome: Int = 0,
                 incomeTaxDueAfterAllowancesAndReliefs: BigDecimal = BigDecimal(0),
                 totalTaxableTransitionProfit: Option[BigDecimal] = None,
                 taxDueOnTransitionProfit: Option[BigDecimal] = None,
                 totalIncomeTaxDueAfterAllowancesAndReliefs: Option[BigDecimal] = None,
                 deficiencyRelief: Option[BigDecimal] = None,
                 topSlicingRelief: Option[BigDecimal] = None,
                 ventureCapitalTrustRelief: Option[BigDecimal] = None,
                 enterpriseInvestmentSchemeRelief: Option[BigDecimal] = None,
                 seedEnterpriseInvestmentSchemeRelief: Option[BigDecimal] = None,
                 communityInvestmentTaxRelief: Option[BigDecimal] = None,
                 maintenanceAndAlimonyPaid: Option[BigDecimal] = None,
                 marriageAllowanceTransferDetails: Option[MarriageAllowanceTransferDetails] = None,
                 reliefForFinanceCosts: Option[ReliefForFinanceCosts] = None,
                 reliefForLoanInterestFromInvestments: Option[ReliefForLoanInterestFromInvestments] = None,
                 basicRateDifferenceTaxReduction: Option[BigDecimal] = None,
                 foreignTaxCreditRelief: Option[BigDecimal] = None,
                 reliefClaimedOnQualifyingDistribution: Option[BigDecimal] = None,
                 notionalTaxFromGainsOnLifePolicies: Option[BigDecimal] = None,
                 incomeTaxDueAfterTaxDeductions: Option[BigDecimal] = None,
                 giftAid: Option[GiftAid] = None,
                 basicRateDifferenceTaxCharged: Option[BigDecimal] = None,
                 pensionSavingsTaxCharges: Option[PensionSavingsTaxCharges] = None,
                 statePensionLumpSum: Option[StatePensionLumpSum] = None,
                 highIncomeChildBenefitCharge: Option[BigDecimal] = None,
                 winterFuelPayments: Option[BigDecimal] = None,
                 underpaidTaxForEarlierYears: Option[BigDecimal] = None,
                 incomeTaxLiability: Option[BigDecimal] = None,
                 incomeTaxDue: Option[BigDecimal] = None,
                 nics: Option[Nics] = None,
                 studentLoanRepayments: Option[Seq[StudentLoanRepayments]] = None,
                 annuityAndRoyaltyPayments: Option[AnnuityAndRoyaltyPayments] = None,
                 incomeTaxAndClass2NicsCharged: Option[BigDecimal] = None,
                 incomeTaxAndClass4NicsCharged: Option[BigDecimal] = None,
                 incomeTaxAndClass2NicsAndClass4NicsCharged: Option[BigDecimal] = None,
                 taxDeductedFromAllEmploymentsAndUkPensionsAndStateBenefits: Option[BigDecimal] = None,
                 saUnderpaymentsCodedOut: Option[BigDecimal] = None,
                 balanceOfPayeTax: Option[BigDecimal] = None,
                 stateBenefits: Option[BigDecimal] = None,
                 cisAndTradingIncome: Option[BigDecimal] = None,
                 partnerships: Option[BigDecimal] = None,
                 ukLandAndProperty: Option[BigDecimal] = None,
                 specialWithholdingTaxOrUkTaxPaid: Option[BigDecimal] = None,
                 interestReceivedFromUkBanksAndBuildingSocieties: Option[BigDecimal] = None,
                 voidISAs: Option[BigDecimal] = None,
                 underpaidTaxAdjustedInLaterTaxYear: Option[BigDecimal] = None,
                 totalTaxDeducted: Option[BigDecimal] = None,
                 incomeTaxOverPaid: Option[BigDecimal] = None,
                 incomeTaxAndClass2NicsDue: Option[BigDecimal] = None,
                 incomeTaxAndClass4NicsDue: Option[BigDecimal] = None,
                 incomeTaxAndClass2NicsAndClass4NicsDue: Option[BigDecimal] = None,
                 totalIncomeTaxDue: Option[BigDecimal] = None,
                 businessAssetsDisposalAndInvestorsRelief: Option[BusinessAssetsDisposalAndInvestorsRelief] = None,
                 residentialProperty: Option[ResidentialProperty] = None,
                 otherGains: Option[OtherGains] = None,
                 taxableCapitalGains: Option[BigDecimal] = None,
                 capitalGainsTax: Option[BigDecimal] = None,
                 capitalGainsTaxAdjustment: Option[BigDecimal] = None,
                 capitalGainsTaxDue: Option[BigDecimal] = None,
                 foreignTaxCreditReliefOnCapitalGains: Option[BigDecimal] = None,
                 capitalGainsTaxLiability: Option[BigDecimal] = None,
                 taxOnCapitalGainsAlreadyPaid: Option[BigDecimal] = None,
                 totalCapitalGainsTaxDue: Option[BigDecimal] = None,
                 capitalGainsTaxOverpaid: Option[BigDecimal] = None,
                 incomeTaxAndNics2AndCgtDue: Option[BigDecimal] = None,
                 incomeTaxAndNics4AndCgtDue: Option[BigDecimal] = None,
                 incomeTaxAndNics2AndNics4AndCgtDue: Option[BigDecimal] = None,
                 incomeTaxAndCgtDue: Option[BigDecimal] = None,
                 taxAlreadyRefundedInTheYear: Option[BigDecimal] = None,
                 taxOverpaid: Option[BigDecimal] = None,
                 totalTaxAndNationalInsuranceContributionsDue: Option[BigDecimal] = None,
                 totalTaxDue: Option[BigDecimal] = None
               )


object Data {
  given format: OFormat[Data] = Json.format[Data]
}

case class BasicRateLimitExtension(
                                    extendedBasicRateBand: Option[BigDecimal],
                                    pensionContributions: Option[BigDecimal],
                                    giftAidPayments: Option[Int]
                                  )

object BasicRateLimitExtension {
  given format: OFormat[BasicRateLimitExtension] = Json.format[BasicRateLimitExtension]
}

case class TaxBands(
                     name: String,
                     rate: BigDecimal,
                     income: Int,
                     taxAmount: BigDecimal
                   )

object TaxBands {
  given format: OFormat[TaxBands] = Json.format[TaxBands]
}

case class PayPensionsProfit(taxBands: Option[Seq[TaxBands]])

object PayPensionsProfit {
  given format: OFormat[PayPensionsProfit] = Json.format[PayPensionsProfit]
}

case class Property(taxBands: Seq[TaxBands])

object Property {
  given format: OFormat[Property] = Json.format[Property]
}

case class SavingsAndGains(taxBands: Option[Seq[TaxBands]])

object SavingsAndGains {
  given format: OFormat[SavingsAndGains] = Json.format[SavingsAndGains]
}

case class Dividends(taxBands: Option[Seq[TaxBands]])

object Dividends {
  given format: OFormat[Dividends] = Json.format[Dividends]
}

case class RedundancyAndLumpSumsAndCompensation(taxBands: Option[Seq[TaxBands]])

object RedundancyAndLumpSumsAndCompensation {
  given format: OFormat[RedundancyAndLumpSumsAndCompensation] = Json.format[RedundancyAndLumpSumsAndCompensation]
}

case class GainsOnLifePolicies(taxBands: Option[Seq[TaxBands]])

object GainsOnLifePolicies {
  given format: OFormat[GainsOnLifePolicies] = Json.format[GainsOnLifePolicies]
}

case class MarriageAllowanceTransferDetails(
                                             amount: BigDecimal,
                                             rate: BigDecimal,
                                             marriageAllowanceRelief: BigDecimal
                                           )

object MarriageAllowanceTransferDetails {
  given format: OFormat[MarriageAllowanceTransferDetails] = Json.format[MarriageAllowanceTransferDetails]
}

case class ReliefForFinanceCosts(
                                  amount: BigDecimal,
                                  rate: BigDecimal,
                                  totalResidentialFinanceCostsRelief: BigDecimal
                                )

object ReliefForFinanceCosts {
  given format: OFormat[ReliefForFinanceCosts] = Json.format[ReliefForFinanceCosts]
}

case class ReliefForLoanInterestFromInvestments(amount: BigDecimal, rate: Float, loanInterestFromInvestmentsRelief: BigDecimal)

object ReliefForLoanInterestFromInvestments {
  given format: OFormat[ReliefForLoanInterestFromInvestments] = Json.format[ReliefForLoanInterestFromInvestments]
}
case class GiftAid(
                    incomeTaxDueOnGiftAidPayments: BigDecimal,
                    rate: BigDecimal,
                    grossGiftAidPayments: Int
                  )

object GiftAid {
  given format: OFormat[GiftAid] = Json.format[GiftAid]
}

case class PensionSavingsTaxCharges(totalPensionSavingsCharges: Option[BigDecimal],
                                    totalTaxPaid: Option[BigDecimal],
                                    grossPensionCharges: Option[BigDecimal])

object PensionSavingsTaxCharges {
  given format: OFormat[PensionSavingsTaxCharges] = Json.format[PensionSavingsTaxCharges]
}

case class StatePensionLumpSum(
                                amount: BigDecimal,
                                rate: BigDecimal,
                                statePensionLumpSumCharges: BigDecimal
                              )

object StatePensionLumpSum {
  given format: OFormat[StatePensionLumpSum] = Json.format[StatePensionLumpSum]
}

case class Class2Nics(totalClass2NicsDue: BigDecimal)

object Class2Nics {
  given format: OFormat[Class2Nics] = Json.format[Class2Nics]
}

case class Nic4Bands(
                      rate: BigDecimal,
                      income: Int,
                      amount: BigDecimal
                    )

object Nic4Bands {
  given format: OFormat[Nic4Bands] = Json.format[Nic4Bands]
}

case class Class4Nics(
                       totalClass4NicsDue: BigDecimal,
                       nic4Bands: Seq[Nic4Bands]
                     )

object Class4Nics {
  given format: OFormat[Class4Nics] = Json.format[Class4Nics]
}

case class Nics(
                 totalClass2AndClass4NicsDue: BigDecimal,
                 class4Nics: Option[Class4Nics],
                 class2Nics: Option[Class2Nics]
               )

object Nics {
  given format: OFormat[Nics] = Json.format[Nics]
}

case class StudentLoanRepayments(
                                  planType: PlanType,
                                  amount: BigDecimal
                                )

object StudentLoanRepayments {
  given format: OFormat[StudentLoanRepayments] = Json.format[StudentLoanRepayments]
}

case class AnnuityAndRoyaltyPayments (amount: BigDecimal, rate: Float, taxDueOnAnnuityAndRoyaltyPayments: BigDecimal)

object AnnuityAndRoyaltyPayments {
  given format: OFormat[AnnuityAndRoyaltyPayments] = Json.format[AnnuityAndRoyaltyPayments]
}

case class BusinessAssetsDisposalAndInvestorsRelief(
                                                     taxableGains: BigDecimal,
                                                     rate: BigDecimal,
                                                     taxAmount: BigDecimal
                                                   )

object BusinessAssetsDisposalAndInvestorsRelief {
  given format: OFormat[BusinessAssetsDisposalAndInvestorsRelief] = Json.format[BusinessAssetsDisposalAndInvestorsRelief]
}

case class CgtTaxBands(name: String,
                       rate: BigDecimal,
                       income: BigDecimal,
                       taxAmount: BigDecimal
                      )

object CgtTaxBands {
  given format: OFormat[CgtTaxBands] = Json.format[CgtTaxBands]
}

case class ResidentialProperty(cgtTaxBands: Option[Seq[CgtTaxBands]])

object ResidentialProperty {
  given format: OFormat[ResidentialProperty] = Json.format[ResidentialProperty]
}

case class OtherGains(
                       cgtTaxBands: Option[Seq[CgtTaxBands]]
                     )

object OtherGains {
  given format: OFormat[OtherGains] = Json.format[OtherGains]
}

case class Message(id: String, text: String)

object Message {
  given format: OFormat[Message] = Json.format[Message]
}

case class Messages(info: Option[Seq[Message]])

object Messages {
  given format: OFormat[Messages] = Json.format[Messages]
}

