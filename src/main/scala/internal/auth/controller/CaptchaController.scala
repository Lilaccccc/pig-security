package org.security
package internal.auth.controller

import internal.auth.entity.auth.AuthRequest
import internal.auth.service.{CaptchaService, ClientService}
import internal.auth.utils.RouteOps.logicWithResult
import utils.result.Result
import utils.result.StatusCode.Unauthorized
import utils.route.Controller

import scala.concurrent.Future
import scala.util.{Failure, Success, Try}

class CaptchaController extends Controller {

  override val serverEndpointList = List(getCaptchaImg, getCaptchaText)

  // /captcha/img
  private def getCaptchaImg = this.endpoint.post
    .in("captcha" / "img")
    .in(auth.bearer[String]())
    .in(jsonBody[AuthRequest])
    .out(headers and byteArrayBody)
    .serverLogic { (token, request) =>
      Try(ClientService.authClient(token)) match
        case Success(clientId) =>
          Future.successful(Right((CaptchaService.headers, CaptchaService.getCaptchaByteArray(clientId, request.account))))
        case Failure(_) => Future.successful(Left(Result.status(Unauthorized)))
    }

  // /captcha/text
  private def getCaptchaText = this.endpoint.post
    .in("captcha" / "text")
    .in(jsonBody[AuthRequest])
    .out(jsonBody[Result[String]])
    .logicWithResult((clientId, request) => CaptchaService.getCaptchaText(clientId, request.account))
}
