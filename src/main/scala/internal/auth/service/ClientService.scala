package org.security
package internal.auth.service

import internal.auth.entity.Cert
import internal.auth.entity.client.Client
import internal.auth.errors.{AuthException, CertException, ClientException}
import utils.base.ColoredLogger
import utils.base.config.enums.AuthConfig
import utils.base.idgenerator.IdGenerator
import utils.db.db
import utils.password.Aes
import utils.redis.RedisOps

import io.circe.Encoder

import scala.util.Try

object ClientService extends ColoredLogger {
  def create(client: Client): Long =
    try
      db.executeTransaction {
        val clientId = Client.insert(client)
        Cert.initPem(clientId)
        clientId
      }
    catch
      case e: Exception =>
        error(e.getMessage)
        throw CertException("初始化证书失败")

  def delete(clientId: Long): Long =
    try
      db.executeTransaction {
        Client.queryOne(clientId).map(c => {
          val id = Client.delete(c)
          Cert.delete(clientId)
          cleanToken(id)
          id
        })
      }.getOrElse(throw ClientException("不存在客户端，删除失败！"))
    catch
      case e: Exception =>
        error(e.getMessage)
        throw e

  def update(client: Client): Long =
    try
      db.executeTransaction {
        Client.queryOne(client.id).map { c =>
          val id = Client.update(client)
          Client.cleanCache(c.clientId, c.clientSecret)
          cleanToken(id)
          id
        }
      }.getOrElse(throw ClientException("不存在客户端，更新失败！"))
    catch
      case e: Exception =>
        error(e.getMessage)
        throw e

  def token(clientId: String, clientSecret: String): String = {
    if clientId.isBlank || clientSecret.isBlank then throw AuthException("客户端ID或密钥不能空白！")
    val id = Client.queryIdByClientIdAndSecret(clientId, clientSecret) match
      case Some(value) => value
      case None        => throw AuthException("不存在客户端！")

    val key = cacheKey(id)
    RedisOps
      .get[String](key)
      .filter(!_.isBlank)
      .getOrElse {
        val token = Aes.encrypt(s"$id::${IdGenerator.hex16Id(22)}")
        RedisOps.set[String](key, token, AuthConfig.clientExpiresIn)
        token
      }
  }

  private def cacheKey(clientId: Long): String = s"client:token:$clientId"

  private def cleanToken(clientId: Long): Unit = RedisOps.delete(cacheKey(clientId))

  // 验证客户端
  def authClient(token: String): Long = Try(Aes.decrypt(token.trim).split("::")(0).toLong).toOption
    .filter(clientId => RedisOps.exists(cacheKey(clientId)))
    .getOrElse(throw AuthException())
}
