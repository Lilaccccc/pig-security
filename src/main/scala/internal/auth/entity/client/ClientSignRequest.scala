package org.security
package internal.auth.entity.client

import io.circe.Codec
import sttp.tapir.Schema

final case class ClientSignRequest(clientId: String, clientSecret: String) derives Codec, Schema
