package org.security
package internal.auth.controller

import internal.auth.errors.AuthException
import internal.auth.service.AdminService
import utils.result.Result
import utils.route.Controller

import sttp.tapir.model.UsernamePassword

import scala.concurrent.Future
import scala.util.{Failure, Success, Try}

class AdminController extends Controller {

  override val serverEndpointList = List(signIn)

  // /admin/sign/in
  private def signIn = this.endpoint.post
    .in("admin" / "sign" / "in")
    .in(auth.basic[UsernamePassword]())
    .out(jsonBody[Result[String]])
    .serverLogicSuccess { request =>
      val response = Try(AdminService.token(request.username.trim, request.password.getOrElse("").trim)) match
        case Success(value)            => Result[String](value)
        case Failure(e: AuthException) =>
          error(e.getMessage)
          Result.errorWithCode(e.code, e.message)
        case Failure(e) =>
          error(e.getMessage)
          Result.error("验证失败！")
      Future.successful(response)
    }
}
