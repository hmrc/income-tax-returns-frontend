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

package views.partials.taxYearSummary

import enums.TaxRegimeType
import models.liabilitycalculation.{TaxBalanceDetails, TaxpayerDetails, TaxYearOverview}
import org.jsoup.Jsoup
import testUtils.TestSupport
import views.html.partials.taxYearSummary.TaxYearOverviewContentTable

import scala.jdk.CollectionConverters.*

class TaxYearOverviewContentTableSpec extends TestSupport {
  private val view = app.injector.instanceOf[TaxYearOverviewContentTable]
  private val details = TaxBalanceDetails(
    totalTaxAmount = BigDecimal("100.25"),
    interest = BigDecimal("1.25"),
    penalties = BigDecimal("2.50"),
    subTotal = BigDecimal("104.00"),
    totalPayments = BigDecimal("50.00"),
    totalOtherAdjustments = BigDecimal("1.00"),
    total = BigDecimal("53.00"),
    taxOverpaidfromReturnfiled = Some(BigDecimal("3.00")),
    taxRepaid = Some(BigDecimal("2.00"))
  )
  private val taxpayer = TaxpayerDetails("AA123456A", "2024", TaxRegimeType.UK)

  private def rows(balance: TaxBalanceDetails, isAgent: Boolean = false): Seq[(String, String)] =
    Jsoup.parse(view(TaxYearOverview(taxpayer, balance), isAgent).body)
      .select("tbody tr").asScala.toSeq.map { row =>
        (row.select("th").text(), row.select("td").text())
      }

  private def label(key: String): String = messages(s"proof-of-your-tax.overview.table-row.$key")

  "The tax year overview table" should {
    "show all amounts in message-key order for individuals and agents" in {
      val expected = Seq(
        label("tax") -> "£100.25",
        label("overpaid") -> "£3.00",
        label("interest") -> "£1.25",
        label("penalties") -> "£2.50",
        label("subTotal") -> "£104.00",
        label("repaid") -> "£2.00",
        label("payments") -> "£50.00",
        label("adjustments") -> "£1.00",
        label("total") -> "£53.00"
      )
      rows(details) shouldBe expected
      rows(details, isAgent = true) shouldBe expected
    }

    "omit absent optional rows independently without omitting zero amounts" in {
      val noOverpayment = rows(details.copy(taxOverpaidfromReturnfiled = None, taxRepaid = Some(BigDecimal(0))))
      noOverpayment.map(_._1) should not contain label("overpaid")
      noOverpayment should contain(label("repaid") -> "£0.00")
      noOverpayment.size shouldBe 8

      val noRepayment = rows(details.copy(taxOverpaidfromReturnfiled = Some(BigDecimal(0)), taxRepaid = None))
      noRepayment should contain(label("overpaid") -> "£0.00")
      noRepayment.map(_._1) should not contain label("repaid")
      noRepayment.size shouldBe 8

      val neither = rows(details.copy(taxOverpaidfromReturnfiled = None, taxRepaid = None, interest = BigDecimal(0)))
      neither.map(_._1) should not contain label("overpaid")
      neither.map(_._1) should not contain label("repaid")
      neither should contain(label("interest") -> "£0.00")
      neither.size shouldBe 7
    }
  }
}
