/*
 * Copyright 2023 HM Revenue & Customs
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

package mocks.connectors

import connectors.IncomeTaxCalculationConnector
import enums.TaxYearSummary.CalculationRecord
import models.liabilitycalculation.sa302.TaxLiabilitySummaryDataSA302ResponseModel
import models.liabilitycalculation.{LiabilityCalculationResponseModel, TaxYearOverview}
import testUtils.UnitSpec
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.*
import org.scalatest.BeforeAndAfterEach

import scala.concurrent.Future

trait MockIncomeTaxCalculationConnector extends UnitSpec with BeforeAndAfterEach {

  lazy val mockIncomeTaxCalculationConnector: IncomeTaxCalculationConnector = mock(classOf[IncomeTaxCalculationConnector])

  def mockGetCalculationResponse(mtditid: String, nino: String, taxYear: String, calculationRecord: Option[CalculationRecord])(response: LiabilityCalculationResponseModel): Unit = {
    when(mockIncomeTaxCalculationConnector.getCalculationResponse(
      ArgumentMatchers.eq(mtditid),
      ArgumentMatchers.eq(nino),
      ArgumentMatchers.eq(taxYear),
      ArgumentMatchers.eq(calculationRecord)
    )(ArgumentMatchers.any(), ArgumentMatchers.any())) thenReturn Future.successful(response)
  }

  def mockGetTaxYearOverview(mtditid: String, nino: String, taxYear: String)(response: TaxYearOverview): Unit = {
    when(mockIncomeTaxCalculationConnector.getTaxYearOverview(
      ArgumentMatchers.eq(mtditid),
      ArgumentMatchers.eq(nino),
      ArgumentMatchers.eq(taxYear)
    )(ArgumentMatchers.any(), ArgumentMatchers.any())) thenReturn Future.successful(response)
  }
  def mockGetCalculationsFinalisationSummaryResponse(mtditid: String, taxYear: String, taxableEntityId: String,
                                                     calculationId: String)(response: TaxLiabilitySummaryDataSA302ResponseModel): Unit = {
    when(mockIncomeTaxCalculationConnector.getCalculationsFinalisationSummaryResponse(
      ArgumentMatchers.eq(mtditid),
      ArgumentMatchers.eq(taxYear),
      ArgumentMatchers.eq(taxableEntityId)
    )(ArgumentMatchers.any(), ArgumentMatchers.any())) thenReturn Future.successful(response)
  }

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockIncomeTaxCalculationConnector)
  }

}
