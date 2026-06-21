package org.security
package internal.auth.service

import internal.auth.entity.Cert
import internal.auth.entity.account.Account
import internal.auth.enums.CertType.*
import internal.auth.enums.ClientType
import utils.base.config.enums.AuthConfig
import utils.base.idgenerator.IdGenerator
import utils.pem.bcEcKey

import org.bouncycastle.jcajce.provider.asymmetric.ec.{BCECPrivateKey, BCECPublicKey}
import pdi.jwt.*

import java.time.Clock

object JwtService {
  // 创建令牌
  def token(
    privateKey: BCECPrivateKey,
    clientId: Long,
    accountId: Long,
    clientType: ClientType,
    isRefresh: Boolean
  ): String =
    Jwt.encode(
      JwtClaim(s"""{"clientId": $clientId, "accountId": $accountId}""")
        .by(AuthConfig.issuer)
        .to(clientType.name)
        .withId(IdGenerator.snowId.toString)
        .about(if !isRefresh then "access" else "refresh")
        .expiresIn(if !isRefresh then AuthConfig.accessExpiresIn else AuthConfig.refreshExpiresIn)
        .issuedNow
        .startsNow,
      privateKey,
      JwtAlgorithm.ES512
    )

  // 解码刷新令牌
  def decodeRefreshToken(publicKey: BCECPublicKey, refreshToken: String): Option[(clientId: Long, accountId: Long, clientType: ClientType)] =
    this.decodeToken(publicKey, refreshToken) match
      case Some(claim) if claim.expiration.isDefined && beforeNow(claim.expiration.get) =>
        claim.content match
          case s"""{"aud":$clientName,"clientId": $clientId, "accountId": $accountId}""" =>
            Some((clientId = clientId.toLong, accountId = accountId.toLong, clientType = ClientType.fromName(clientName)))
          case _ => None
      case _ => None

  // 解码 Token
  private def decodeToken(publicKey: BCECPublicKey, token: String): Option[JwtClaim] =
    Jwt.decode(token, publicKey, Seq(JwtAlgorithm.ES512), JwtOptions.DEFAULT).toOption

  private def beforeNow(targetSeconds: Long): Boolean = JwtTime.nowSeconds < targetSeconds

  private given Clock = Clock.systemDefaultZone
}
