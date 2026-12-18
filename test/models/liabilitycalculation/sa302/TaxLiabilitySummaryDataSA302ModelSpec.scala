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

import enums.{CalculationReasonType, PlanType, TaxRegimeType}
import enums.CalculationType.INTENT_TO_FINALISE
import play.api.libs.json.*
import testUtils.UnitSpec

class TaxLiabilitySummaryDataSA302ModelSpec extends UnitSpec {

  private val sampleReason: CalculationReasonType = CalculationReasonType.values.head
  private val sampleRegime: TaxRegimeType = TaxRegimeType.values.head
  private val samplePlanType: PlanType = PlanType.values.head

  private val sampleMetadata: Metadata = Metadata(
    calculationId = "calc-123",
    taxYear = 2025,
    calculationReason = sampleReason,
    calculationTimestamp = "2025-04-06T12:00:00Z",
    calculationType = INTENT_TO_FINALISE,
    taxRegime = sampleRegime,
    uniqueTaxpayerReference = "1234567890"
  )

  private val sampleTaxBand: TaxBands = TaxBands(
    name = "BRT",
    rate = BigDecimal("20.0"),
    income = 10000,
    taxAmount = BigDecimal("2000.0")
  )

  private val sampleCgtBand: CgtTaxBands = CgtTaxBands(
    name = "Basic",
    rate = BigDecimal("18.0"),
    income = BigDecimal("5000.0"),
    taxAmount = BigDecimal("900.0")
  )

  private val sampleData: Data = Data(
    payFromAllEmployments = Some(BigDecimal("30000.0")),
    totalIncomeReceived = 30000,
    totalAllowancesAndDeductions = 12570,
    totalTaxableIncomeDue = 17430,
    totalChargedTaxableIncome = 17430,
    basicRateLimitExtension = Some(
      BasicRateLimitExtension(
        extendedBasicRateBand = Some(BigDecimal("37700")),
        pensionContributions = Some(BigDecimal("1000")),
        giftAidPayments = Some(500)
      )
    ),
    payPensionsProfit = Some(PayPensionsProfit(Some(Seq(sampleTaxBand)))),
    property = Some(Property(Seq(sampleTaxBand))),
    savingsAndGains = Some(SavingsAndGains(Some(Seq(sampleTaxBand)))),
    dividends = Some(Dividends(Some(Seq(sampleTaxBand)))),
    redundancyAndLumpSumsAndCompensation = Some(RedundancyAndLumpSumsAndCompensation(Some(Seq(sampleTaxBand)))),
    gainsOnLifePolicies = Some(GainsOnLifePolicies(Some(Seq(sampleTaxBand)))),
    marriageAllowanceTransferDetails = Some(
      MarriageAllowanceTransferDetails(BigDecimal("1260"), BigDecimal("20"), BigDecimal("252"))
    ),
    reliefForFinanceCosts = Some(
      ReliefForFinanceCosts(BigDecimal("1000"), BigDecimal("20"), BigDecimal("200"))
    ),
    reliefForLoanInterestFromInvestments = Some(
      ReliefForLoanInterestFromInvestments(BigDecimal("500"), 20.0f, BigDecimal("100"))
    ),
    giftAid = Some(GiftAid(BigDecimal("100"), BigDecimal("20"), 500)),
    pensionSavingsTaxCharges = Some(
      PensionSavingsTaxCharges(Some(BigDecimal("100")), Some(BigDecimal("20")), Some(BigDecimal("500")))
    ),
    statePensionLumpSum = Some(StatePensionLumpSum(BigDecimal("1000"), BigDecimal("20"), BigDecimal("200"))),
    nics = Some(
      Nics(
        totalClass2AndClass4NicsDue = BigDecimal("1200"),
        class4Nics = Some(Class4Nics(BigDecimal("1000"), Seq(Nic4Bands(BigDecimal("6"), 10000, BigDecimal("600"))))),
        class2Nics = Some(Class2Nics(BigDecimal("200")))
      )
    ),
    studentLoanRepayments = Some(Seq(StudentLoanRepayments(samplePlanType, BigDecimal("500")))),
    annuityAndRoyaltyPayments = Some(AnnuityAndRoyaltyPayments(BigDecimal("1000"), 20.0f, BigDecimal("200"))),
    businessAssetsDisposalAndInvestorsRelief = Some(
      BusinessAssetsDisposalAndInvestorsRelief(BigDecimal("10000"), BigDecimal("10"), BigDecimal("1000"))
    ),
    residentialProperty = Some(ResidentialProperty(Some(Seq(sampleCgtBand)))),
    otherGains = Some(OtherGains(Some(Seq(sampleCgtBand)))),
    totalTaxDue = Some(BigDecimal("3486.0"))
  )

