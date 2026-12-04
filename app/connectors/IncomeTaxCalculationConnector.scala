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

package connectors

import config.FrontendAppConfig
import enums.TaxYearSummary.CalculationRecord
import models.liabilitycalculation.sa302.{TaxLiabilitySummaryDataSA302Error, TaxLiabilitySummaryDataSA302Model, TaxLiabilitySummaryDataSA302ResponseModel}
import models.liabilitycalculation.{LiabilityCalculationError, LiabilityCalculationResponse, LiabilityCalculationResponseModel, TaxYearOverview}
import play.api.Logging
import play.api.http.Status.*
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{HeaderCarrier, HttpResponse, StringContextOps, UpstreamErrorResponse}

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class IncomeTaxCalculationConnector @Inject()(http: HttpClientV2, config: FrontendAppConfig) extends RawResponseReads with Logging {

  val baseUrl: String = config.incomeTaxCalculationService

  def getCalculationResponseUrl(nino: String): String = s"$baseUrl/income-tax-calculation/income-tax/nino/$nino/calculation-details"

  def getCalculationResponseByCalcIdUrl(nino: String, calcId: String): String =
    s"$baseUrl/income-tax-calculation/income-tax/nino/$nino/calc-id/$calcId/calculation-details"

  def getCalculationsFinalisationSummaryUrl(taxYear: String, taxableEntityId: String) =
    s"$baseUrl/income-tax-calculation/calculations-finalisation-summary/taxYear/$taxYear/taxableEntityId/$taxableEntityId"

  def isErrorLevelStatus(status: Int): Boolean =
    status >= 500 && (status != SERVICE_UNAVAILABLE && status != BAD_GATEWAY)

  def getCalculationResponse(
                              mtditid: String,
                              nino: String,
                              taxYear: String,
                              calculationRecord: Option[CalculationRecord]
                            )(implicit headerCarrier: HeaderCarrier, ec: ExecutionContext): Future[LiabilityCalculationResponseModel] = {

    val queryParams = Map("taxYear" -> taxYear) ++ calculationRecord.map("calculationRecord" -> _)
    val url = url"${getCalculationResponseUrl(nino)}?$queryParams"

    http.get(url)
      .setHeader("mtditid" -> mtditid)
      .execute[HttpResponse] map { response =>
      response.status match {
        case OK =>
          response.json.validate[LiabilityCalculationResponse].fold(
            invalid => {
              logger.error(
                s"[getCalculationResponse] Json validation error parsing calculation response, error $invalid")
              LiabilityCalculationError(INTERNAL_SERVER_ERROR, "Json validation error parsing calculation response")
            },
            valid => valid
          )
        case status =>
          if (isErrorLevelStatus(status)) {
            logger.error(s"[getCalculationResponse] Response status: ${response.status}, body: ${response.body}")
          } else {
            logger.warn(s"[getCalculationResponse] Response status: ${response.status}, body: ${response.body}")
          }
          LiabilityCalculationError(response.status, response.body)
      }
    }
  }

  def getCalculationResponseByCalcId(mtditid: String, nino: String, calcId: String, taxYear: Int)
                                    (implicit headerCarrier: HeaderCarrier,
                                     ec: ExecutionContext): Future[LiabilityCalculationResponseModel] = {

    http.get(url"${getCalculationResponseByCalcIdUrl(nino, calcId)}?taxYear=${taxYear.toString}")
      .setHeader("mtditid" -> mtditid)
      .execute[HttpResponse] map { response =>
      response.status match {
        case OK =>
          response.json.validate[LiabilityCalculationResponse].fold(
            invalid => {
              logger.error(
                s"[getCalculationResponseByCalcId] Json validation error parsing calculation response, error $invalid")
              LiabilityCalculationError(INTERNAL_SERVER_ERROR, "Json validation error parsing calculation response")
            },
            valid => valid
          )
        case status =>
          if (isErrorLevelStatus(status)) {
            logger.error(
              s"[getCalculationResponseByCalcId] Response status: ${response.status}, body: ${response.body}")
          } else {
            logger.warn(
              s"[getCalculationResponseByCalcId] Response status: ${response.status}, body: ${response.body}")
          }
          LiabilityCalculationError(response.status, response.body)
      }
    }
  }

  def getCalculationsFinalisationSummaryResponse(mtditid: String, taxYear: String, taxableEntityId: String)
                                                (implicit headerCarrier: HeaderCarrier,
                                                 ec: ExecutionContext): Future[TaxLiabilitySummaryDataSA302ResponseModel] = {

    http.get(url"${getCalculationsFinalisationSummaryUrl(taxYear, taxableEntityId)}")
      .setHeader("mtditid" -> mtditid)
      .execute[HttpResponse] map { response =>
      response.status match {
        case OK => response.json.validate[TaxLiabilitySummaryDataSA302Model].fold(
          invalid => {
            logger.error(s"[getCalculationsFinalisationSummaryResponse] Json validation error parsing calculation response, error $invalid")
            TaxLiabilitySummaryDataSA302Error(INTERNAL_SERVER_ERROR, "Json validation error parsing calculation response")
          },
          valid => valid
        )
        case status => 
          if(isErrorLevelStatus(status)) {
            logger.warn(s"[getCalculationsFinalisationSummaryResponse] - Downstream Timeout Error Response: $response")
            TaxLiabilitySummaryDataSA302Error(status, "Downstream Timeout Error Response")
          }else {
            logger.error(s"[getCalculationsFinalisationSummaryResponse] - Error Response: $response")
            TaxLiabilitySummaryDataSA302Error(status, response.body)
          }
      }
    }
  }

  def getTaxYearOverview(mtditid: String, nino: String, taxYear: String)
                        (implicit headerCarrier: HeaderCarrier, ec: ExecutionContext): Future[TaxYearOverview] = {
    val url = url"$baseUrl/income-tax-calculation/tax-year-overviews/$nino/$taxYear"

    println(s"getTaxYearOverview url: $url")

    http.get(url)
      .setHeader("mtditid" -> mtditid)
      .execute[HttpResponse] map { response =>
      println(s"getTaxYearOverview response: $response")
      response.status match {
        case OK => response.json.as[TaxYearOverview]
        case status => throw UpstreamErrorResponse(s"Unexpected status $status from $url", status)
      }
    }
  }
}