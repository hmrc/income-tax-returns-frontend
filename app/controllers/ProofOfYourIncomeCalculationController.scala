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

import auth.{AuthActions, MtdItUser}
import config.{FrontendAppConfig, ItvcErrorHandler}
import config.featureswitch.FeatureSwitching
import connectors.CalculationListConnector
import models.admin.MortgageEvidence
import models.calculationList.{CalculationListErrorModel, CalculationListModel}
import models.core.Nino
import models.liabilitycalculation.sa302.{Data, TaxLiabilitySummaryDataSA302Error, TaxLiabilitySummaryDataSA302Model}
import models.liabilitycalculation.viewmodels.{IncomeReceivedViewModel, ProofOfYourIncomeCalculationViewModel}
import play.api.Logging
import play.api.i18n.I18nSupport
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents, Result}
import services.CalculationService
import uk.gov.hmrc.http.HeaderCarrier
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController
import views.html.ProofOfYourIncomeCalculationView

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ProofOfYourIncomeCalculationController @Inject()(authActions: AuthActions,
                                                       view: ProofOfYourIncomeCalculationView,
                                                       calculationService: CalculationService,
                                                       calculationListConnector: CalculationListConnector,
                                                       itvcErrorHandler: ItvcErrorHandler)
                                                      (implicit val ec: ExecutionContext,
                                                       mcc: MessagesControllerComponents,
                                                       val appConfig: FrontendAppConfig)
  extends FrontendController(mcc) with I18nSupport with FeatureSwitching with Logging {

  
  def show(taxYear: String, calculationId: String): Action[AnyContent] = authActions.asMTDIndividual().async {
    implicit user => 
      if(isEnabled(MortgageEvidence)){
        handleRequest(appConfig.individualProofOfYourIncome, false, user.mtditid, taxYear, user.nino, calculationId)
      }else {
        Future.successful(Redirect(appConfig.individualYourTasksUrl))
      }
  }

  def showAgent(taxYear: String, calculationId: String): Action[AnyContent] = authActions.asMTDPrimaryAgent().async  {
    implicit user =>
      if (isEnabled(MortgageEvidence)) {
        handleRequest(appConfig.agentProofOfYourIncome, true, user.mtditid, taxYear, user.nino, calculationId)
      } else {
        Future.successful(Redirect(appConfig.agentYourTasksUrl))
      }
  }

  def handleRequest(backUrl: String, isAgent: Boolean, mtditid: String, taxYear: String,
                    taxableEntityId: String, calculationId: String)
                   (implicit user: MtdItUser[_], hc: HeaderCarrier, ec: ExecutionContext): Future[Result] = {
    val taxYearStart = "20" + taxYear.take(2)
    val taxYearEnd = "20" + taxYear.takeRight(2)
    calculationListConnector.getCalculationList(Nino(taxableEntityId), taxYearEnd, mtditid).flatMap{
      case res: CalculationListModel => {
        calculationService.getCalculationsFinalisationSummaryResponse(mtditid, taxYear, taxableEntityId, res.calculationId.get).map {
                case successModel: TaxLiabilitySummaryDataSA302Model => {
                  val viewModel = ProofOfYourIncomeCalculationViewModel(successModel.metadata.map(_.calculationType.name), user.userName,
                    taxYearStart, taxYearEnd, assembleIncomeReceivedViewModel(successModel.data), user.saUtr)
                  Ok(view(Some(backUrl), isAgent, viewModel))
                }
                case _: TaxLiabilitySummaryDataSA302Error => itvcErrorHandler.showInternalServerError()
              }
      }
      case _: CalculationListErrorModel => Future.successful(itvcErrorHandler.showInternalServerError())
    }
  }

  private def assembleIncomeReceivedViewModel(data: Option[Data]): IncomeReceivedViewModel = {
     data match {
       case None => IncomeReceivedViewModel.empty
       case Some(record) => IncomeReceivedViewModel(record)
     }
  }
}
