package org.security
package internal.auth.entity

import utils.base.ColoredLogger
import utils.db.*

import io.circe.Codec
import sqala.metadata.{autoInc, column, table}
import sttp.tapir.Schema

import java.time.LocalDateTime

@entity("callback_log")
@table("callback_log")
final case class CallbackLog(
  @id @autoInc id: Option[Long],
  @colName("trace_id") traceId: Long,
  @colName("callback_type") callbackType: Int,
  @colType("varchar(100)") name: String,
  @colName("request_url") @colType("varchar(512)") @column("request_url") url: String,
  @colName("request_body") @colType("json") @column("request_body") body: String,
  result: Boolean,
  msg: Option[String],
  @colName("created_at") createdAt: Option[LocalDateTime]
) derives Codec, Schema

object CallbackLog extends ColoredLogger {
  def insert(log: CallbackLog): Unit = db.insert(log.copy(createdAt = Some(LocalDateTime.now)))
}
