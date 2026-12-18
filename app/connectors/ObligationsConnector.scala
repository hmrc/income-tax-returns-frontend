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

import auth.MtdItUser
import config.FrontendAppConfig
import models.obligations.{ObligationsErrorModel, ObligationsModel, ObligationsResponseModel}
import services.AuditingService
import play.api.Logging
import play.api.http.Status
import play.api.http.Status.{BAD_GATEWAY, FORBIDDEN, NOT_FOUND, OK, SERVICE_UNAVAILABLE}
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{HeaderCarrier, HttpResponse, StringContextOps}

import java.time.LocalDate
import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ObligationsConnector @Inject()(val http: HttpClientV2,
                                     val auditingService: AuditingService,
                                     val appConfig: FrontendAppConfig
                                    )(implicit val ec: ExecutionContext) extends RawResponseReads with Logging {

  def getAllObligationsDateRangeUrl(fromDate: LocalDate, toDate: LocalDate, nino: String): String = {
    s"${appConfig.incomeTaxObligationsService}/income-tax-obligations/$nino/obligations/from/$fromDate/to/$toDate"
  }

  def isErrorLevelStatus(status: Int): Boolean =
    status >= 500 && (status != SERVICE_UNAVAILABLE && status != BAD_GATEWAY)

  def getAllObligationsDateRange(fromDate: LocalDate, toDate: LocalDate)
                                (implicit headerCarrier: HeaderCarrier, mtdUser: MtdItUser[_]): Future[ObligationsResponseModel] = {

    val url = getAllObligationsDateRangeUrl(fromDate, toDate, mtdUser.nino)
    logger.debug(s"[getAllObligationsDateRange] GET $url")

    http.get(url"$url").execute[HttpResponse] map { response =>
      response.status match {
        case OK =>
          logger.debug(s"[getAllObligationsDateRange] Status: ${response.status}, json: ${response.json}")
          response.json.validate[ObligationsModel].fold(
            invalid => {
              logger.error(s"[getAllObligationsDateRange] Json Validation Error: $invalid")
              ObligationsErrorModel(Status.INTERNAL_SERVER_ERROR, "Json Validation Error. Parsing Next Updates Data Response")
            },
            valid => {
              valid.obligations.foreach { data =>
                auditingService.sendViewObligationsResponseAuditEvent(data.identification, data.obligations)
              }
              valid
            }
          )
        case NOT_FOUND | FORBIDDEN =>
          logger.warn(s"[getAllObligationsDateRange] Status: ${response.status}, body: ${response.body}")
          ObligationsModel(Seq.empty)
        case status =>
          if (isErrorLevelStatus(status)) {
            logger.error(s"[getAllObligationsDateRange] Status: ${response.status}, body: ${response.body}")
          } else {
            logger.warn(s"[getAllObligationsDateRange] Status: ${response.status}, body: ${response.body}")
          }
          ObligationsErrorModel(response.status, response.body)
      }
    } recover {
      case ex =>
        logger.error(s"[getAllObligationsDateRange] Unexpected failure, ${ex.getMessage}", ex)
        ObligationsErrorModel(Status.INTERNAL_SERVER_ERROR, s"Unexpected failure, ${ex.getMessage}")
    }

  }

}