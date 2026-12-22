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

import enums.PlanType
import models.liabilitycalculation.sa302.{CgtTaxBands, Data, Messages, TaxBands}
import uk.gov.hmrc.auth.core.retrieve.Name

case class DefinedField(name: String, value: BigDecimal)

case class ProofOfYourIncomeCalculationViewModel(
                                                  calculationType: Option[String],
                                                  name: Option[Name],
                                                  startYear: String,
                                                  endYear: String,
                                                  sa302Data: Option[Data],
                                                  messages: Option[Messages],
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

  def incomeReceivedRowDataLastPart: Seq[(String, BigDecimal, Boolean)] = {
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
        amountRow("paymentsToRetirementAnnuityContract", sa302Data.flatMap(_.paymentsToRetirementAnnuityContract)),
        amountRow("incomeTaxRelief", sa302Data.flatMap(_.incomeTaxRelief).map(BigDecimal(_))),
        amountRow("capitalGainsLosses", sa302Data.flatMap(_.capitalGainLosses).map(BigDecimal(_))),
        amountRow("tradeUnionDeathBenefitsPayments", sa302Data.flatMap(_.tradeUnionDeathBenefitsPayments)),
        amountRow("postCessationTradeReceipts", sa302Data.flatMap(_.postCessationTradeReceipts)),
        amountRow("qualifyingLoanInterestPayments", sa302Data.flatMap(_.qualifyingLoanInterestPayments)),
        amountRow("annuities", sa302Data.flatMap(_.annuities)),
        amountRow("giftOfInvestmentsAndPropertyToCharity", sa302Data.flatMap(_.giftOfInvestmentsAndPropertyToCharity).map(BigDecimal(_))),
        amountRow("personalAllowance", sa302Data.flatMap(_.personalAllowance).map(BigDecimal(_))),
        amountRow("reducedPersonalAllowance", sa302Data.flatMap(_.reducedPersonalAllowance).map(BigDecimal(_))),
        amountRow("marriageAllowanceTransfer", sa302Data.flatMap(_.marriageAllowanceTransfer)),
        amountRow("totalAllowancesAndDeductions", sa302Data.flatMap(_.totalAllowancesAndDeductions).map(BigDecimal(_)), bold = true),
        amountRow("totalTaxableIncomeDue", sa302Data.flatMap(_.totalTaxableIncomeDue).map(BigDecimal(_)), bold = true)
      ).flatten
    } else {
      Seq.empty
    }
  }

  def payPensionsAndProfitRowData: Seq[(String, Int, BigDecimal, BigDecimal, Boolean)] = {
    val taxBands = for {
      sa302Data <- sa302Data
      ppp <- sa302Data.payPensionsProfit
      tb <- ppp.taxBands
    } yield tb

    getTaxBandsRowData(taxBands)

  }

  private def getTaxBandsRowData(maybeTaxBands: Option[Seq[TaxBands]]) = {
    maybeTaxBands match {
      case Some(tb) => tb.map { tbr =>
        (getTaxBandAsMessageKey(tbr.name), tbr.income, tbr.rate, tbr.taxAmount, false)
      }
      case _ => Seq.empty
    }
  }

  private def getTaxBandAsMessageKey(taxBandName: String): String = {
    taxBandName match {
      case "SSR" => "startingRate"
      case "SRT" => "starterRate"
      case "BRT" => "basicRate"
      case "IRT" => "intermediateRate"
      case "HRT" => "higherRate"
      case "AVRT" => "advancedRate"
      case "ART" => "additionalRate"
      case "ZRTBR" => "basicRateBandAtNilRate"
      case "ZRTHR" => "higherRateBandAtNilRate"
      case "ZRTAR" => "additionalRateBandAtNilRate"
    }
  }

  def savingsAndGainsRowData: Seq[(String, Int, BigDecimal, BigDecimal, Boolean)] = {
    val taxBands = for {
      sa302Data <- sa302Data
      sg <- sa302Data.savingsAndGains
      tb <- sg.taxBands
    } yield tb

    getTaxBandsRowData(taxBands)
  }

  def dividendsFromCompaniesRowData: Seq[(String, Int, BigDecimal, BigDecimal, Boolean)] = {
    if (sa302Data.isDefined) {
      val taxBands = for {
        sa302Data <- sa302Data
        sg <- sa302Data.dividends
        tb <- sg.taxBands
      } yield tb

      getTaxBandsRowData(taxBands)

    } else {
      Seq.empty
    }
  }

  def redundancyAndLumpSumsAndCompensationRowData: Seq[(String, Int, BigDecimal, BigDecimal, Boolean)] = {
    val taxBands = for {
      sa302Data <- sa302Data
      sg <- sa302Data.redundancyAndLumpSumsAndCompensation
      tb <- sg.taxBands
    } yield tb

    getTaxBandsRowData(taxBands)
  }

