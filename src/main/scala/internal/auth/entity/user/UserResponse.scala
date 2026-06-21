package org.security
package internal.auth.entity.user

import io.circe.Codec
import sttp.tapir.Schema

final case class UserResponse(
  id: Long,
  name: Option[String],
  phone: Option[String],
  email: Option[String]
) derives Codec, Schema
