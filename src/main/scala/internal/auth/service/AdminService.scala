package org.security
package internal.auth.service

import internal.auth.errors.AuthException
import utils.base.ColoredLogger
import utils.base.config.enums.{AdminConfig, AuthConfig}
import utils.base.idgenerator.IdGenerator
import utils.password.Aes
import utils.redis.RedisOps

import scala.util.Try

object AdminService extends ColoredLogger {
  def authAdmin(token: String): Long = {
    Try(Aes.decrypt(token.trim).split("::")(0).equals(AdminConfig.username)).toOption
      .filter(b => b && RedisOps.exists(cacheKey))
      .getOrElse(throw AuthException())
    0L
  }

  def token(username: String, password: String): String = {
    if username.isBlank || password.isBlank then throw AuthException("用户名或密码不能空白！")
    if !username.equals(AdminConfig.username) || !password.equals(AdminConfig.password) then throw AuthException()

    val key = cacheKey
    RedisOps
      .get[String](key)
      .filter(!_.isBlank)
      .getOrElse {
        val token = Aes.encrypt(s"${AdminConfig.username}::${IdGenerator.hex16Id(28)}")
        RedisOps.set[String](key, token, AuthConfig.clientExpiresIn)
        token
      }
  }

  def cacheKey = "admin:token"
}
