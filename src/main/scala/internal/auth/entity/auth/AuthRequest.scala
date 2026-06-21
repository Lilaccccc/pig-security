package org.security
package internal.auth.entity.auth

import internal.auth.enums.ClientType
import internal.auth.errors.SignException
import internal.auth.service.CaptchaService
import utils.redis.RedisOps

import io.circe.Codec
import sttp.tapir.Schema

final case class AuthRequest(
  account: String,
  password: String,
  captcha: Option[String],
  userId: Option[Long] = None,
  username: Option[String] = None,
  phone: Option[String] = None,
  email: Option[String] = None,
  clientType: Option[Int] = None
) derives Codec, Schema {
  if account.isBlank || account.length < 6 then throw SignException("账号不能小于六位！")
  if password.isBlank || password.length < 6 then throw SignException("密码不能小于六位！")

  def getClientType = ClientType.fromId(clientType.getOrElse(-1))
  
  def verifyCaptcha(clientId: Long): Unit = CaptchaService.verify(clientId, this.account, this.captcha.getOrElse(""))
}
