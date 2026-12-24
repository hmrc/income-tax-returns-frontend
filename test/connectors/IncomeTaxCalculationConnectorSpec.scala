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

package connectors

import enums.TaxYearSummary.CalculationRecord
import mocks.MockHttpV2
import CalculationRecord.PREVIOUS
import enums.TaxRegimeType
import enums.CalculationReasonType.*
import enums.CalculationType.DECLARE_FINALISATION
import enums.TaxRegimeType.UK
import models.liabilitycalculation.*
import models.liabilitycalculation.sa302.{Data, TaxLiabilitySummaryDataSA302Error, TaxLiabilitySummaryDataSA302Model, TaxLiabilitySummaryDataSA302ResponseModel, Metadata as sa302Metadata}
import testUtils.TestSupport
import play.api.http.Status.*
import play.api.libs.json.{JsObject, Json}
import uk.gov.hmrc.http.{HttpResponse, UpstreamErrorResponse}

import scala.concurrent.Future

class IncomeTaxCalculationConnectorSpec extends TestSupport with MockHttpV2 {

  class GetCalculationResponseTest(nino: String, taxYear: String, response: HttpResponse, calculationRecord: Option[CalculationRecord]) {

    val connector = new IncomeTaxCalculationConnector(mockHttpClientV2, appConfig)

    if (calculationRecord.isDefined)
      setupMockHttpV2Get(s"${connector.getCalculationResponseUrl(nino)}?taxYear=$taxYear&calculationRecord=${calculationRecord.get}")(response)
    else
      setupMockHttpV2Get(s"${connector.getCalculationResponseUrl(nino)}?taxYear=$taxYear")(response)
  }

  class GetCalculationResponseByCalcIdTest(nino: String, calcId: String, response: HttpResponse, taxYear: Int) {

    val connector = new IncomeTaxCalculationConnector(mockHttpClientV2, appConfig)

    setupMockHttpV2Get(s"${connector.getCalculationResponseByCalcIdUrl(nino, calcId)}?taxYear=${taxYear.toString}")(response)
  }

  class GetCalculationsFinalisationSummaryResponseTest(taxYear: String, taxableEntityId: String, response: HttpResponse) {

    val connector = new IncomeTaxCalculationConnector(mockHttpClientV2, appConfig)

    setupMockHttpV2Get(s"${connector.getCalculationsFinalisationSummaryUrl(taxYear, taxableEntityId)}")(response)
  }

  val mtditid = "XAIT0000123456"
  val nino: String = "AA123456A"
  val taxYear: String = "2019"
  val taxYearAsInt: Int = taxYear.toInt
  val calculationId = "041f7e4d-87b9-4d4a-a296-3cfbdf92f7e2"

  val calculation: LiabilityCalculationResponse =
    LiabilityCalculationResponse(
      inputs = Inputs(PersonalInformation(taxRegime = "UK", class2VoluntaryContributions = None)),
      messages = None,
      metadata = Metadata(Some("2019-02-15T09:35:15.094Z"), "inYear", Some("customerRequest")),
      calculation = None,
      submissionChannel = None
    )
  val calculationJson: JsObject =
    Json.obj(
      "inputs" -> Json.obj("personalInformation" -> Json.obj("taxRegime" -> "UK")),
      "metadata" -> Json.obj(
        "calculationTimestamp" -> "2019-02-15T09:35:15.094Z",
        "calculationType" -> "inYear",
        "calculationReason" -> "customerRequest",
        "calculationTrigger" -> "CesaSAReturn"
      )
    )

  val taxLiabilitySummaryDataSA302Model: TaxLiabilitySummaryDataSA302Model =
    TaxLiabilitySummaryDataSA302Model(metadata = sa302Metadata(calculationId = calculationId,
      taxYear = taxYearAsInt,
      calculationReason = CustomerRequest,
      calculationTimestamp = "2026-12-01 13:55:23",
      calculationType = DECLARE_FINALISATION,
      taxRegime = UK,
      uniqueTaxpayerReference = "utr-123"),
      data = Some(Data(
        payFromAllEmployments = Some(BigDecimal(15_000)),
        totalIncomeReceived = 15_000,
        totalAllowancesAndDeductions = 0,
        totalTaxableIncomeDue = 0,
        totalChargedTaxableIncome = 0,
      )),
      messages = None)
  val taxLiabilitySummaryDataSA302ModelJson: JsObject =
    Json.obj(
      "metadata" -> Json.obj(
        "calculationId" -> calculationId,
        "taxYear" -> taxYearAsInt,
        "calculationReason" -> "customerRequest",
        "calculationTimestamp" -> "2026-12-01 13:55:23",
        "calculationType" -> "DF",
        "taxRegime" -> "UK",
        "uniqueTaxpayerReference" -> "utr-123"
      ),
      "data" -> Json.obj(
        "payFromAllEmployments" -> BigDecimal(15_000),
        "totalIncomeReceived" -> 15_000,
        "totalAllowancesAndDeductions" -> 0,
        "totalTaxableIncomeDue" -> 0,
        "totalChargedTaxableIncome" -> 0,
      )
    )

