package org.security
package internal.auth.errors

import utils.result.ErrorResult

final case class CertException(message: String = "未配置证书") extends Exception(message), ErrorResult(2000)