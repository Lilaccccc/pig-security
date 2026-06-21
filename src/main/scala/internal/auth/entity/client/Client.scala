package org.security
package internal.auth.entity.client

import internal.auth.enums.CallbackType
import utils.base.ColoredLogger
import utils.base.idgenerator.IdGenerator
import utils.db.*
import utils.redis.RedisOps

import io.circe.Codec
import sqala.jdbc.JdbcTransactionContext
import sqala.metadata.{autoInc, table}
import sttp.tapir.Schema

import java.time.LocalDateTime

@table("client")
@entity("client")
final case class Client(
  @id @autoInc id: Long,
  @colName("client_id") @colType("varchar(100)") clientId: Option[String],
  @colName("client_secret") @colType("varchar(200)") clientSecret: Option[String],
  @colType("varchar(50)") name: Option[String],
  @colName("redirect_url") @colType("varchar(100)") redirectUrl: Option[String],
  @colName("sign_in_url") @colType("varchar(100)") signInUrl: Option[String],
  @colName("sign_up_url") @colType("varchar(100)") signUpUrl: Option[String],
  @colName("created_at") createdAt: Option[LocalDateTime],
  @colName("updated_at") updatedAt: Option[LocalDateTime],
  @colName("deleted_at") deletedAt: Option[LocalDateTime]
) derives Codec, Schema

object Client extends ColoredLogger {
  def apply(
    id: Long = 0L,
    name: Option[String] = None,
    redirectUrl: Option[String] = None,
    signInUrl: Option[String] = None,
    signUpUrl: Option[String] = None,
    clientId: Option[String] = None,
    clientSecret: Option[String] = None
  ): Client = Client(
    id = id,
    clientId = clientId,
    clientSecret = clientSecret,
    name = name,
    redirectUrl = redirectUrl,
    signInUrl = signInUrl,
    signUpUrl = signUpUrl,
    createdAt = None,
    updatedAt = None,
    deletedAt = None
  )

  def insert(client: Client)(using JdbcTransactionContext): Long = {
    val copy = client.copy(
      id = 0L,
      clientId = Some(IdGenerator.hex16Id(20)),
      clientSecret = Some(IdGenerator.hex16Id(40)),
      createdAt = Some(LocalDateTime.now),
      updatedAt = Some(LocalDateTime.now),
      deletedAt = None
    )
    db.insertAndReturn(copy).id
  }

  def queryOne(id: Long): Option[Client] = {
    import sqala.static.dsl.*
    val sql = query {
      from(Client)
        .filter(c => c.id == id && c.deletedAt.isNull)
        .sortBy(_.createdAt.desc)
        .take(1)
    }
    db.fetch(sql).headOption
  }

  def queryUrlByIdAndCallbackType(id: Long, callbackType: CallbackType): Option[String] = {
    import sqala.static.dsl.*
    val sql = query {
      from(Client)
        .filter(c => c.id == id && c.deletedAt.isNull)
        .map(c => if callbackType == CallbackType.SignIn then c.signInUrl else c.signUpUrl)
        .sortBy(_.createdAt.desc)
        .take(1)
    }
    db.fetchTo[String](sql).headOption
  }

  def queryIdByClientIdAndSecret(clientId: String, clientSecret: String): Option[Long] =
    RedisOps.get[Long](cacheKey(clientId, clientSecret)) match
      case Some(id) => Some(id)
      case None     =>
        import sqala.static.dsl.*
        val sql = query {
          from(Client)
            .filter(c => c.clientId == clientId && c.clientSecret == clientSecret && c.deletedAt.isNull)
            .map(c => c.id)
            .sortBy(_.createdAt.desc)
            .take(1)
        }
        db.fetchTo[Long](sql).headOption match
          case Some(id) =>
            RedisOps.set[Long](cacheKey(clientId, clientSecret), id, 7 * 24 * 3600)
            Some(id)
          case None => None

  private def cacheKey(clientId: String, clientSecret: String) = s"client:$clientId:$clientSecret"

  def update(client: Client)(using JdbcTransactionContext): Long = {
    db.update(client.copy(updatedAt = Some(LocalDateTime.now)), skipNone = true)
    client.id
  }

  def delete(client: Client)(using JdbcTransactionContext): Long = {
    db.update(client.copy(deletedAt = Some(LocalDateTime.now)), skipNone = true)
    cleanCache(client.clientId, client.clientSecret)
    client.id
  }

  def cleanCache(clientId: Option[String], clientSecret: Option[String]): Unit =
    if clientId.isDefined && clientSecret.isDefined then RedisOps.delete(cacheKey(clientId.get, clientSecret.get))
}
