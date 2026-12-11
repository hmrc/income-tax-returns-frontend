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

import enums.{MTDIndividual, MTDPrimaryAgent}
import helpers.GetInsourceDetailsStub
import helpers.WiremockHelper
import models.admin.MortgageEvidence
import org.jsoup.Jsoup
import play.api.http.Status.OK
import testConstants.BaseIntegrationTestConstants.{testMtditid, testNino}
import testConstants.ReturnIntegrationTestConstants.businessAndPropertyResponseWoMigration

class ProofOfYourTaxCalculationControllerISpec extends ControllerISpecHelper {

  val taxYear = "2024"
  val endpoint = s"/manage-self-assessment/calculations/proof-of-income/$taxYear/tax-overview"
  val agentEndpoint = s"/agents/manage-self-assessment/calculations/proof-of-income/$taxYear/tax-overview"
  val downstreamPath = s"/income-tax-calculation/tax-year-overviews/$testNino/$taxYear"
  val taxYearOverviewJson =
    """
      |{
      |  "taxpayerDetails": {
      |    "nino": "AA123456A",
      |    "taxYear": "2024",
      |    "incomeTaxRegion": "UK"
      |  },
      |  "taxbalanceDetails": {
      |    "totalTaxAmount": 100,
      |    "interest": 0,
      |    "penalties": 0,
      |    "subTotal": 100,
      |    "totalPayments": 0,
      |    "totalOtherAdjustments": 0,
      |    "total": 100
      |  }
      |}
      |""".stripMargin

  "ProofOfYourTaxCalculationController" should {
    "show the Overview page when the tax year overview is returned" in {
      stubAuthorised(MTDIndividual, List(MortgageEvidence))
      GetInsourceDetailsStub.stubGetIncomeSourceDetailsResponse(testMtditid)(OK, businessAndPropertyResponseWoMigration)
      WiremockHelper.stubGet(downstreamPath, OK, taxYearOverviewJson)

      val result = buildMTDClient(endpoint).futureValue

      result.status shouldBe OK
      Jsoup.parse(result.body).select("h1").text() shouldBe "Tax Overview"
      WiremockHelper.verifyGetWithHeaders(downstreamPath, "mtditid", testMtditid)
    }

    "show the Overview page for a confirmed agent when the tax year overview is returned" in {
      stubAuthorised(MTDPrimaryAgent, List(MortgageEvidence))
      GetInsourceDetailsStub.stubGetIncomeSourceDetailsResponse(testMtditid)(OK, businessAndPropertyResponseWoMigration)
      WiremockHelper.stubGet(downstreamPath, OK, taxYearOverviewJson)

      val result = buildMTDClient(agentEndpoint, getAdditionalCookies(MTDPrimaryAgent)).futureValue

      result.status shouldBe OK
      Jsoup.parse(result.body).select("h1").text() shouldBe "Tax Overview"
      WiremockHelper.verifyGetWithHeaders(downstreamPath, "mtditid", testMtditid)
    }
  }
}
