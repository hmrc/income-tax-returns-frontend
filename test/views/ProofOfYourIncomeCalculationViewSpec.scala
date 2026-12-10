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

import models.liabilitycalculation.sa302.Data
import models.liabilitycalculation.viewmodels.ProofOfYourIncomeCalculationViewModel
import testUtils.ViewSpec
import views.html.ProofOfYourIncomeCalculationView
import uk.gov.hmrc.auth.core.retrieve.Name

class ProofOfYourIncomeCalculationViewSpec extends ViewSpec {


  def proofOfYourIncomeCalculationView: ProofOfYourIncomeCalculationView = app.injector.instanceOf[ProofOfYourIncomeCalculationView]

  val backUrl = "testUrl"

  "Proof of your income calculation view" when {
    "provided with values in viewModel and calculation is confirmed" should {
      val viewModel = ProofOfYourIncomeCalculationViewModel(
        calculationType = Some("DF"),
        name = Some(Name(Some("John"), Some("Doe"))),
        startYear = "2025",
        endYear = "2026",
        sa302Data = Some(Data(
          payFromAllEmployments = Some(BigDecimal(15_000)),
          totalIncomeReceived = Some(15_000)
        )),
        utr = Some("utr-123"))
      lazy val view = proofOfYourIncomeCalculationView(backUrl = Some(backUrl), isAgent = false, viewModel = viewModel)

      "have correct header" in new Setup(view) {
        document.getElementById("heading").text shouldBe messages("proof-of-your-income.calculation.title")
      }
      "have correct paragraph about completed return" in new Setup(view) {
        document.getElementById("calculation-complete-p").text shouldBe messages("proof-of-your-income.calculation.completed.p")
      }
      "have table present" in new Setup(view) {
        Option(document.getElementById("income-received-table")).isDefined shouldBe true
      }
      "have two rows in the table" in new Setup(view) {
      val rows = document.select("tbody tr")
      rows.size() shouldBe 2

      rows.get(0).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.payFromAllEmployments")
      rows.get(0).select("td").get(1).text shouldBe "£15,000.00"

      rows.get(1).select("td").get(0).text shouldBe messages("proof-of-your-income.calculation.table.totalIncomeReceived")
      rows.get(1).select("td").get(1).text shouldBe "£15,000.00"
      }
    }
  }

}
