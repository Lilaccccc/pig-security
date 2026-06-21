package org.security
package internal.auth.errors

import utils.result.{ErrorResult, StatusCode}

final case class AuthException(message: String = StatusCode.Unauthorized.message) extends Exception(message), ErrorResult(StatusCode.Unauthorized.code)
