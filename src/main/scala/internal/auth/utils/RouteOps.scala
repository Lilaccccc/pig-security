package org.security
package internal.auth.utils

import internal.auth.enums.LoginType
import internal.auth.enums.LoginType.*
import internal.auth.errors.AuthException
import internal.auth.service.{AdminService, ClientService}
import utils.base.config.enums.AdminConfig
import utils.result.{ErrorResult, Result}
import utils.route.HttpService.ec

import sttp.tapir.server.ServerEndpoint
import sttp.tapir.{PublicEndpoint, auth}

import scala.concurrent.Future

object RouteOps {
  // 统一返回结构体包装
  extension [I, O](endpoint: PublicEndpoint[I, Unit, Result[O], Any]) {
    def logicWithResult(
      logic: (Long, I) => O,
      security: LoginType = Client
    ): ServerEndpoint[Any, Future] =
      endpoint
        .in(auth.bearer[String]())
        .serverLogicSuccess((input, token) =>
          Future(
            try {
              val clientId = security match
                case Client => ClientService.authClient(token)
                case Admin  => AdminService.authAdmin(token)
                case Null   => -1L
              Result(logic(clientId, input))
            } catch
              case e: ErrorResult => Result.errorWithCode(e.code, e.getMessage)
              case e: Exception   => Result.error(e.getMessage)
          )
        )
  }
}
