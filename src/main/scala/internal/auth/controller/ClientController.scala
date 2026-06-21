package org.security
package internal.auth.controller

import internal.auth.entity.client.{Client, ClientRequest, ClientSignRequest, ClientSignResponse}
import internal.auth.enums.LoginType.*
import internal.auth.errors.AuthException
import internal.auth.service.ClientService
import internal.auth.utils.RouteOps.logicWithResult
import utils.result.Result
import utils.route.Controller

import io.scalaland.chimney.dsl.transformInto

import scala.concurrent.Future
import scala.util.{Failure, Success, Try}

class ClientController extends Controller {
  override val serverEndpointList = List(signIn, create, delete, update, queryOne)

  // /client/sign/in
  private def signIn = this.endpoint.post
    .in("client" / "sign" / "in")
    .in(jsonBody[ClientSignRequest])
    .out(jsonBody[Result[String]])
    .serverLogicSuccess { request =>
      val response = Try(ClientService.token(request.clientId.trim, request.clientSecret.trim)) match
        case Success(value)            => Result[String](value)
        case Failure(e: AuthException) =>
          error(e.getMessage)
          Result.errorWithCode(e.code, e.message)
        case Failure(e) =>
          error(e.getMessage)
          Result.error("验证失败！")
      Future.successful(response)
    }

  // /client/create
  private def create = this.endpoint.post
    .in("client" / "create")
    .in(jsonBody[ClientRequest])
    .out(jsonBody[Result[Long]])
    .logicWithResult((_, request) => ClientService.create(request.toClient), Admin)

  // /client/delete?id=
  private def delete = this.endpoint.delete
    .in("client" / "delete")
    .in(query[Long]("id"))
    .out(jsonBody[Result[Long]])
    .logicWithResult((_, id) => ClientService.delete(id), Admin)

  // /client/update
  private def update = this.endpoint.put
    .in("client" / "update")
    .in(jsonBody[ClientRequest])
    .out(jsonBody[Result[Long]])
    .logicWithResult((_, request) => ClientService.update(request.toClient), Admin)

  // /client/query?id=
  private def queryOne = this.endpoint.get
    .in("client" / "query")
    .in(query[Long]("id"))
    .out(jsonBody[Result[Option[ClientSignResponse]]])
    .logicWithResult((_, id) => Client.queryOne(id).transformInto[Option[ClientSignResponse]], Admin)
}
