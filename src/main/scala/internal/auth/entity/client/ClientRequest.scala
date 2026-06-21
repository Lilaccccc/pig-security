package org.security
package internal.auth.entity.client

import internal.auth.errors.ClientException

import io.circe.Codec
import sttp.tapir.Schema

final case class ClientRequest(
  id: Option[Long] = None,
  name: String,
  redirectUrl: String,
  signInUrl: String,
  signUpUrl: String,
  clientId: Option[String] = None,
  clientSecret: Option[String] = None
) derives Codec, Schema {
  clientId.foreach(clientId => if clientId.isBlank || clientId.length < 20 then throw ClientException("客户端ID长度不能少于20字符！"))
  clientSecret.foreach(clientSecret =>
    if clientSecret.isBlank || clientSecret.length < 40 then throw ClientException("客户端密钥长度不能少于40字符！")
  )

  def toClient = Client.apply(
    id.getOrElse(0L),
    Some(name),
    Some(redirectUrl),
    Some(signInUrl),
    Some(signUpUrl),
    clientId,
    clientSecret
  )
}
