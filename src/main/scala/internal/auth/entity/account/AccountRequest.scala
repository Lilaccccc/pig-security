package org.security
package internal.auth.entity.account

import io.circe.Codec
import sttp.tapir.Schema

final case class AccountRequest(
  id: Option[Long] = None,
  userId: Long,
  clientId: Long,
  account: String,
  password: String
) derives Codec, Schema {
  def toAccount: Account = Account.apply(Some(userId), Some(clientId), Some(account), Some(password))
}
