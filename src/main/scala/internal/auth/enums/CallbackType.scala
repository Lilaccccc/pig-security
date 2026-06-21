package org.security
package internal.auth.enums

enum CallbackType(val id: Int, val name: String) {
  case SignIn extends CallbackType(1, "sign-in")
  case SignUp extends CallbackType(2, "sign-up")

  case Unknown extends CallbackType(-1, "unknown")
}