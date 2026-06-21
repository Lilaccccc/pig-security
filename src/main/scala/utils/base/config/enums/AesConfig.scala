package org.security
package utils.base.config.enums

import utils.base.config
import utils.base.config.Config

enum AesConfig(val field: String) extends Config("aes") {
  private case SecretKey extends AesConfig("secretKey")
  private case Salt extends AesConfig("salt")
  private case Iterate extends AesConfig("iterate")
  private case KeyLength extends AesConfig("keyLength")
}

object AesConfig {
  def secretKey = config.get[String](SecretKey)
  def salt = config.get[String](Salt)
  def iterate = config.get[Int](Iterate)
  def keyLength = config.get[Int](KeyLength)
}

