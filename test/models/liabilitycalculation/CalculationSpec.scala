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

package models.liabilitycalculation

import exceptions.MissingFieldException
import testUtils.TestSupport
import org.scalatest.matchers.should.Matchers
import play.api.libs.json.*

class CalculationSpec extends TestSupport with Matchers{

  private val sampleStudentLoan: StudentLoan = StudentLoan(
    planType = Some("01"),
    studentLoanTotalIncomeAmount = Some(BigDecimal("35000.00")),
    studentLoanChargeableIncomeAmount = Some(BigDecimal("10000.00")),
    studentLoanRepaymentAmount = Some(BigDecimal("900.00")),
    studentLoanRepaymentAmountNetOfDeductions = Some(BigDecimal("450.00")),
    studentLoanApportionedIncomeThreshold = Some(BigDecimal("25000.00")),
    studentLoanRate = Some(BigDecimal("9.0"))
  )

  private val sampleCalculation: Calculation = Calculation(
    partnerIncome = Some(PartnerIncome(BigDecimal("15000.50"))),
    giftAid = Some(GiftAid(grossGiftAidPayments = 500, giftAidTax = BigDecimal("125.00"))),
    marriageAllowanceTransferredIn = Some(MarriageAllowanceTransferredIn(Some(BigDecimal("1260.00")))),
    studentLoans = Some(Seq(sampleStudentLoan)),
    employmentAndPensionsIncome = Some(
      EmploymentAndPensionsIncome(
        totalPayeEmploymentAndLumpSumIncome = Some(BigDecimal("40000.00")),
        totalOccupationalPensionIncome = Some(BigDecimal("5000.00")),
        totalBenefitsInKind = Some(BigDecimal("1200.00"))
      )
    ),
    employmentExpenses = Some(EmploymentExpenses(Some(BigDecimal("312.00")))),
    stateBenefitsIncome = Some(
      StateBenefitsIncome(
        totalStateBenefitsIncome = Some(BigDecimal("10000.00")),
        totalStateBenefitsIncomeExcStatePensionLumpSum = Some(BigDecimal("9500.00"))
      )
    ),
    shareSchemesIncome = Some(ShareSchemesIncome(BigDecimal("2500.00"))),
    foreignIncome = Some(
      ForeignIncome(
        chargeableOverseasPensionsStateBenefitsRoyalties = Some(BigDecimal("1000.00")),
        chargeableAllOtherIncomeReceivedWhilstAbroad = Some(BigDecimal("2000.00")),
        overseasIncomeAndGains = Some(OverseasIncomeAndGains(BigDecimal("3000.00"))),
        totalForeignBenefitsAndGifts = Some(BigDecimal("400.00"))
      )
    ),
    chargeableEventGainsIncome = Some(ChargeableEventGainsIncome(totalOfAllGains = 1500)),
    savingsAndGainsIncome = Some(
      SavingsAndGainsIncome(
        chargeableForeignSavingsAndGains = Some(200),
        totalUkSavingsAndGains = Some(800)
      )
    ),
    dividendsIncome = Some(
      DividendsIncome(
        totalUkDividends = Some(1000),
        chargeableForeignDividends = Some(300)
      )
    ),
    otherIncome = Some(OtherIncome(BigDecimal("750.00"))),
    incomeSummaryTotals = Some(
      IncomeSummaryTotals(
        totalSelfEmploymentProfit = Some(20000),
        totalPropertyProfit = Some(10000),
        totalUKOtherPropertyProfit = Some(6000),
        totalForeignPropertyProfit = Some(4000)
      )
    ),
    pensionSavingsTaxCharges = Some(
      PensionSavingsTaxCharges(
        totalPensionCharges = Some(BigDecimal("1000.00")),
        totalTaxPaid = Some(BigDecimal("200.00")),
        totalPensionChargesDue = Some(BigDecimal("800.00"))
      )
    ),
    transitionProfit = Some(TransitionProfit(Some(BigDecimal("1200.00")))),
    highIncomeChildBenefitCharge = Some(
      HighIncomeChildBenefitCharge(
        adjustedNetIncome = BigDecimal("65000.00"),
        amountOfChildBenefitReceived = BigDecimal("2000.00"),
        incomeThreshold = BigDecimal("60000.00"),
        childBenefitChargeTaper = BigDecimal("200.00"),
        rate = 25,
        highIncomeChildBenefitCharge = BigDecimal("500.00")
      )
    ),
    pensionContributionReliefs = Some(
      PensionContributionReliefs(
        totalPensionContributionReliefs = BigDecimal("5000.00"),
        pensionContributionDetail = PensionContributionDetail(
          regularPensionContributions = Some(BigDecimal("4000.00")),
          oneOffPensionContributionsPaid = Some(BigDecimal("1000.00"))
        )
      )
    ),
    codedOutUnderpayments = Some(
      CodedOutUnderpayments(
        totalPayeUnderpayments = Some(BigDecimal("300.00")),
        payeUnderpaymentsDetail = Some(Seq(CodedOutUnderpaymentsDetail(BigDecimal("300.00"), "2023-24", Some("PAYE")))),
        totalSelfAssessmentUnderpayments = Some(BigDecimal("500.00")),
        totalCollectedSelfAssessmentUnderpayments = Some(BigDecimal("200.00")),
        totalUncollectedSelfAssessmentUnderpayments = Some(BigDecimal("300.00")),
        selfAssessmentUnderpaymentsDetail = Some(
          Seq(
            SelfAssessmentUnderpaymentsDetail(
              amount = BigDecimal("500.00"),
              relatedTaxYear = "2023-24",
              saAccountingSystem = Some("CESA"),
              source = Some("SA"),
              codingReference = Some("REF123"),
              collectedAmount = Some(BigDecimal("200.00")),
              uncollectedAmount = Some(BigDecimal("300.00"))
            )
          )
        ),
        debt = Some(
          Seq(
            DebtDetail(
              amount = BigDecimal("100.00"),
              source = Some("SA"),
              collectedAmount = BigDecimal("40.00"),
              uncollectedAmount = BigDecimal("60.00")
            )
          )
        )
      )
    )
  )

