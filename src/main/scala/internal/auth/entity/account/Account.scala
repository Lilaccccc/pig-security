package org.security
package internal.auth.entity.account

import utils.base.ColoredLogger
import utils.base.config.enums.AuthConfig
import utils.db.*
import utils.password.Aes
import utils.redis.RedisOps

import io.circe.Codec
import io.scalaland.chimney.dsl.*
import sqala.jdbc.JdbcTransactionContext
import sqala.metadata.*
import sttp.tapir.Schema

import java.time.LocalDateTime

// 账号表
@table("account")
@entity("account")
final case class Account(
  @id @autoInc id: Long,
  @colName("user_id") userId: Option[Long],
  @colName("client_id") clientId: Option[Long],
  account: Option[String],
  password: Option[String],
  @colName("refresh_token") refreshToken: Option[String],
  @colName("created_at") createdAt: Option[LocalDateTime],
  @colName("updated_at") updatedAt: Option[LocalDateTime],
  @colName("deleted_at") deletedAt: Option[LocalDateTime]
) derives Codec, Schema

object Account extends ColoredLogger {
  def apply(
    userId: Option[Long] = None,
    clientId: Option[Long] = None,
    account: Option[String] = None,
    password: Option[String] = None,
    refreshToken: Option[String] = None
  ): Account = Account(
    id = 0L,
    userId = userId,
    clientId = clientId,
    account = account,
    password = password,
    refreshToken = refreshToken,
    createdAt = None,
    updatedAt = None,
    deletedAt = None
  )

  def exists(accountId: Long): Boolean = {
    import sqala.static.dsl.*
    val sql = query {
      from(Account)
        .filter(a => a.id == accountId && a.deletedAt.isNull)
        .sortBy(_.createdAt.desc)
        .take(1)
    }
    db.fetchExists(sql)
  }

  def existsByAccount(account: String): Boolean = {
    import sqala.static.dsl.*
    val sql = query {
      from(Account)
        .filter(a => a.account == account && a.deletedAt.isNull)
        .sortBy(_.createdAt.desc)
        .take(1)
    }
    db.fetchExists(sql)
  }

  def queryRefreshToken(accountId: Long): Option[String] =
    RedisOps.get[String](refreshTokenCacheKey(accountId)) match
      case Some(value) => Some(value)
      case None        =>
        import sqala.static.dsl.*
        val sql = query {
          from(Account)
            .filter(a => a.id == accountId && !a.refreshToken.isNull && a.deletedAt.isNull)
            .map(a => a.refreshToken)
            .sortBy(_.createdAt.desc)
            .take(1)
        }
        db.fetchTo[String](sql).headOption

  def syncRefreshToken(accountId: Long, refreshToken: String): Unit = {
    import sqala.static.dsl.{update as dslUpdate, *}
    val sql = dslUpdate[Account]
      .set(u => u.refreshToken := refreshToken)
      .set(u => u.updatedAt := LocalDateTime.now)
      .where(_.id == accountId)
    db.execute(sql)
    RedisOps.set[String](refreshTokenCacheKey(accountId), refreshToken, AuthConfig.refreshExpiresIn)
  }

  private def refreshTokenCacheKey(accountId: Long): String = s"account:refresh:$accountId"

  def insert(account: Account)(using JdbcTransactionContext): Long = db
    .insertAndReturn(
      account.copy(
        password = Some(Aes.encrypt(account.password.get.trim)),
        createdAt = Some(LocalDateTime.now),
        updatedAt = Some(LocalDateTime.now),
        deletedAt = None
      )
    )
    .id

  def update(account: Account): Unit = db.update(account.copy(updatedAt = Some(LocalDateTime.now)))

  def delete(account: Account): Unit = db.update(account.copy(deletedAt = Some(LocalDateTime.now)))

  def queryAccount(account: String): Option[Account] = {
    import sqala.static.dsl.*
    val sql = query {
      from(Account)
        .filter(a => a.account == account && a.deletedAt.isNull)
        .map(a => (id = a.id, userId = a.userId, clientId = a.clientId, account = a.account, password = a.password))
        .sortBy(_.createdAt.desc)
        .take(1)
    }
    db.fetch(sql).map(a => a.into[Account]
      .withFieldComputed(_.refreshToken, _ => None)
      .withFieldComputed(_.createdAt, _ => None)
      .withFieldComputed(_.updatedAt, _ => None)
      .withFieldComputed(_.deletedAt, _ => None)
      .transform
    ).headOption
  }

  def queryUserId(accountId: Long): Option[Long] = {
    import sqala.static.dsl.*
    val sql = query {
      from(Account)
        .filter(a => a.id == accountId && a.deletedAt.isNull)
        .map(a => a.userId)
        .sortBy(_.createdAt.desc)
        .take(1)
    }
    db.fetchTo[Long](sql).headOption
  }
}
