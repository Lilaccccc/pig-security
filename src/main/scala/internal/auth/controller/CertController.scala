package org.security
package internal.auth.controller

import internal.auth.entity.Cert
import internal.auth.enums.CertType.Public
import internal.auth.utils.RouteOps.logicWithResult
import utils.result.Result
import utils.route.Controller

class CertController extends Controller {
  override val serverEndpointList = List(clientPem, resetPem)

  // /cert/pem/public
  // 通过客户端ID和客户端密钥获取公钥证书
  private def clientPem = this.endpoint.get
    .in("cert" / "pem" / "public")
    .out(jsonBody[Result[String]])
    .logicWithResult((clientId, _) => Cert.cert(Public, clientId))

  // /cert/pem/reset
  // 重新初始化证书
  private def resetPem = this.endpoint.get
    .in("cert" / "pem" / "reset")
    .out(jsonBody[Result[String]])
    .logicWithResult((clientId, _) => Cert.resetPem(clientId))
}
