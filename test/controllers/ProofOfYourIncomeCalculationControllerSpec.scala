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

package controllers

import auth.AuthActions
import enums.CalculationReasonType.CustomerRequest
import enums.CalculationType.{DECLARE_FINALISATION, INTENT_TO_AMEND}
import enums.TaxRegimeType.UK
import enums.{CalculationType, MTDIndividual, MTDPrimaryAgent, MTDUserRole}
import mocks.auth.MockAuthActions
import mocks.services.MockCalculationService
import models.admin.MortgageEvidence
import models.liabilitycalculation.sa302.{Data, Metadata, TaxLiabilitySummaryDataSA302Error, TaxLiabilitySummaryDataSA302Model}
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.*
import play.api
import play.api.Application
import play.api.http.Status
import play.api.test.Helpers.*
import services.CalculationService
import views.html.ProofOfYourIncomeCalculationView

import scala.concurrent.Future

class ProofOfYourIncomeCalculationControllerSpec extends MockAuthActions
  with MockCalculationService {

  override lazy val app: Application = applicationBuilderWithAuthBindings
    .overrides(
      api.inject.bind[CalculationService].toInstance(mockCalculationService),
    ).build()

  val view: ProofOfYourIncomeCalculationView = app.injector.instanceOf(classOf[ProofOfYourIncomeCalculationView])
  val authActions: AuthActions = app.injector.instanceOf(classOf[AuthActions])
  val testController: ProofOfYourIncomeCalculationController = app.injector.instanceOf[ProofOfYourIncomeCalculationController]

  val taxYear = "2026"
  val calculationId = "adb267f3-4f87-4d46-9da8-5391c685b829"

  val calculationCompleteParagraph = "Your tax return is complete"
  val calculationIncompleteParagraph = "Your tax return is incomplete"
  val calculationCompleteParagraph1 = "You can use this calculation as proof of your income."
  val roles: List[MTDUserRole] = List(MTDIndividual, MTDPrimaryAgent)

  def getSA302Response(calculationType: CalculationType): TaxLiabilitySummaryDataSA302Model = TaxLiabilitySummaryDataSA302Model(
    metadata = Metadata(
      calculationId = calculationId,
      taxYear = taxYear.toInt,
      calculationReason = CustomerRequest,
      calculationTimestamp = "2026-12-01 09:11:54",
      calculationType = calculationType,
      taxRegime = UK,
      uniqueTaxpayerReference = "utr-123"
    ),
    data = Some(Data(
      payFromAllEmployments = Some(BigDecimal(25_000)),
      totalIncomeReceived = 25_000,
      totalAllowancesAndDeductions = 0,
      totalTaxableIncomeDue = 0,
      totalChargedTaxableIncome = 0,
    )),
    messages = None
  )

  roles.foreach { mtdRole =>
    val fakeRequest = fakeGetRequestBasedOnMTDUserType(mtdRole)
    val isAgent = mtdRole != MTDIndividual
    s"show(isAgent = $isAgent)" when {
      val action = if (isAgent) testController.showAgent(taxYear) else testController.show(taxYear)
      s"the user is authenticated as $mtdRole" should {
        "render view your calculation page" when {
          "return is complete and FS is enabled" in {
            mockSingleBusinessIncomeSource()
            when(mockCalculationService.getCalculationsFinalisationSummaryResponse(any(), any(), any())(any(), any()))
              .thenReturn(Future.successful(getSA302Response(DECLARE_FINALISATION)))
            val activeSwitches = List(MortgageEvidence)
            setupMockSuccess(mtdRole, enabledFeatures = activeSwitches)
            val result = action(fakeRequest)

            status(result) shouldBe Status.OK

            val document: Document = Jsoup.parse(contentAsString(result))
            document.getElementById("calculation-complete-p").text() should include(calculationCompleteParagraph)
            document.getElementById("calculation-complete-p1").text() should include(calculationCompleteParagraph1)
          }

          "return is incomplete and FS is enabled" in {
            mockSingleBusinessIncomeSource()
            when(mockCalculationService.getCalculationsFinalisationSummaryResponse(any(), any(), any())(any(), any()))
              .thenReturn(Future.successful(getSA302Response(INTENT_TO_AMEND)))
            val activeSwitches = List(MortgageEvidence)
            setupMockSuccess(mtdRole, enabledFeatures = activeSwitches)
            val result = action(fakeRequest)

            status(result) shouldBe Status.OK

            val document: Document = Jsoup.parse(contentAsString(result))
            document.getElementById("calculation-not-complete-p").text() should include(calculationIncompleteParagraph)
          }

          "return INTERNAL_SERVER_ERROR when 'taxYear' is not valid 'Int' value and FS is enabled" in {
            val actionError = if (isAgent) testController.showAgent("InvalidIntFormatTaxYear") else testController.show("InvalidIntFormatTaxYear")
            mockSingleBusinessIncomeSource()
            when(mockCalculationService.getCalculationsFinalisationSummaryResponse(any(), any(), any())(any(), any()))
              .thenReturn(Future.successful(getSA302Response(INTENT_TO_AMEND)))
            val activeSwitches = List(MortgageEvidence)
            setupMockSuccess(mtdRole, enabledFeatures = activeSwitches)
            val result = actionError(fakeRequest)

            status(result) shouldBe Status.INTERNAL_SERVER_ERROR
          }

          "return Error when 'getCalculationsFinalisationSummaryResponse' returns 'TaxLiabilitySummaryDataSA302Error' and FS is enabled" in {
            val actionError = if (isAgent) testController.showAgent("InvalidIntFormatTaxYear") else testController.show("InvalidIntFormatTaxYear")
            mockSingleBusinessIncomeSource()
            when(mockCalculationService.getCalculationsFinalisationSummaryResponse(any(), any(), any())(any(), any()))
              .thenReturn(Future.successful(TaxLiabilitySummaryDataSA302Error(INTERNAL_SERVER_ERROR, "Something went wrong")))
            val activeSwitches = List(MortgageEvidence)
            setupMockSuccess(mtdRole, enabledFeatures = activeSwitches)
            val result = actionError(fakeRequest)

            status(result) shouldBe Status.INTERNAL_SERVER_ERROR
          }
        }

        "Issue a 303 redirect call" when {
          "FS is disabled" in {
            mockSingleBusinessIncomeSource()

            setupMockSuccess(mtdRole)
            val result = action(fakeRequest)

            status(result) shouldBe Status.SEE_OTHER
          }
        }
      }
    }
  }
}

