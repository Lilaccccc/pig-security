package org.security
package utils.captcha

import com.google.code.kaptcha.impl.DefaultKaptcha
import com.google.code.kaptcha.util.Config as KaptchaConfig

import java.util.Properties

lazy val instance = {
  val properties = Properties()
  properties.setProperty("kaptcha.textproducer.char.string", "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789")
  properties.setProperty("kaptcha.image.width", "125")
  properties.setProperty("kaptcha.image.height", "45")
  val kaptcha = DefaultKaptcha()
  kaptcha.setConfig(KaptchaConfig(properties))
  kaptcha
}
