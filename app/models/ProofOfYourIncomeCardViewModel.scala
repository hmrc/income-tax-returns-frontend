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

package models

import models.incomeSourceDetails.TaxYear
import play.api.i18n.Messages

case class ProofOfYourIncomeCardViewModel(taxYearStart: Int,
                                          calculationType: String,
                                          currentYear: Int,
                                          isLegacy: Boolean = false,
                                          saUtr: Option[String]) {

  val calculationTypeIsValid: Boolean = ("DF", "CA", "IF", "IA", "CR", "AM", "IC").toList.contains(calculationType)
  val itsCurrentTaxYear: Boolean = taxYearStart == currentYear
  val taxYearEnd: Int = taxYearStart + 1
  val taxYear = TaxYear(taxYearStart, taxYearEnd).formatAsShortYearRange
  
  def getCardHeader()(implicit messages: Messages): String = {
    if (!isLegacy) {
      if(itsCurrentTaxYear) {
        messages("newHome.overview.tax-year.proofOfIncome.card.currentTY.header", taxYearStart.toString, (taxYearStart + 1).toString)
      }else {
        messages("newHome.overview.tax-year.proofOfIncome.card.previousTY.header", taxYearStart.toString, (taxYearStart + 1).toString)
      }
    } else {
      messages("newHome.overview.tax-year.proofOfIncome.card.legacy.header", taxYearStart.toString, (taxYearStart + 1).toString)
    }
  }

  def getCardRows()(implicit messages: Messages): Seq[CardRow] = {
    if (!isLegacy) {
      val sa302CardBase = CardRow(messages("newHome.overview.tax-year.proofOfIncome.card.sa302key"),
        "",
        RowType.Income,
        Some(messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.action")))

      val taxYearOverviewCardBase = CardRow(messages("newHome.overview.tax-year.proofOfIncome.card.taxYearOverviewKey"),
        "",
        RowType.Tax,
        Some(messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.action")))

      calculationType match {
        //CR, AM & IC -> #2150
        case "DF" | "CA" | "CR" | "AM" => Seq(
          sa302CardBase.copy(rowDescription = messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.proof")),
          taxYearOverviewCardBase.copy(rowDescription = messages("newHome.overview.tax-year.proofOfIncome.card.taxYearOverviewValue.proof"))
        )
        case "IF" | "IA" | "IC" => Seq(
          sa302CardBase.copy(rowDescription = messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.incomplete")),
          taxYearOverviewCardBase.copy(rowDescription = messages("newHome.overview.tax-year.proofOfIncome.card.taxYearOverviewValue.notAvailable"), action = None)
        )
        case _ => Seq.empty
      }
    }else {
      Seq(CardRow(messages("newHome.overview.tax-year.proofOfIncome.card.legacy"),
        messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.legacy"),
        RowType.Income,
        Some(messages("newHome.overview.tax-year.proofOfIncome.card.sa302value.action"))))
    }
  }
}

enum RowType:
  case Income, Tax

case class CardRow(rowHeader: String, rowDescription: String, rowType: RowType, action: Option[String])

