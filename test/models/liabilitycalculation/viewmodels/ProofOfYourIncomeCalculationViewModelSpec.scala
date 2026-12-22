/*
 * Copyright 2023 HM Revenue & Customs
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

import models.helpers.LiabilityCalculationDataHelper
import models.liabilitycalculation.*
import org.scalatest.OptionValues
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.matchers.should.Matchers
import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec
import testConstants.TaxLiabilitySummaryDataSA302TestConstants.{c22208Message, c22209Message, c22210Message, successTaxLiabilitySummaryDataSA302ModelFull}
import uk.gov.hmrc.auth.core.retrieve.Name

import scala.language.implicitConversions

class ProofOfYourIncomeCalculationViewModelSpec extends AnyWordSpec with Matchers with OptionValues with ScalaFutures with LiabilityCalculationDataHelper {

  val proofOfYourIncomeCalculationViewModelFull = ProofOfYourIncomeCalculationViewModel(
    calculationType = Some("DF"),
    name = Some(Name(Some("John"), Some("Doe"))),
    startYear = "2025",
    endYear = "2026",
    sa302Data = successTaxLiabilitySummaryDataSA302ModelFull.data,
    messages = successTaxLiabilitySummaryDataSA302ModelFull.messages,
    utr = Some("utr-123")
  )

  given CanEqual[ProofOfYourIncomeCalculationViewModel, ProofOfYourIncomeCalculationViewModel] = CanEqual.derived

  "ProofOfYourIncomeCalculationViewModel model" when {
    "isCalculationConfirmed" should {
      "return true for the CalculationType 'DF'" in {
        proofOfYourIncomeCalculationViewModelFull.isCalculationConfirmed shouldBe true
      }

      "return true for the CalculationType 'CA'" in {
        proofOfYourIncomeCalculationViewModelFull.copy(calculationType = Some("CA")).isCalculationConfirmed shouldBe true
      }

      "return false for the CalculationType 'IF'" in {
        proofOfYourIncomeCalculationViewModelFull.copy(calculationType = Some("IF")).isCalculationConfirmed shouldBe false
      }
    }

    "payPensionsAndProfitRowData" should {
      "return correct list of correct data when payPensionsProfit is present" in {
        val expectedData = List(
          ("starterRate", 4500, 0, 0.0, false),
          ("basicRate", 37500, 20, 7500.0, false),
          ("higherRate", 65000, 40, 12000.0, false),
          ("additionalRate", 133000, 45, 32000.0, false)
        )

        proofOfYourIncomeCalculationViewModelFull.payPensionsAndProfitRowData shouldBe expectedData
      }

      "return None when payPensionsProfit is missing" in {
        proofOfYourIncomeCalculationViewModelFull.copy(sa302Data = None).payPensionsAndProfitRowData shouldBe List.empty
      }
    }

    "savingsAndGainsRowData" should {
      "return correct list of correct data when savingsAndGains is present" in {
        val expectedData = List(
          ("startingRate", 4500, 0, 0.0, false),
          ("basicRate", 14300, 20, 350.0, false)
        )

        proofOfYourIncomeCalculationViewModelFull.savingsAndGainsRowData shouldBe expectedData
      }

      "return None when savingsAndGains is missing" in {
        proofOfYourIncomeCalculationViewModelFull.copy(sa302Data = None).savingsAndGainsRowData shouldBe List.empty
      }
    }

    "dividendsFromCompaniesRowData" should {
      "return correct list of correct data when dividends is present" in {
        val expectedData = List(
          ("basicRate", 18000, 10.75, 200.5, false),
          ("higherRate", 63000, 33.75, 4500.0, false),
          ("additionalRate", 153000, 39.35, 12200.2, false)
        )

        proofOfYourIncomeCalculationViewModelFull.dividendsFromCompaniesRowData shouldBe expectedData
      }

      "return None when dividends is missing" in {
        proofOfYourIncomeCalculationViewModelFull.copy(sa302Data = None).dividendsFromCompaniesRowData shouldBe List.empty
      }
    }

    "redundancyAndLumpSumsAndCompensationRowData" should {
      "return correct list of correct data when redundancyAndLumpSumsAndCompensation is present" in {
        val expectedData = List(
          ("basicRate", 32510, 20, 6100.0, false),
          ("higherRate", 72000, 40, 20000.0, false),
          ("additionalRate", 145000, 45, 41000.0, false)
        )

        proofOfYourIncomeCalculationViewModelFull.redundancyAndLumpSumsAndCompensationRowData shouldBe expectedData
      }

      "return None when redundancyAndLumpSumsAndCompensation is missing" in {
        proofOfYourIncomeCalculationViewModelFull.copy(sa302Data = None).redundancyAndLumpSumsAndCompensationRowData shouldBe List.empty
      }
    }

    "gainsOnLifePoliciesRowData" should {
      "return correct list of correct data when gainsOnLifePolicies is present" in {
        val expectedData = List(
          ("basicRate", 2000, 20, 400.0, false),
          ("higherRate", 8000, 40, 3600.0, false),
          ("additionalRate", 10000, 45, 4500.0, false)
        )

        proofOfYourIncomeCalculationViewModelFull.gainsOnLifePoliciesRowData shouldBe expectedData
      }

      "return None when gainsOnLifePolicies is missing" in {
        proofOfYourIncomeCalculationViewModelFull.copy(sa302Data = None).gainsOnLifePoliciesRowData shouldBe List.empty
      }
    }

    "maybeHowWeHaveWorkedOutYourIncomeTaxMessageKey" should {
      "return the 'C22201' message key if present" in {
        proofOfYourIncomeCalculationViewModelFull.maybeHowWeHaveWorkedOutYourIncomeTaxMessageKey shouldBe Some("C22201")
      }

      "return the 'C22208' message key if present" in {
        proofOfYourIncomeCalculationViewModelFull.copy(messages = Some(c22208Message)).maybeHowWeHaveWorkedOutYourIncomeTaxMessageKey shouldBe Some("C22208")
      }

      "return the 'C22209' message key if present" in {
        proofOfYourIncomeCalculationViewModelFull.copy(messages = Some(c22209Message)).maybeHowWeHaveWorkedOutYourIncomeTaxMessageKey shouldBe Some("C22209")
      }

      "return None when 'C22201' or C22208' or 'C22209' are missing" in {
        proofOfYourIncomeCalculationViewModelFull.copy(messages = Some(c22210Message)).maybeHowWeHaveWorkedOutYourIncomeTaxMessageKey shouldBe None
      }

      "return None when messages object is missing" in {
        proofOfYourIncomeCalculationViewModelFull.copy(messages = None).maybeHowWeHaveWorkedOutYourIncomeTaxMessageKey shouldBe None
      }
    }
  }
}