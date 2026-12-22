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
import models.admin.MortgageEvidence
import models.liabilitycalculation.{TaxYearOverview, TaxYearOverviewError}
import play.api.i18n.I18nSupport
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents, Result}
import services.CalculationService
import uk.gov.hmrc.http.HeaderCarrier
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController
import views.html.ProofOfYourTaxView

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ProofOfYourTaxCalculationController @Inject()(
                                                     authActions: AuthActions,
                                                     view: ProofOfYourTaxView,
                                                     calculationService: CalculationService,
                                                     itvcErrorHandler: ItvcErrorHandler
)(
  implicit val ec: ExecutionContext,
  mcc: MessagesControllerComponents,
  val appConfig: FrontendAppConfig
) extends FrontendController(mcc) with I18nSupport with FeatureSwitching {

  def show(taxYear: String): Action[AnyContent] = authActions.asMTDIndividual().async { implicit user =>
    if (isEnabled(MortgageEvidence)) {
      handleRequest(appConfig.individualProofOfYourIncome, isAgent = false, user.mtditid, taxYear, user.nino)
    } else {
      Future.successful(Redirect(appConfig.individualYourTasksUrl))
    }
  }

  def showAgent(taxYear: String): Action[AnyContent] = authActions.asMTDAgentWithConfirmedClient().async { implicit user =>
    if (isEnabled(MortgageEvidence)) {
      handleRequest(appConfig.agentProofOfYourIncome, isAgent = true, user.mtditid, taxYear, user.nino)
    } else {
      Future.successful(Redirect(appConfig.agentYourTasksUrl))
    }
  }

  private def handleRequest(backUrl: String, isAgent: Boolean, mtditid: String, taxYear: String, nino: String)
                           (implicit user: MtdItUser[_], hc: HeaderCarrier, ec: ExecutionContext): Future[Result] =
    calculationService.getTaxYearOverviewResponse(mtditid, taxYear, nino).map {
      case overview: TaxYearOverview => Ok(view(taxYear.toInt, Some(backUrl), isAgent, overview))
      case _: TaxYearOverviewError => itvcErrorHandler.showInternalServerError()
    }
}