// TODO This will be implemented when the new version of API will be done by this Jira ticket https://jira.tools.tax.service.gov.uk/browse/MISUV-12422
  def propertyRowData: Seq[(String, Int, BigDecimal, BigDecimal, Boolean)] = {
    val taxBands = for {
      sa302Data <- sa302Data
      sg <- sa302Data.redundancyAndLumpSumsAndCompensation
      tb <- sg.taxBands
    } yield tb

    getTaxBandsRowData(taxBands)
  }

  def gainsOnLifePoliciesRowData: Seq[(String, Int, BigDecimal, BigDecimal, Boolean)] = {
    val taxBands = for {
      sa302Data <- sa302Data
      sg <- sa302Data.gainsOnLifePolicies
      tb <- sg.taxBands
    } yield tb

    getTaxBandsRowData(taxBands)
  }

  def gainsOnLifePoliciesPart2RowData: Seq[(String, BigDecimal, Boolean)] = {
    def amountRow(
                   messageKey: String,
                   amountOpt: Option[BigDecimal],
                   bold: Boolean = false
                 ): Option[(String, BigDecimal, Boolean)] =
      amountOpt.filter(_ > 0).map { total =>
        (messageKey, total, bold)
      }

    if (sa302Data.isDefined) {
      Seq(
        amountRow("totalChargedTaxableIncome", sa302Data.flatMap(_.totalChargedTaxableIncome).map(BigDecimal(_)), bold = true),
        amountRow("incomeTaxDueAfterAllowancesAndReliefs", sa302Data.flatMap(_.incomeTaxDueAfterAllowancesAndReliefs), bold = true),
        //        TODO this field is missing on the API. Needs to be checked
        amountRow("totalTaxableTransitionProfit", Some(BigDecimal(0)), bold = true),
        amountRow("taxDueOnTransitionProfit", sa302Data.flatMap(_.taxDueOnTransitionProfit)),
        amountRow("totalIncomeTaxDueAfterAllowancesAndReliefs", sa302Data.flatMap(_.totalIncomeTaxDueAfterAllowancesAndReliefs), bold = true)
      ).flatten
    } else {
      Seq.empty
    }
  }

  def gainsOnLifePoliciesPart3RowData: Seq[(String, BigDecimal, Boolean)] = {
    def amountRow(
                   messageKey: String,
                   amountOpt: Option[BigDecimal],
                   bold: Boolean = false
                 ): Option[(String, BigDecimal, Boolean)] =
      amountOpt.filter(_ > 0).map { total =>
        (messageKey, total, bold)
      }

    if (sa302Data.isDefined) {
      Seq(
        amountRow("deficiencyRelief", sa302Data.flatMap(_.deficiencyRelief)),
        amountRow("topSlicingRelief", sa302Data.flatMap(_.topSlicingRelief)),
        amountRow("ventureCapitalTrustRelief", sa302Data.flatMap(_.ventureCapitalTrustRelief)),
        amountRow("enterpriseInvestmentSchemeRelief", sa302Data.flatMap(_.enterpriseInvestmentSchemeRelief)),
        amountRow("seedEnterpriseInvestmentSchemeRelief", sa302Data.flatMap(_.seedEnterpriseInvestmentSchemeRelief)),
        amountRow("communityInvestmentTaxRelief", sa302Data.flatMap(_.communityInvestmentTaxRelief)),
        amountRow("maintenanceAndAlimonyPaid", sa302Data.flatMap(_.maintenanceAndAlimonyPaid))
      ).flatten
    } else {
      Seq.empty
    }
  }

  def gainsOnLifePoliciesPart4RowData: Seq[(String, BigDecimal, Boolean)] = {
    def amountRow(
                   messageKey: String,
                   amountOpt: Option[BigDecimal],
                   bold: Boolean = false
                 ): Option[(String, BigDecimal, Boolean)] =
      amountOpt.filter(_ > 0).map { total =>
        (messageKey, total, bold)
      }

    if (sa302Data.isDefined) {
      Seq(
        amountRow("basicRateDifferenceTaxReduction", sa302Data.flatMap(_.basicRateDifferenceTaxReduction)),
        amountRow("foreignTaxCreditRelief", sa302Data.flatMap(_.foreignTaxCreditRelief)),
        amountRow("reliefClaimedOnQualifyingDistribution", sa302Data.flatMap(_.reliefClaimedOnQualifyingDistribution)),
        amountRow("notionalTaxFromGainsOnLifePolicies", sa302Data.flatMap(_.notionalTaxFromGainsOnLifePolicies)),
        amountRow("incomeTaxDueAfterTaxDeductions", sa302Data.flatMap(_.incomeTaxDueAfterTaxDeductions), bold = true)
      ).flatten
    } else {
      Seq.empty
    }
  }

  def gainsOnLifePoliciesPart5RowData: Seq[(String, BigDecimal, Boolean)] = {
    def amountRow(
                   messageKey: String,
                   amountOpt: Option[BigDecimal],
                   bold: Boolean = false
                 ): Option[(String, BigDecimal, Boolean)] =
      amountOpt.filter(_ > 0).map { total =>
        (messageKey, total, bold)
      }

    if (sa302Data.isDefined) {
      Seq(
        amountRow("highIncomeChildBenefitCharge", sa302Data.flatMap(_.highIncomeChildBenefitCharge)),
        //        TODO this winterFuelPayments filed is missing in the current API version
        amountRow("winterFuelPayments", Some(BigDecimal(999.90))),
        amountRow("underpaidTaxForEarlierYears", sa302Data.flatMap(_.underpaidTaxForEarlierYears)),
        amountRow("incomeTaxLiability", sa302Data.flatMap(_.incomeTaxLiability), bold = true),
        amountRow("incomeTaxDue", sa302Data.flatMap(_.incomeTaxDue), bold = true)
      ).flatten
    } else {
      Seq.empty
    }
  }


  def incomeTaxAndClass2AndClass4NICRowData: Seq[(String, BigDecimal, Boolean)] = {
    def amountRow(
                   messageKey: String,
                   amountOpt: Option[BigDecimal],
                   bold: Boolean = false
                 ): Option[(String, BigDecimal, Boolean)] =
      amountOpt.filter(_ > 0).map { total =>
        (messageKey, total, bold)
      }

    if (sa302Data.isDefined) {
      Seq(
        amountRow("incomeTaxAndClass2NicsCharged", sa302Data.flatMap(_.incomeTaxAndClass2NicsDue), bold = true),
        amountRow("incomeTaxAndClass4NicsCharged", sa302Data.flatMap(_.incomeTaxAndClass4NicsDue), bold = true),
        amountRow("incomeTaxAndClass2NicsAndClass4NicsCharged", sa302Data.flatMap(_.incomeTaxAndClass2NicsAndClass4NicsDue), bold = true),
        amountRow("totalIncomeTaxDue", sa302Data.flatMap(_.totalIncomeTaxDue), bold = true)
      ).flatten
    } else {
      Seq.empty
    }
  }

  def totalNIC2AndNIC4RowData: Seq[(String, BigDecimal, Boolean)] = {
    def amountRow(
                   messageKey: String,
                   amountOpt: Option[BigDecimal],
                   bold: Boolean = false
                 ): Option[(String, BigDecimal, Boolean)] =
      amountOpt.filter(_ > 0).map { total =>
        (messageKey, total, bold)
      }

    if (sa302Data.isDefined) {
      Seq(
        amountRow("class2NationalInsuranceContributions", sa302Data.flatMap(_.nics.flatMap(_.class2Nics.map(_.totalClass2NicsDue)))),
        amountRow("totalClass2NationalInsuranceContributionsDue", sa302Data.flatMap(_.nics.flatMap(_.class2Nics.map(_.totalClass2NicsDue))), bold = true),
        amountRow("totalClass4NationalInsuranceContributionsDue", sa302Data.flatMap(_.nics.flatMap(_.class4Nics.map(_.totalClass4NicsDue))), bold = true),
        amountRow("totalClass2AndClass4NicsDue", sa302Data.flatMap(_.nics.map(_.totalClass2AndClass4NicsDue)), bold = true)
      ).flatten
    } else {
      Seq.empty
    }
  }

  def studentLoanRepaymentRowData: Seq[(String, BigDecimal, Boolean)] = {
    if (sa302Data.isDefined) {
      val studentLoanRepayments = for {
        sa302Data <- sa302Data
        slr <- sa302Data.studentLoanRepayments
      } yield slr

      studentLoanRepayments.map(_.filter(_.amount > 0)) match {
        case Some(slr) => slr.map { studentLoanRepayment =>
          (getStudentLoanRepaymentsMessage(studentLoanRepayment.planType), studentLoanRepayment.amount, false)
        }
        case _ => Seq.empty
      }
    } else {
      Seq.empty
    }
  }

  private def getStudentLoanRepaymentsMessage(planType: PlanType): String = {
    planType match {
      case PlanType.One => "studentLoanRepayments01"
      case PlanType.Two => "studentLoanRepayments02"
      case PlanType.Three => "postgraduateLoanRepayments"
      case PlanType.Four => "studentLoanRepayments04"
      case PlanType.Five => "studentLoanRepayments05"
    }
  }

  def class4NationalInsuranceContributionsRowData: Seq[(BigDecimal, BigDecimal, BigDecimal)] = {
    if (sa302Data.isDefined) {
      val maybeNic4Bands = for {
        sa302Data <- sa302Data
        nics <- sa302Data.nics
        class4Nics <- nics.class4Nics
        nic4Bands = class4Nics.nic4Bands
      } yield nic4Bands

      maybeNic4Bands.map(_.filter(_.amount > 0)) match {
        case Some(slr) => slr.map { nic4BandsRow =>
          (nic4BandsRow.income, nic4BandsRow.rate, nic4BandsRow.amount)
        }
        case _ => Seq.empty
      }
    } else {
      Seq.empty
    }
  }

  def residentialPropertyBasicRateRowData: Seq[(BigDecimal, BigDecimal, BigDecimal, Boolean)] = {
    val cgtTaxBands = for {
      sa302Data <- sa302Data
      rp <- sa302Data.residentialProperty
      tb <- rp.cgtTaxBands
    } yield tb.filter(_.name == "lowerRate")

    getCgtTaxBands(cgtTaxBands)
  }

  def residentialPropertyRowData: Seq[(BigDecimal, BigDecimal, BigDecimal, Boolean)] = {
    val cgtTaxBands = for {
      sa302Data <- sa302Data
      rp <- sa302Data.residentialProperty
      tb <- rp.cgtTaxBands
    } yield tb.filter(_.name == "higherRate")

    getCgtTaxBands(cgtTaxBands)
  }

  def otherGainsRowData: Seq[(BigDecimal, BigDecimal, BigDecimal, Boolean)] = {
    val cgtTaxBands = for {
      sa302Data <- sa302Data
      og <- sa302Data.otherGains
      ctb <- og.cgtTaxBands
    } yield ctb.filter(_.name == "higherRate")

    getCgtTaxBands(cgtTaxBands)
  }

  private def getCgtTaxBands(maybeTaxBands: Option[Seq[CgtTaxBands]]) = {
    maybeTaxBands match {
      case Some(tb) => tb.map { tbr =>
        (tbr.income, tbr.rate, tbr.taxAmount, false)
      }
      case _ => Seq.empty
    }
  }

  def otherGainsBasicRateRowData: Seq[(BigDecimal, BigDecimal, BigDecimal, Boolean)] = {
    val cgtTaxBands = for {
      sa302Data <- sa302Data
      og <- sa302Data.otherGains
      ctb <- og.cgtTaxBands
    } yield ctb.filter(_.name == "lowerRate")

    getCgtTaxBands(cgtTaxBands)
  }

  def capitalGainsTaxRowData: Seq[(String, BigDecimal, Boolean)] = {
    def amountRow(
                   messageKey: String,
                   amountOpt: Option[BigDecimal],
                   bold: Boolean = false
                 ): Option[(String, BigDecimal, Boolean)] =
      amountOpt.filter(_ > 0).map { total =>
        (messageKey, total, bold)
      }

    if (sa302Data.isDefined) {
      Seq(
        amountRow("capitalGainsTax", sa302Data.flatMap(_.capitalGainsTax), bold = true),
        amountRow("capitalGainsTaxAdjustment", sa302Data.flatMap(_.capitalGainsTaxAdjustment)),
        amountRow("capitalGainsTaxDue", sa302Data.flatMap(_.capitalGainsTaxDue), bold = true),
        amountRow("foreignTaxCreditReliefOnCapitalGains", sa302Data.flatMap(_.foreignTaxCreditReliefOnCapitalGains)),
        amountRow("capitalGainsTaxLiability", sa302Data.flatMap(_.capitalGainsTaxLiability), bold = true),
        amountRow("taxOnCapitalGainsAlreadyPaid", sa302Data.flatMap(_.taxOnCapitalGainsAlreadyPaid)),
        amountRow("totalCapitalGainsTaxDue", sa302Data.flatMap(_.totalCapitalGainsTaxDue), bold = true),
        amountRow("capitalGainsTaxOverpaid", sa302Data.flatMap(_.capitalGainsTaxOverpaid), bold = true)
      ).flatten
    } else {
      Seq.empty
    }
  }

  def capitalGainsTaxPart2RowData: Seq[(String, BigDecimal, Boolean)] = {
    def amountRow(
                   messageKey: String,
                   amountOpt: Option[BigDecimal],
                   bold: Boolean = false
                 ): Option[(String, BigDecimal, Boolean)] =
      amountOpt.filter(_ > 0).map { total =>
        (messageKey, total, bold)
      }

    if (sa302Data.isDefined) {
      Seq(
        amountRow("incomeTaxAndNics2AndCgtDue", sa302Data.flatMap(_.incomeTaxAndNics2AndCgtDue), bold = true),
        amountRow("incomeTaxAndNics4AndCgtDue", sa302Data.flatMap(_.incomeTaxAndNics4AndCgtDue), bold = true),
        amountRow("incomeTaxAndNics2AndNics4AndCgtDue", sa302Data.flatMap(_.incomeTaxAndNics2AndNics4AndCgtDue), bold = true),
        amountRow("incomeTaxAndCgtDue", sa302Data.flatMap(_.incomeTaxAndCgtDue), bold = true),
        //     TODO  check why the taxAlreadyRefundedInTheYear does not exist on the current API version
        amountRow("taxAlreadyRefundedInTheYear", Some(BigDecimal(999.90))),
        amountRow("taxOverpaid", sa302Data.flatMap(_.incomeTaxOverPaid), bold = true),
        amountRow("totalTaxAndNationalInsuranceContributionsDue", sa302Data.flatMap(_.totalTaxAndNationalInsuranceContributionsDue), bold = true),
        amountRow("totalTaxDue", sa302Data.flatMap(_.totalTaxDue), bold = true),
      ).flatten
    } else {
      Seq.empty
    }
  }

  def taxDeductedRowData: Seq[(String, BigDecimal, Boolean)] = {
    def amountRow(
                   messageKey: String,
                   amountOpt: Option[BigDecimal],
                   bold: Boolean = false
                 ): Option[(String, BigDecimal, Boolean)] =
      amountOpt.filter(_ > 0).map { total =>
        (messageKey, total, bold)
      }

    if (sa302Data.isDefined) {
      Seq(
        amountRow("taxDeductedFromAllEmploymentsAndUkPensionsAndStateBenefits", sa302Data.flatMap(_.taxDeductedFromAllEmploymentsAndUkPensionsAndStateBenefits)),
        amountRow("saUnderpaymentsCodedOut", sa302Data.flatMap(_.saUnderpaymentsCodedOut)),
        amountRow("balanceOfPayeTax", sa302Data.flatMap(_.balanceOfPayeTax)),
        amountRow("stateBenefits", sa302Data.flatMap(_.stateBenefits)),
        amountRow("cisAndTradingIncome", sa302Data.flatMap(_.cisAndTradingIncome)),
        amountRow("partnerships", sa302Data.flatMap(_.partnerships)),
        amountRow("ukLandAndProperty", sa302Data.flatMap(_.ukLandAndProperty)),
        amountRow("specialWithholdingTaxOrUkTaxPaid", sa302Data.flatMap(_.specialWithholdingTaxOrUkTaxPaid)),
        amountRow("interestReceivedFromUkBanksAndBuildingSocieties", sa302Data.flatMap(_.interestReceivedFromUkBanksAndBuildingSocieties)),
        amountRow("voidISAs", sa302Data.flatMap(_.voidISAs)),
        //        TODO the taxPaidOther filed is missing in the current API version
        amountRow("taxPaidOther", Some(BigDecimal(999.90)))
      ).flatten
    } else {
      Seq.empty
    }
  }

  def taxDeductedPart2RowData: Seq[(String, BigDecimal, Boolean)] = {
    def amountRow(
                   messageKey: String,
                   amountOpt: Option[BigDecimal],
                   bold: Boolean = false
                 ): Option[(String, BigDecimal, Boolean)] =
      amountOpt.filter(_ > 0).map { total =>
        (messageKey, total, bold)
      }

    if (sa302Data.isDefined) {
      Seq(
        amountRow("IncomeTaxOverPaid", sa302Data.flatMap(_.incomeTaxOverPaid), bold = true),
        amountRow("incomeTaxAndClass2NicsDue", sa302Data.flatMap(_.incomeTaxAndClass2NicsDue), bold = true),
        amountRow("incomeTaxAndClass4NicsDue", sa302Data.flatMap(_.incomeTaxAndClass4NicsDue), bold = true),
        amountRow("incomeTaxAndClass2NicsAndClass4NicsDue", sa302Data.flatMap(_.incomeTaxAndClass2NicsAndClass4NicsDue), bold = true),
        amountRow("totalIncomeTaxDue", sa302Data.flatMap(_.totalIncomeTaxDue), bold = true),
      ).flatten
    } else {
      Seq.empty
    }
  }

  def maybeHowWeHaveWorkedOutYourIncomeTaxMessageKey: Option[String] = {
    val maybeMessageId = for {
      m <- messages
      inf <- m.info
    } yield inf.filter(m => m.id == "C22201" || m.id == "C22208" || m.id == "C22209").map(_.id)

    maybeMessageId.flatMap(_.headOption)
  }
}