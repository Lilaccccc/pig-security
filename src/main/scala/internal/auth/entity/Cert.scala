package org.security
package internal.auth.entity

import internal.auth.enums.CertType
import internal.auth.errors.CertException
import utils.base.ColoredLogger
import utils.base.config.enums.AuthConfig
import utils.db.*
import utils.pem.*
import utils.redis.RedisOps

import io.circe.Codec
import sqala.jdbc.JdbcTransactionContext
import sqala.metadata.{autoInc, table}
import sttp.tapir.Schema

import java.time.LocalDateTime

@table("certificate")
@entity("certificate")
final case class Cert(
  @id @autoInc id: Option[Long],
  @colName("client_id") clientId: Option[Long],
  @colName("cert_type")  @colType("int4") certType: Option[Int],
  context: Option[String],
  @colType("varchar(20)") name: Option[String],
  @colType("varchar(50)") memo: Option[String],
  @colName("created_at") createdAt: Option[LocalDateTime],
  @colName("updated_at") updatedAt: Option[LocalDateTime],
  @colName("deleted_at") deletedAt: Option[LocalDateTime]
) derives Codec, Schema

object Cert extends ColoredLogger {
  def cert(certType: CertType, clientId: Long): String = {
    val key = cacheKey(certType, clientId)
    RedisOps.get[String](key) match
      case Some(value) => value
      case None        =>
        queryContext(certType, clientId) match
          case Some(content) =>
            RedisOps.set(key, content, AuthConfig.clientExpiresIn)
            content
          case None => throw CertException()
  }

  private def cacheKey(certType: CertType, clientId: Long) = s"cert:${certType.id}:$clientId"

  private def queryContext(certType: CertType, clientId: Long): Option[String] = {
    import sqala.static.dsl.*
    val sql = query {
      from(Cert)
        .filter(c => c.clientId == clientId && c.certType == certType.id && !c.context.isNull && c.deletedAt.isNull)
        .map(c => c.context)
        .sortBy(_.createdAt.desc)
        .take(1)
    }
    db.fetchTo[String](sql).headOption
  }

  // 初始化证书
  def initPem(clientId: Long)(using JdbcTransactionContext): Unit = {
    val (publicKeyPem, privateKeyPem) = KeyGenerator.keyPem
    val batch                         = CertType.values
      .map(certType =>
        Cert(
          id = None,
          clientId = Some(clientId),
          certType = Some(certType.id),
          context = Some(if certType == CertType.Public then publicKeyPem else privateKeyPem),
          name = None,
          memo = None,
          createdAt = Some(LocalDateTime.now),
          updatedAt = Some(LocalDateTime.now),
          deletedAt = None
        )
      )
      .toList
    clearCache(clientId)
    db.insertBatch(batch)
  }

  // 重置证书
  def resetPem(clientId: Long): String = {
    val (publicKeyPem, privateKeyPem) = KeyGenerator.keyPem
    import sqala.static.dsl.*
    val querySql = query(from(Cert).filter(c => c.clientId == clientId && c.deletedAt.isNull))
    try
      db.executeTransaction {
        val map = db.fetch(querySql).map(c => (c.certType, c)).toMap
        CertType.values.foreach(certType =>
          val cert = map
            .getOrElse(
              Some(certType.id),
              Cert(
                id = None,
                clientId = Some(clientId),
                certType = Some(certType.id),
                context = None,
                name = None,
                memo = None,
                createdAt = Some(LocalDateTime.now),
                updatedAt = None,
                deletedAt = None
              )
            )
            .copy(
              context = Some(if certType == CertType.Public then publicKeyPem else privateKeyPem),
              updatedAt = Some(LocalDateTime.now)
            )
          if cert.id.isDefined then db.update(cert, skipNone = true) else db.insert(cert)
        )
      }
    catch
      case e =>
        error(e.getMessage)
        throw CertException("重置证书失败")
    clearCache(clientId)
    publicKeyPem
  }

  private def clearCache(clientId: Long) = {
    RedisOps.delete(cacheKey(CertType.Public, clientId))
    RedisOps.delete(cacheKey(CertType.Private, clientId))
  }

  def delete(clientId: Long)(using JdbcTransactionContext): Unit = {
    import sqala.static.dsl.{update as dslUpdate, *}
    val sql = dslUpdate[Cert]
      .set(c => c.deletedAt := LocalDateTime.now)
      .where(c => c.clientId == clientId)
    db.execute(sql)
    clearCache(clientId)
  }
}
