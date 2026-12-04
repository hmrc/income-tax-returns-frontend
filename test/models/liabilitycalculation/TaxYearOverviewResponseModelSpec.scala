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

package models.liabilitycalculation

import enums.TaxRegimeType
import play.api.http.Status
import play.api.libs.json.*
import testUtils.UnitSpec

class TaxYearOverviewResponseModelSpec extends UnitSpec {

  "TaxYearOverview" should {
    "round-trip through JSON as a TaxYearOverviewResponseModel" in {
      val overview = TaxYearOverview(
        TaxpayerDetails("AA123456A", "2024", TaxRegimeType.UK, Some("1234567890")),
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
      val response: TaxYearOverviewResponseModel = overview
      val json = Json.obj(
        "taxpayerDetails" -> Json.obj(
          "nino" -> "AA123456A",
          "taxYear" -> "2024",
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

      Json.toJson(overview) shouldBe json
      json.as[TaxYearOverview] shouldBe response
    }
  }

  "TaxYearOverviewError" should {
    "be a TaxYearOverviewResponseModel with its status and message" in {
      val error: TaxYearOverviewResponseModel = TaxYearOverviewError(Status.INTERNAL_SERVER_ERROR, "Internal server error")

      error shouldBe TaxYearOverviewError(Status.INTERNAL_SERVER_ERROR, "Internal server error")
    }
  }
}
