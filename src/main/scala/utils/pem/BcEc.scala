package org.security
package utils.pem

import org.bouncycastle.jcajce.provider.asymmetric.ec.{BCECPrivateKey, BCECPublicKey}

import java.security.*
import java.security.spec.{PKCS8EncodedKeySpec, X509EncodedKeySpec}
import java.util.Base64
import scala.quoted.*

inline def bcEcKey[T <: BCECPublicKey | BCECPrivateKey](inline pemStr: String): T = ${ toBcEcKeyImpl[T]('pemStr) }

private def toBcEcKeyImpl[T <: BCECPublicKey | BCECPrivateKey: Type](
  pemExpr: Expr[String]
)(using Quotes): Expr[T] = {
  import quotes.reflect.*
  // 在编译时获取类型信息
  val tpe = TypeRepr.of[T]
  if tpe <:< TypeRepr.of[BCECPublicKey] then
    // 生成代码 toPublicKey，然后断言为 Expr[T]
    '{ toPublicKey($pemExpr) }.asInstanceOf[Expr[T]]
  else '{ toPrivateKey($pemExpr) }.asInstanceOf[Expr[T]]
}

private def decode(pem: String, pemType: String): Array[Byte] = {
  // 去除 PEM 头尾和空白
  val base64Content = pem
    .replace(s"-----BEGIN $pemType KEY-----", "")
    .replace(s"-----END $pemType KEY-----", "")
    .replaceAll("\\s", "")
  // Base64 解码
  Base64.getDecoder.decode(base64Content)
}

private def toPublicKey(pem: String): BCECPublicKey = {
  val derBytes = decode(pem, "PUBLIC")
  // 创建 X.509 编码规范
  val keySpec = new X509EncodedKeySpec(derBytes)
  // 使用 KeyFactory 生成公钥
  KeyFactory
    .getInstance("EC", "BC")
    .generatePublic(keySpec)
    .asInstanceOf[BCECPublicKey]
}

private def toPrivateKey(pem: String): BCECPrivateKey = {
  val derBytes = decode(pem, "PRIVATE")
  // 创建 PKCS#8 编码规范
  val keySpec = new PKCS8EncodedKeySpec(derBytes)
  // 使用 KeyFactory 生成私钥
  KeyFactory
    .getInstance("EC", "BC")
    .generatePrivate(keySpec)
    .asInstanceOf[BCECPrivateKey]
}
