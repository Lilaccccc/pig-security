package org.security
package internal.auth.service

import internal.auth.entity.CallbackLog
import internal.auth.entity.auth.AuthResponse
import internal.auth.entity.client.Client
import internal.auth.enums.CallbackType
import utils.base.{ColoredLogger, HttpClient, json}
import utils.route.HttpService.ec
import utils.thread.Task

import scala.concurrent.Future

object CallbackService extends ColoredLogger {
  def sign(clientId: Long, callbackType: CallbackType, response: AuthResponse): Future[Unit] = Task.execute { traceId =>
    Client
      .queryUrlByIdAndCallbackType(clientId, callbackType)
      .map: url =>
        HttpClient
          .sendPostRequest[AuthResponse, None.type](url, Some(response))
          .map: _ =>
            CallbackLog.insert(
              CallbackLog(None, traceId, callbackType.id, callbackType.name, url, response.json, true, Some(""), None)
            )
          .recover { case exception =>
            val errMsg = exception.getMessage
            error(errMsg)
            CallbackLog.insert(
              CallbackLog(None, traceId, callbackType.id, callbackType.name, url, response.json, false, Some(errMsg), None)
            )
          }
  }
}
