package org.security
package utils.base.config.enums

import utils.base.config
import utils.base.config.Config

enum AdminConfig(val field: String) extends Config("admin") {
  private case Username     extends AdminConfig("username")
  private case Password extends AdminConfig("password")
}

object AdminConfig {
  lazy val username     = config.get[String](Username)
  lazy val password = config.get[String](Password)
}