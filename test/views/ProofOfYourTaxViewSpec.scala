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

package views

import enums.TaxRegimeType
import models.liabilitycalculation.{TaxBalanceDetails, TaxpayerDetails, TaxYearOverview}
import org.jsoup.Jsoup
import play.api.i18n.Lang
import play.api.test.FakeRequest
import testUtils.TestSupport
import views.html.ProofOfYourTaxView

class ProofOfYourTaxViewSpec extends TestSupport {
  private val view = app.injector.instanceOf[ProofOfYourTaxView]
  private val balance = TaxBalanceDetails(100, 0, 0, 100, 0, 0, 100)

  "The proof of tax view" should {
    "show the income tax region immediately below the heading in English and Welsh" in {
      for {
        region <- TaxRegimeType.values.toSeq
        (language, prefix) <- Seq("en" -> "Income tax status:", "cy" -> "Statws treth incwm:")
        isAgent <- Seq(false, true)
      } {
        val overview = TaxYearOverview(TaxpayerDetails("AA123456A", "2024", region), balance)
        val document = Jsoup.parse(view(2024, None, isAgent, overview)(
          FakeRequest(), messagesApi.preferred(Seq(Lang(language)))
        ).body)

        val paragraph = document.selectFirst("h1#heading + p.govuk-body")
        paragraph should not be null
        paragraph.text() shouldBe s"$prefix $region"
      }
    }
  }
}
