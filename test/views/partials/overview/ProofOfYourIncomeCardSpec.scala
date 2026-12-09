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

package views.partials.overview

import config.FrontendAppConfig
import models.ProofOfYourIncomeCardViewModel
import org.jsoup.Jsoup
import testUtils.TestSupport
import views.html.partials.overview.ProofOfYourIncomeCard

class ProofOfYourIncomeCardSpec extends TestSupport {
  private val view = app.injector.instanceOf[ProofOfYourIncomeCard]
  private val appConfig = app.injector.instanceOf[FrontendAppConfig]
  private val model = ProofOfYourIncomeCardViewModel(2021, "DF", 2023, false, None)
  private val calculationId = "test-calculation"

  Seq(false, true).foreach { isAgent =>
    val prefix = if (isAgent) "/agents" else ""

    s"the card for isAgent=$isAgent" should {
      "link the income and tax rows to their respective destinations" in {
        val rows = Jsoup.parse(view(model, isAgent, calculationId).body).select(".govuk-summary-list__row")

        rows.size() shouldBe 2
        rows.get(0).select("a").attr("href") shouldBe
          s"/manage-self-assessment/calculations$prefix/manage-self-assessment/calculations/proof-of-income/21-22/sa302"
        rows.get(1).select("a").attr("href") shouldBe
          s"/manage-self-assessment/calculations$prefix/mortgage-evidence/proof-of-tax/2022"
      }

      "not link the unavailable tax row for an incomplete calculation" in {
        val rows = Jsoup.parse(view(model.copy(calculationType = "IF"), isAgent, calculationId).body)
          .select(".govuk-summary-list__row")

        rows.size() shouldBe 2
        rows.get(0).select("a").size() shouldBe 1
        rows.get(1).select("a").size() shouldBe 0
      }

      "keep the legacy row linked to the SA viewer" in {
        val utr = "1234567890"
        val rows = Jsoup.parse(view(model.copy(isLegacy = true, saUtr = Some(utr)), isAgent, calculationId).body)
          .select(".govuk-summary-list__row")

        rows.size() shouldBe 1
        rows.get(0).select("a").attr("href") shouldBe appConfig.saViewLandPService(utr)
      }
    }
  }
}
