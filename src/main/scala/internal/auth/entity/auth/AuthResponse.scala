package org.security
package internal.auth.entity.auth

import io.circe.Codec
import sttp.tapir.Schema

final case class AuthResponse(
  accountId: Long,
  userId: Long,
  accessToken: String,
  refreshToken: String
) derives Codec, Schema