package org.security
package internal.auth.service

import internal.auth.errors.CaptchaException
import utils.base.ColoredLogger
import utils.captcha.instance as Kaptcha
import utils.redis.RedisOps

import sttp.model.Header

import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

object CaptchaService extends ColoredLogger {
  def headers: List[Header] = List(
    Header("Expires", "0"),
    Header("Pragma", "no-cache"),
    Header("Content-Type", "image/jpeg"),
    Header("Cache-Control", "no-store, no-cache, must-revalidate, post-check=0, pre-check=0")
  )

  def getCaptchaByteArray(clientId: Long, account: String): Array[Byte] = {
    val text       = getCaptchaText(clientId, account)
    val byteArrays = ByteArrayOutputStream()
    ImageIO.write(Kaptcha.createImage(text), "jpg", byteArrays)
    byteArrays.toByteArray
  }

  def getCaptchaText(clientId: Long, account: String): String = {
    val text = Kaptcha.createText
    RedisOps.set(cachyKey(clientId, account.trim), text, 5 * 60)
    text
  }

  private def cachyKey(clientId: Long, account: String) = s"captcha:$clientId:$account"

  def verify(clientId: Long, account: String, input: String): Unit =
    RedisOps.get[String](cachyKey(clientId, account.trim)) match
      case Some(captcha) if !input.equalsIgnoreCase(captcha) => throw CaptchaException()
      case None                                              => throw CaptchaException("验证码失效！")
      case _                                                 => RedisOps.delete(cachyKey(clientId, account))
}
