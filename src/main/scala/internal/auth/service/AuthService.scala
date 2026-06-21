package org.security
package internal.auth.service

import internal.auth.entity.Cert
import internal.auth.entity.account.Account
import internal.auth.entity.auth.{AuthRequest, AuthResponse}
import internal.auth.entity.user.User
import internal.auth.enums.CallbackType.*
import internal.auth.enums.CertType.*
import internal.auth.enums.ClientType
import internal.auth.errors.{AuthException, SignException}
import internal.auth.service.JwtService.token
import utils.base.ColoredLogger
import utils.db.db
import utils.password.Aes
import utils.pem.bcEcKey

import org.bouncycastle.jcajce.provider.asymmetric.ec.{BCECPrivateKey, BCECPublicKey}

object AuthService extends ColoredLogger {
  // 注册
  def signUp(clientId: Long, request: AuthRequest): AuthResponse =
    val account = request.account.trim
    try
      db.executeTransaction {
        if Account.existsByAccount(account) then throw SignException(s"账号 $account 已被注册！")
        val userId = if request.userId.isDefined && User.exists(request.userId.get) then request.userId.get
        else
          User.insert(
            User.apply(
              name = request.username.map(_.trim),
              phone = request.phone.map(_.trim),
              email = request.email.map(_.trim)
            )
          )
        val accountId = Account.insert(
          Account.apply(
            userId = Some(userId),
            clientId = Some(clientId),
            account = Some(account),
            password = Some(request.password.trim),
            refreshToken = None
          )
        )
        val (accessToken, refreshToken) = createToken(clientId, accountId, request.getClientType)
        val response                    = AuthResponse(accountId, userId, accessToken, refreshToken)
        CallbackService.sign(clientId, SignUp, response)
        response
      }
    catch
      case e =>
        error(e.getMessage)
        throw e

  // 登录
  def signIn(clientId: Long, request: AuthRequest): AuthResponse =
    // 获取账号
    Account.queryAccount(request.account.trim) match
      case Some(account) =>
        if !Aes.check(request.password.trim, account.password.get) then throw SignException()
        val userId                      = account.userId.get
        val (accessToken, refreshToken) = createToken(clientId, account.id, request.getClientType)
        val response                    = AuthResponse(account.id, userId, accessToken, refreshToken)
        CallbackService.sign(clientId, SignIn, response)
        response
      case None => throw SignException()

  // 创建令牌
  private def createToken(
    clientId: Long,
    accountId: Long,
    clientType: ClientType
  ): (accessToken: String, refreshToken: String) = {
    // 获取公/私钥
    val publicKey  = bcEcKey[BCECPublicKey](Cert.cert(Public, clientId))
    val privateKey = bcEcKey[BCECPrivateKey](Cert.cert(Private, clientId))
    // 刷新令牌
    val refreshToken = Account
      .queryRefreshToken(accountId)
      .filter(value => JwtService.decodeRefreshToken(publicKey, value).isDefined)
      .getOrElse {
        val newToken = token(privateKey, clientId, accountId, clientType, true)
        Account.syncRefreshToken(accountId, newToken)
        newToken
      }
    // 认证令牌
    val accessToken = token(privateKey, clientId, accountId, clientType, false)
    (accessToken = accessToken, refreshToken = refreshToken)
  }

  // 刷新令牌
  def refreshToken(clientId: Long, inputToken: String): AuthResponse = {
    val publicKey  = bcEcKey[BCECPublicKey](Cert.cert(Public, clientId))
    val privateKey = bcEcKey[BCECPrivateKey](Cert.cert(Private, clientId))
    val decode     = JwtService.decodeRefreshToken(publicKey, inputToken)
    if decode.isEmpty then throw AuthException()
    val (accountId, clientType) = decode.map(body => (body.accountId, body.clientType)).getOrElse((-1L, ClientType.Unknown))
    if !Account.exists(accountId) then throw AuthException("不存在此用户！")
    // 刷新令牌
    val refreshToken = Account
      .queryRefreshToken(accountId)
      .getOrElse {
        val newToken = token(privateKey, clientId, accountId, clientType, true)
        Account.syncRefreshToken(accountId, newToken)
        newToken
      }
    val accessToken = token(privateKey, clientId, accountId, clientType, false)
    AuthResponse(accountId, Account.queryUserId(accountId).getOrElse(-1L), accessToken, refreshToken)
  }
}
