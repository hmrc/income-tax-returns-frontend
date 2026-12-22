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
import config.featureswitch.FeatureSwitching
import config.{FrontendAppConfig, ItvcErrorHandler, ShowInternalServerError}
import models.admin.MortgageEvidence
import models.incomeSourceDetails.TaxYear
import models.liabilitycalculation.sa302.{TaxLiabilitySummaryDataSA302Error, TaxLiabilitySummaryDataSA302Model}
import models.liabilitycalculation.viewmodels.ProofOfYourIncomeCalculationViewModel
import org.apache.xmlgraphics.util.MimeConstants
import play.api.Logging
import play.api.i18n.{I18nSupport, Messages}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents, Result}
import services.{CalculationService, FopService}
import uk.gov.hmrc.http.HeaderCarrier
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController
import utils.XSLScalaBridge
import views.html.ProofOfYourIncomeCalculationView
import views.xml.pdfs.ProofOfIncomeCalculationPDF

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ProofOfYourIncomeCalculationController @Inject()(authActions: AuthActions,
                                                       view: ProofOfYourIncomeCalculationView,
                                                       calculationService: CalculationService,
                                                       fopService: FopService,
                                                       pdfTemplate: ProofOfIncomeCalculationPDF,
                                                       itvcErrorHandler: ItvcErrorHandler)
                                                      (implicit val ec: ExecutionContext,
                                                       mcc: MessagesControllerComponents,
                                                       val appConfig: FrontendAppConfig)
  extends FrontendController(mcc) with I18nSupport with FeatureSwitching with Logging {


  def show(taxYear: Int): Action[AnyContent] = authActions.asMTDIndividual().async {
    implicit user =>
      if (isEnabled(MortgageEvidence)) {
        handleRequest(appConfig.individualProofOfYourIncome, false, user.mtditid, taxYear, user.nino)
      } else {
        Future.successful(Redirect(appConfig.individualYourTasksUrl))
      }
  }

  def showAgent(taxYear: Int): Action[AnyContent] = authActions.asMTDPrimaryAgent().async {
    implicit user =>
      if (isEnabled(MortgageEvidence)) {
        handleRequest(appConfig.agentProofOfYourIncome, true, user.mtditid, taxYear, user.nino)
      } else {
        Future.successful(Redirect(appConfig.agentYourTasksUrl))
      }
  }

  def handleRequest(backUrl: String, isAgent: Boolean, mtditid: String, taxYear: Int,
                    taxableEntityId: String)
                   (implicit user: MtdItUser[_], hc: HeaderCarrier, ec: ExecutionContext): Future[Result] = {
    val taxYearTemp = TaxYear.makeTaxYearWithEndYear(taxYear)

    calculationService.getCalculationsFinalisationSummaryResponse(mtditid, taxYearTemp.formatAsShortYearRange, taxableEntityId).map {
      case successModel: TaxLiabilitySummaryDataSA302Model => {
        val viewModel = ProofOfYourIncomeCalculationViewModel(successModel.metadata.map(_.calculationType.name), user.userName,
          taxYearTemp.startYear.toString, taxYearTemp.endYear.toString, successModel.data, user.saUtr)
        Ok(view(Some(backUrl), isAgent, viewModel))
      }
      case _: TaxLiabilitySummaryDataSA302Error => itvcErrorHandler.showInternalServerError()
    }
  }

  def handlePDFRequest(itvcErrorHandler: ShowInternalServerError, taxYear: Int)
                      (implicit user: MtdItUser[_], hc: HeaderCarrier): Future[Result] = {

    val taxYearTemp = TaxYear.makeTaxYearWithEndYear(taxYear)

    calculationService.getCalculationsFinalisationSummaryResponse(user.mtditid, taxYearTemp.formatAsShortYearRange, user.nino).flatMap {
      case successModel: TaxLiabilitySummaryDataSA302Model =>
        val viewModel = ProofOfYourIncomeCalculationViewModel(successModel.metadata.map(_.calculationType.name), user.userName,
          taxYearTemp.startYear.toString, taxYearTemp.endYear.toString, successModel.data, user.saUtr)
        createPDF(user, viewModel).map { pdf =>
          Ok(pdf)
            .as(MimeConstants.MIME_PDF)
            .withHeaders(CONTENT_DISPOSITION -> s"attachment; filename=proof-of-income-calculation-${taxYearTemp.endYear}.pdf")
        }
      case _: TaxLiabilitySummaryDataSA302Error => Future.successful(itvcErrorHandler.showInternalServerError())
    }
  }

  private def createPDF(user: MtdItUser[_], viewModel: ProofOfYourIncomeCalculationViewModel): Future[Array[Byte]] = {
    given messages: Messages = mcc.messagesApi.preferred(user)
    import implicits.ImplicitCurrencyFormatter.CurrencyFormatter

    val incomeReceived: Seq[(String, String)] = {
      Seq(("", messages("proof-of-your-income.calculation.table.total"))) ++
      viewModel.incomeReceivedRowData.map { case (msgKey, money, _) =>
        (messages(s"proof-of-your-income.calculation.table.$msgKey"), money.toCurrencyString)
      }
    }

    fopService.render(pdfTemplate(viewModel, incomeReceived, XSLScalaBridge(messages).getLang).body)
  }

  def savePOICalculationsAsPDF(taxYear: Int): Action[AnyContent] = authActions.asMTDIndividual().async {
    implicit user =>
      handlePDFRequest(itvcErrorHandler, taxYear)
  }
}
