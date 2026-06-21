package org.security
package utils.base.config.enums

import utils.base.config
import utils.base.config.Config

enum AuthConfig(val field: String) extends Config("auth") {
  private case Issuer  extends AuthConfig("issuer")
  private case AccessExpiresIn  extends AuthConfig("access.expiresIn")
  private case RefreshExpiresIn extends AuthConfig("refresh.expiresIn")
  private case ClientExpiresIn extends AuthConfig("client.expiresIn")
}

object AuthConfig {
  lazy val issuer = config.get[String](Issuer)
  lazy val accessExpiresIn = config.get[Int](AccessExpiresIn)
  lazy val refreshExpiresIn = config.get[Int](RefreshExpiresIn)
  lazy val clientExpiresIn = config.get[Int](ClientExpiresIn)
}