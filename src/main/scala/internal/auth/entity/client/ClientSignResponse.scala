package org.security
package internal.auth.entity.client

import io.circe.Codec
import sttp.tapir.Schema

final case class ClientSignResponse(
  id: Long,
  clientId: Option[String],
  clientSecret: Option[String],
  name: Option[String],
  redirectUrl: Option[String],
  signInUrl: Option[String],
  signUpUrl: Option[String]
) derives Codec, Schema
