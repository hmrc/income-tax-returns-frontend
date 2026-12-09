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

package models.liabilitycalculation.viewmodels

import models.liabilitycalculation.sa302.Data
import uk.gov.hmrc.auth.core.retrieve.Name

case class DefinedField(name: String, value: BigDecimal)

case class ProofOfYourIncomeCalculationViewModel(
                                                calculationType: Option[String],
                                                name: Option[Name],
                                                startYear: String,
                                                endYear: String,
                                                sa302Data: Option[Data],
                                                utr: Option[String]
                                                ) {

  val isCalculationConfirmed: Boolean = calculationType.exists(t => t == "DF" || t == "CA")
  val usersName: Option[String] =
    name.flatMap: record =>
      val parts = Seq(record.name, record.lastName).flatten
      Option.when(parts.nonEmpty)(parts.mkString(" "))

  def definedFields: List[DefinedField] =
    sa302Data
      .map { data =>
        data.productElementNames
          .zip(data.productIterator)
          .collect {
            case (name, Some(v: BigDecimal)) if v != BigDecimal(0) => DefinedField(name, v)
            case (name, Some(v: Int)) if v != 0                      => DefinedField(name, BigDecimal(v))
          }
          .toList
      }
      .getOrElse(Nil)
}
