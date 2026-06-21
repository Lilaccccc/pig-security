package org.security
package internal.auth.errors

import utils.result.{ErrorResult, StatusCode}

final case class CaptchaException(message: String = "验证码错误") extends Exception(message), ErrorResult(StatusCode.Fail.code)
