package org.security
package internal.auth.enums

enum LoginType {
  case Admin extends LoginType
  case Client extends LoginType

  case Null extends LoginType
}