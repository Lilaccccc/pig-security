package org.security
package internal.auth.errors

import utils.result.ErrorResult

final case class SignException(message: String = "账号或密码错误！") extends Exception(message), ErrorResult(2001)