  private val sampleMessages: Messages = Messages(
    info = Some(Seq(Message(id = "msg-1", text = "Info message")))
  )

  private val fullModel: TaxLiabilitySummaryDataSA302Model =
    TaxLiabilitySummaryDataSA302Model(
      metadata = sampleMetadata,
      data = Some(sampleData),
      messages = Some(sampleMessages)
    )

  "TaxLiabilitySummaryDataSA302Model" should {

    "round-trip a fully populated model to and from JSON" in {
      val json = Json.toJson(fullModel)
      json.validate[TaxLiabilitySummaryDataSA302Model] shouldBe JsSuccess(fullModel)
    }

    "round-trip a minimal model with None for optional top-level fields" in {
      val minimal = TaxLiabilitySummaryDataSA302Model(
        metadata = sampleMetadata,
        data = None,
        messages = None
      )
      val json = Json.toJson(minimal)
      json.validate[TaxLiabilitySummaryDataSA302Model] shouldBe JsSuccess(minimal)
    }

    "deserialize Data with only required non-Option fields" in {
      val json = Json.obj(
        "totalIncomeReceived" -> 0,
        "totalAllowancesAndDeductions" -> 0,
        "totalTaxableIncomeDue" -> 0,
        "totalChargedTaxableIncome" -> 0
      )
      json.validate[Data] shouldBe JsSuccess(Data())
    }

    "fail to deserialize when metadata is missing" in {
      val json = Json.obj("data" -> JsNull, "messages" -> JsNull)
      json.validate[TaxLiabilitySummaryDataSA302Model] shouldBe a[JsError]
    }
  }

  "Metadata" should {

    "round-trip to and from JSON" in {
      val json = Json.toJson(sampleMetadata)
      json.validate[Metadata] shouldBe JsSuccess(sampleMetadata)
    }

    "fail to deserialize when a required field is missing" in {
      val json = Json.toJson(sampleMetadata).as[JsObject] - "calculationId"
      json.validate[Metadata] shouldBe a[JsError]
    }
  }

  "Nested models" should {

    "round-trip Messages" in {
      Json.toJson(sampleMessages).validate[Messages] shouldBe JsSuccess(sampleMessages)
      Json.toJson(Messages(None)).validate[Messages] shouldBe JsSuccess(Messages(None))
    }

    "round-trip Property with empty taxBands" in {
      val property = Property(Seq.empty)
      Json.toJson(property).validate[Property] shouldBe JsSuccess(property)
    }

    "round-trip ReliefForLoanInterestFromInvestments (Float field)" in {
      val model = ReliefForLoanInterestFromInvestments(BigDecimal("100.50"), 20.0f, BigDecimal("20.10"))
      Json.toJson(model).validate[ReliefForLoanInterestFromInvestments] shouldBe JsSuccess(model)
    }

    "round-trip AnnuityAndRoyaltyPayments (Float field)" in {
      val model = AnnuityAndRoyaltyPayments(BigDecimal("1000.00"), 20.0f, BigDecimal("200.00"))
      Json.toJson(model).validate[AnnuityAndRoyaltyPayments] shouldBe JsSuccess(model)
    }
  }
}