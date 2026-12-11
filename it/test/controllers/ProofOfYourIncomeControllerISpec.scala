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
import helpers.{GetInsourceDetailsStub, WiremockHelper}
import helpers.servicemocks.{ITSAStatusDetailsStub, IncomeTaxCalculationStub}
import models.admin.MortgageEvidence
import org.jsoup.Jsoup
import play.api.http.Status.OK
import testConstants.BaseIntegrationTestConstants.{testMtditid, testNino}
import testConstants.NewCalcBreakdownItTestConstants.liabilityCalculationModelSuccessful
import testConstants.ReturnIntegrationTestConstants.businessAndPropertyResponseWoMigration

class ProofOfYourIncomeControllerISpec extends ControllerISpecHelper {
  private val taxOverviewJson =
    s"""{"taxpayerDetails":{"nino":"$testNino","taxYear":"2022","incomeTaxRegion":"UK"},
       |"taxbalanceDetails":{"totalTaxAmount":100,"interest":0,"penalties":0,"subTotal":100,
       |"totalPayments":0,"totalOtherAdjustments":0,"total":100}}""".stripMargin

  Seq(MTDIndividual, MTDPrimaryAgent).foreach { role =>
    val prefix = if (role == MTDIndividual) "" else "/agents"
    val incomePath = s"$prefix/mortgage-evidence/proof-of-income"
    val taxPath = s"$prefix/manage-self-assessment/calculations/proof-of-income/2022/tax-overview"
    val cookies = getAdditionalCookies(role)

    def stubPage(calculationType: String): Unit = {
      stubAuthorised(role, List(MortgageEvidence))
      GetInsourceDetailsStub.stubGetIncomeSourceDetailsResponse(testMtditid)(OK, businessAndPropertyResponseWoMigration)
      WiremockHelper.stubGet(ITSAStatusDetailsStub.getUrl("21-22", futureYears = true, testNino), OK,
        """[{"taxYear":"2021-22"}]""")
      val response = liabilityCalculationModelSuccessful.copy(
        metadata = liabilityCalculationModelSuccessful.metadata.copy(calculationType = calculationType)
      )
      IncomeTaxCalculationStub.stubGetCalculationResponse(testNino, "2022")(OK, response)
    }

    s"the proof of income page for $role" should {
      "link to the tax overview for the end year and open it" in {
        stubPage("DF")
        val downstreamPath = s"/income-tax-calculation/tax-year-overviews/$testNino/2022"
        WiremockHelper.stubGet(downstreamPath, OK, taxOverviewJson)

        val response = buildMTDClient(incomePath, cookies).futureValue
        response.status shouldBe OK
        val rows = Jsoup.parse(response.body).select(".govuk-summary-list__row")
        val taxRow = rows.select(".govuk-summary-list__key:containsOwn(Tax year overview)").first().parent()
        val href = taxRow.select("a").attr("href")
        href shouldBe s"$basePath$taxPath"

        val overview = buildMTDClient(href.stripPrefix(basePath), cookies).futureValue
        overview.status shouldBe OK
        Jsoup.parse(overview.body).select("h1").text() shouldBe "Tax Overview"
        WiremockHelper.verifyGetWithHeaders(downstreamPath, "mtditid", testMtditid)
      }

      "show no tax overview link when the calculation is incomplete" in {
        stubPage("IF")

        val response = buildMTDClient(incomePath, cookies).futureValue
        response.status shouldBe OK
        val rows = Jsoup.parse(response.body).select(".govuk-summary-list__row")
        val taxRow = rows.select(".govuk-summary-list__key:containsOwn(Tax year overview)").first().parent()
        taxRow.select(".card-row-description-class").text() shouldBe "Not available yet"
        taxRow.select("a").size() shouldBe 0
      }
    }
  }
}