  val taxYearOverviewJson: JsObject =
    Json.obj(
      "taxpayerDetails" -> Json.obj(
        "nino" -> nino,
        "taxYear" -> taxYear,
        "incomeTaxRegion" -> "UK",
        "utr" -> "1234567890"
      ),
      "taxbalanceDetails" -> Json.obj(
        "totalTaxAmount" -> BigDecimal("100.25"),
        "interest" -> BigDecimal("1.25"),
        "penalties" -> BigDecimal("2.50"),
        "subTotal" -> BigDecimal("104.00"),
        "totalPayments" -> BigDecimal("50.00"),
        "totalOtherAdjustments" -> BigDecimal("1.00"),
        "total" -> BigDecimal("53.00"),
        "taxOverpaidfromReturnfiled" -> BigDecimal("3.00"),
        "taxRepaid" -> BigDecimal("2.00")
      )
    )

  val taxYearOverview: TaxYearOverview =
    TaxYearOverview(
      TaxpayerDetails(nino, taxYear, TaxRegimeType.UK, Some("1234567890")),
      TaxBalanceDetails(
        BigDecimal("100.25"),
        BigDecimal("1.25"),
        BigDecimal("2.50"),
        BigDecimal("104.00"),
        BigDecimal("50.00"),
        BigDecimal("1.00"),
        BigDecimal("53.00"),
        Some(BigDecimal("3.00")),
        Some(BigDecimal("2.00"))
      )
    )

  "IncomeTaxCalculationConnector.getTaxYearOverview" should {
    val url = s"${appConfig.incomeTaxCalculationService}/income-tax-calculation/tax-year-overviews/$nino/$taxYear"

    "return a tax year overview when receiving a valid response" in {
      setupMockHttpV2Get(url)(HttpResponse(status = OK, json = taxYearOverviewJson, headers = Map.empty))

      val result = new IncomeTaxCalculationConnector(mockHttpClientV2, appConfig)
        .getTaxYearOverview(mtditid, nino, taxYear)

      result.futureValue shouldBe taxYearOverview
    }

    "fail with an upstream error when receiving a non-OK response" in {
      setupMockHttpV2Get(url)(HttpResponse(
        status = INTERNAL_SERVER_ERROR,
        json = Json.toJson("Error message"),
        headers = Map.empty
      ))

      val result = new IncomeTaxCalculationConnector(mockHttpClientV2, appConfig)
        .getTaxYearOverview(mtditid, nino, taxYear)

      result.failed.futureValue shouldBe a[UpstreamErrorResponse]
    }
  }

