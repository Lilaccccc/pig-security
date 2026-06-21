package org.security
package internal.auth.enums

enum CertType(val id: Int) {
  case Public  extends CertType(1)
  case Private extends CertType(2)
}

object CertType {
  def fromValue(id: Int): CertType = id match
    case 1 => Public
    case 2 => Private

  def toValue(certType: CertType): Int = certType match
    case Public => 1
    case Private => 2
}
