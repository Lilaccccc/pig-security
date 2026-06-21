package org.security
package utils.pem

import org.bouncycastle.jcajce.provider.asymmetric.ec.{BCECPrivateKey, BCECPublicKey}

import java.util.Base64

extension (key: BCECPublicKey | BCECPrivateKey) {
  def toPem: String = {
    val keyType = if key.isInstanceOf[BCECPublicKey] then "PUBLIC" else "PRIVATE"
    val base64  = Base64.getEncoder.encodeToString(key.getEncoded)
    // 使用固定宽度 64 换行
    val wrapped = base64.grouped(64).mkString("\n")
    s"-----BEGIN $keyType KEY-----\n$wrapped\n-----END $keyType KEY-----"
  }
}