  "IncomeTaxCalculationConnector.getCalculationResponse" should {

    "return a calculation" when {

      "receiving an OK with valid Calculation json" in new GetCalculationResponseTest(nino, taxYear, HttpResponse(status = OK,
        json = calculationJson, headers = Map.empty), None) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponse(mtditid, nino, taxYear, None)

        result.futureValue shouldBe calculation
      }

      "receiving an OK with valid Calculation json - with calc type" in new GetCalculationResponseTest(nino, taxYear, HttpResponse(status = OK,
        json = calculationJson, headers = Map.empty), Some(PREVIOUS)) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponse(mtditid, nino, taxYear, Some(PREVIOUS))

        result.futureValue shouldBe calculation
      }
    }
    "return an error" when {
      "receiving a 500+ response" in new GetCalculationResponseTest(nino, taxYear, HttpResponse(
        status = INTERNAL_SERVER_ERROR, json = Json.toJson("Error message"), headers = Map.empty), None) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponse(mtditid, nino, taxYear, None)

        result.futureValue shouldBe LiabilityCalculationError(INTERNAL_SERVER_ERROR, """"Error message"""")
      }
      "receiving a 499- response" in new GetCalculationResponseTest(nino, taxYear, HttpResponse(
        status = 499, json = Json.toJson("Error message"), headers = Map.empty), None) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponse(mtditid, nino, taxYear, None)

        result.futureValue shouldBe LiabilityCalculationError(499, """"Error message"""")
      }
      "receiving OK with invalid json" in new GetCalculationResponseTest(
        nino, taxYear, HttpResponse(status = OK, json = Json.toJson(""), headers = Map.empty), None) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponse(mtditid, nino, taxYear, None)

        result.futureValue shouldBe LiabilityCalculationError(INTERNAL_SERVER_ERROR, "Json validation error parsing calculation response")
      }
    }

    "return an error with calcType" when {
      "receiving a 500+ response" in new GetCalculationResponseTest(nino, taxYear, HttpResponse(
        status = INTERNAL_SERVER_ERROR, json = Json.toJson("Error message"), headers = Map.empty), Some(PREVIOUS)) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponse(mtditid, nino, taxYear, Some(PREVIOUS))

        result.futureValue shouldBe LiabilityCalculationError(INTERNAL_SERVER_ERROR, """"Error message"""")
      }
      "receiving a 499- response" in new GetCalculationResponseTest(nino, taxYear, HttpResponse(
        status = 499, json = Json.toJson("Error message"), headers = Map.empty), Some(PREVIOUS)) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponse(mtditid, nino, taxYear, Some(PREVIOUS))

        result.futureValue shouldBe LiabilityCalculationError(499, """"Error message"""")
      }
      "receiving OK with invalid json" in new GetCalculationResponseTest(
        nino, taxYear, HttpResponse(status = OK, json = Json.toJson(""), headers = Map.empty), Some(PREVIOUS)) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponse(mtditid, nino, taxYear, Some(PREVIOUS))

        result.futureValue shouldBe LiabilityCalculationError(INTERNAL_SERVER_ERROR, "Json validation error parsing calculation response")
      }
    }
  }
  "IncomeTaxCalculationConnector.getCalculationResponseByCalcId" should {
    "return a calculation" when {
      "receiving an OK with valid Calculation json" in new GetCalculationResponseByCalcIdTest(nino, calculationId, HttpResponse(status = OK,
        json = calculationJson, headers = Map.empty), taxYearAsInt) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponseByCalcId(mtditid, nino, calculationId, taxYearAsInt)

        result.futureValue shouldBe calculation
      }
    }
    "return an error" when {
      "receiving a 500+ response" in new GetCalculationResponseByCalcIdTest(nino, calculationId, HttpResponse(
        status = INTERNAL_SERVER_ERROR, json = Json.toJson("Error message"), headers = Map.empty), taxYearAsInt) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponseByCalcId(mtditid, nino, calculationId, taxYearAsInt)

        result.futureValue shouldBe LiabilityCalculationError(INTERNAL_SERVER_ERROR, """"Error message"""")
      }
      "receiving a 499- response" in new GetCalculationResponseByCalcIdTest(nino, calculationId, HttpResponse(
        status = 499, json = Json.toJson("Error message"), headers = Map.empty), taxYearAsInt) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponseByCalcId(mtditid, nino, calculationId, taxYearAsInt)

        result.futureValue shouldBe LiabilityCalculationError(499, """"Error message"""")
      }
      "receiving OK with invalid json" in new GetCalculationResponseByCalcIdTest(
        nino, calculationId, HttpResponse(status = OK, json = Json.toJson(""), headers = Map.empty), taxYearAsInt) {
        val result: Future[LiabilityCalculationResponseModel] = connector.getCalculationResponseByCalcId(mtditid, nino, calculationId, taxYearAsInt)

        result.futureValue shouldBe LiabilityCalculationError(INTERNAL_SERVER_ERROR, "Json validation error parsing calculation response")
      }
    }
  }
  "IncomeTaxCalculationConnector.getCalculationsFinalisationSummaryResponse" should {
    "return a calculation finalisation summary" when {
      "receiving an OK with valid Calculation json" in new GetCalculationsFinalisationSummaryResponseTest(taxYear, nino, HttpResponse(status = OK,
        json = taxLiabilitySummaryDataSA302ModelJson, headers = Map.empty)) {
        val result: Future[TaxLiabilitySummaryDataSA302ResponseModel] = connector.getCalculationsFinalisationSummaryResponse(mtditid, taxYear, nino)

        result.futureValue shouldBe taxLiabilitySummaryDataSA302Model
      }
    }

    "return an error" when {
      "receiving a 500+ response" in new GetCalculationsFinalisationSummaryResponseTest(taxYear, nino, HttpResponse(
        status = INTERNAL_SERVER_ERROR, json = Json.toJson("Error message"), headers = Map.empty)) {
        val result: Future[TaxLiabilitySummaryDataSA302ResponseModel] = connector.getCalculationsFinalisationSummaryResponse(mtditid, taxYear, nino)

        result.futureValue shouldBe TaxLiabilitySummaryDataSA302Error(INTERNAL_SERVER_ERROR, "Downstream Timeout Error Response")
      }
      "receiving a 499- response" in new GetCalculationsFinalisationSummaryResponseTest(taxYear, nino, HttpResponse(
        status = 499, json = Json.toJson("Error message"), headers = Map.empty)) {
        val result: Future[TaxLiabilitySummaryDataSA302ResponseModel] = connector.getCalculationsFinalisationSummaryResponse(mtditid, taxYear, nino)

        result.futureValue shouldBe TaxLiabilitySummaryDataSA302Error(499, """"Error message"""")
      }
      "receiving OK with invalid json" in new GetCalculationsFinalisationSummaryResponseTest(
        taxYear, nino, HttpResponse(status = OK, json = Json.toJson(""), headers = Map.empty)) {
        val result: Future[TaxLiabilitySummaryDataSA302ResponseModel] = connector.getCalculationsFinalisationSummaryResponse(mtditid, taxYear, nino)

        result.futureValue shouldBe TaxLiabilitySummaryDataSA302Error(INTERNAL_SERVER_ERROR, "Json validation error parsing calculation response")
      }
    }
  }
}