  "Calculation" should {

    "round-trip a populated Calculation model to and from JSON" in {
      val json = Json.toJson(sampleCalculation)
      json.validate[Calculation] shouldBe JsSuccess(sampleCalculation)
    }

    "round-trip an empty Calculation from an empty JSON object" in {
      Json.obj().validate[Calculation] shouldBe JsSuccess(Calculation())
      Json.toJson(Calculation()).validate[Calculation] shouldBe JsSuccess(Calculation())
    }
  }

  "StudentLoan" should {

    "return planType without the leading character from planTypeActual" in {
      sampleStudentLoan.planTypeActual shouldBe "1"
    }

    "throw MissingFieldException when planType is None" in {
      val ex = intercept[MissingFieldException] {
        StudentLoan(planType = None).planTypeActual
      }
      ex.getMessage should include("Plan type")
    }

    "return studentLoanRepaymentAmount from studentLoanRepaymentAmountActual" in {
      sampleStudentLoan.studentLoanRepaymentAmountActual shouldBe BigDecimal("900.00")
    }

    "throw MissingFieldException when studentLoanRepaymentAmount is None" in {
      val ex = intercept[MissingFieldException] {
        StudentLoan(studentLoanRepaymentAmount = None).studentLoanRepaymentAmountActual
      }
      ex.getMessage should include("Student Loan Repayment Amount")
    }

    "round-trip to and from JSON" in {
      Json.toJson(sampleStudentLoan).validate[StudentLoan] shouldBe JsSuccess(sampleStudentLoan)
    }
  }

  "Nested models error handling" should {

    "fail to deserialize HighIncomeChildBenefitCharge when a required field is missing" in {
      val json = Json.obj("adjustedNetIncome" -> 65000)
      json.validate[HighIncomeChildBenefitCharge] shouldBe a[JsError]
    }

    "fail to deserialize GiftAid when grossGiftAidPayments is not an Int" in {
      val json = Json.obj("grossGiftAidPayments" -> "invalid", "giftAidTax" -> 125.00)
      json.validate[GiftAid] shouldBe a[JsError]
    }

    "round-trip CodedOutUnderpayments with all optional fields as None" in {
      val empty = CodedOutUnderpayments(None, None, None, None, None, None, None)
      Json.toJson(empty).validate[CodedOutUnderpayments] shouldBe JsSuccess(empty)
    }
  }
}
