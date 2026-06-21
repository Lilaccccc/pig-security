package org.security
package utils.password

import utils.base.config.enums.AesConfig

import java.util.Base64
import javax.crypto.spec.{PBEKeySpec, SecretKeySpec}
import javax.crypto.{Cipher, SecretKeyFactory}

object Aes {
  private lazy val key = {
    val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
    val spec    = PBEKeySpec(
      AesConfig.secretKey.toCharArray,
      AesConfig.salt.getBytes("UTF-8"),
      AesConfig.iterate,
      AesConfig.keyLength * 8
    )
    SecretKeySpec(factory.generateSecret(spec).getEncoded, "AES")
  }

  private lazy val decryptCipher = {
    val cipher = Cipher.getInstance("AES")
    cipher.init(Cipher.DECRYPT_MODE, key)
    cipher
  }

  private lazy val encryptCipher = {
    val cipher = Cipher.getInstance("AES")
    cipher.init(Cipher.ENCRYPT_MODE, key)
    cipher
  }

  // 判断输入密码与数据库密码是否相等
  def check(input: String, password: String): Boolean = input.equals(decrypt(password))

  // 解密
  def decrypt(encryptedPassword: String): String =
    String(decryptCipher.doFinal(Base64.getDecoder.decode(encryptedPassword)), "UTF-8")

  // 加密
  def encrypt(password: String): String =
    Base64.getEncoder.encodeToString(encryptCipher.doFinal(password.getBytes("UTF-8")))
}
