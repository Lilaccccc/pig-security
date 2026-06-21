package org.security
package internal.auth.errors

import utils.result.ErrorResult

case class ClientException(message: String) extends Exception(message), ErrorResult(2002)
