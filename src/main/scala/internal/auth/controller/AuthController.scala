package org.security
package internal.auth.controller

import internal.auth.entity.auth.{AuthRequest, AuthResponse}
import internal.auth.service.AuthService
import internal.auth.utils.RouteOps.logicWithResult
import utils.result.Result
import utils.route.Controller

class AuthController extends Controller {
  override val serverEndpointList = List(signUp, signIn, refresh)

  // 注册
  // /auth/client/sign/up
  private def signUp = this.endpoint.post
    .in("auth" / "client" / "sign" / "up")
    .in(jsonBody[AuthRequest])
    .out(jsonBody[Result[AuthResponse]])
    .logicWithResult((clientId, request) => {
      request.verifyCaptcha(clientId)
      AuthService.signUp(clientId, request)
    })

  // 登录
  // /auth/client/sign/in
  private def signIn = this.endpoint.post
    .in("auth" / "client" / "sign" / "in")
    .in(jsonBody[AuthRequest])
    .out(jsonBody[Result[AuthResponse]])
    .logicWithResult((clientId, request) => {
      request.verifyCaptcha(clientId)
      AuthService.signIn(clientId, request)
    })

  // 刷新令牌
  // /auth/client/sign/refresh
  private def refresh = this.endpoint.post
    .in("auth" / "client" / "sign" / "refresh")
    .in(header[String]("refreshToken"))
    .out(jsonBody[Result[AuthResponse]])
    .logicWithResult((clientId, refreshToken) => AuthService.refreshToken(clientId, refreshToken))
}
