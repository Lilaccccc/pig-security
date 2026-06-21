package org.security
package internal.auth.enums

enum ClientType(val id: Int, val name: String) {
  case Pc extends ClientType(1, "client-pc")
  case App extends ClientType(2, "client-app")
  
  case Unknown extends ClientType(-1, "unknown")
}

object ClientType {
  def fromId(id: Long): ClientType = ClientType.values.find(_.id == id).getOrElse(Unknown)
  def fromName(name: String): ClientType = ClientType.values.find(_.name == name).getOrElse(Unknown)
}