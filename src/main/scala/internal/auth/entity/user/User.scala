package org.security
package internal.auth.entity.user

import internal.auth.entity.Cert
import utils.base.ColoredLogger
import utils.db.*

import io.circe.Codec
import sqala.jdbc.JdbcTransactionContext
import sqala.metadata.{autoInc, table}
import sttp.tapir.Schema

import java.time.LocalDateTime

@table("user")
@entity("user")
final case class User(
  @id @autoInc id: Long,
  @colType("varchar(50)") name: Option[String],
  @colType("varchar(20)") phone: Option[String],
  @colType("varchar(254)") email: Option[String],
  @colName("created_at") createdAt: Option[LocalDateTime],
  @colName("updated_at") updatedAt: Option[LocalDateTime],
  @colName("deleted_at") deletedAt: Option[LocalDateTime]
) derives Codec, Schema

object User extends ColoredLogger {
  def apply(
    id: Option[Long] = None,
    name: Option[String] = None,
    phone: Option[String] = None,
    email: Option[String] = None
  ): User = User(
    id = id.getOrElse(-1L),
    name = name,
    phone = phone,
    email = email,
    createdAt = None,
    updatedAt = None,
    deletedAt = None
  )

  def insert(user: User)(using JdbcTransactionContext): Long = db
    .insertAndReturn(
      user.copy(
        createdAt = Some(LocalDateTime.now),
        updatedAt = Some(LocalDateTime.now),
        deletedAt = None
      )
    )
    .id

  def update(user: User): Unit = db.update(user.copy(updatedAt = Some(LocalDateTime.now)))

  def delete(userId: Long): Unit = {
    import sqala.static.dsl.{update as dslUpdate, *}
    val sql = dslUpdate[Cert]
      .set(u => u.updatedAt := LocalDateTime.now)
      .where(u => u.id == userId)
    db.execute(sql)
  }

  def queryOne(userId: Long): Option[User] = {
    import sqala.static.dsl.*
    val sql = query {
      from(User)
        .filter(u => u.id == userId && u.deletedAt.isNull)
        .sortBy(_.createdAt.desc)
        .take(1)
    }
    db.fetch(sql).headOption
  }
  
  def exists(userId: Long): Boolean = {
    import sqala.static.dsl.*
    val sql = query {
      from(User)
        .filter(u => u.id == userId && u.deletedAt.isNull)
        .sortBy(_.createdAt.desc)
        .take(1)
    }
    db.fetchExists(sql)
  }
}