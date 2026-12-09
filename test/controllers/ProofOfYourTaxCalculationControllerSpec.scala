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

import enums.{MTDIndividual, TaxRegimeType}
import mocks.auth.MockAuthActions
import mocks.services.MockCalculationService
import models.admin.MortgageEvidence
import models.liabilitycalculation.{TaxBalanceDetails, TaxpayerDetails, TaxYearOverview}
import org.jsoup.Jsoup
import play.api
import play.api.Application
import play.api.http.Status
import play.api.test.Helpers.{contentAsString, defaultAwaitTimeout, status}
import services.CalculationService
import testConstants.BaseTestConstants.{testMtditid, testNino}

class ProofOfYourTaxCalculationControllerSpec extends MockAuthActions with MockCalculationService {

  override lazy val app: Application = applicationBuilderWithAuthBindings
    .overrides(
      api.inject.bind[CalculationService].toInstance(mockCalculationService)
    )
    .build()

  "ProofOfYourTaxCalculationController.show" should {
    "render the Overview page after retrieving the tax year overview" in {
      val overview = TaxYearOverview(
        TaxpayerDetails(testNino, "2023", TaxRegimeType.UK),
        TaxBalanceDetails(
          BigDecimal("100"),
          BigDecimal("0"),
          BigDecimal("0"),
          BigDecimal("100"),
          BigDecimal("0"),
          BigDecimal("0"),
          BigDecimal("100")
        )
      )
      setupMockGetTaxYearOverviewResponse(testMtditid, "2023", testNino)(overview)
      setupMockSuccess(MTDIndividual, enabledFeatures = List(MortgageEvidence))
      mockSingleBusinessIncomeSource()

      val controller = app.injector.instanceOf[ProofOfYourTaxCalculationController]
      val result = controller.show("2023")(fakeGetRequestBasedOnMTDUserType(MTDIndividual))

      status(result) shouldBe Status.OK
      Jsoup.parse(contentAsString(result)).select("h1").text() shouldBe "Tax Overview"
    }
  }
}
