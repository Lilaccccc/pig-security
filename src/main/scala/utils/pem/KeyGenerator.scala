package org.security
package utils.pem

import org.bouncycastle.jcajce.provider.asymmetric.ec.{BCECPrivateKey, BCECPublicKey}

import java.security.spec.ECGenParameterSpec
import java.security.{KeyPair, KeyPairGenerator}

object KeyGenerator {
  private lazy val keyPairGen = {
    val generator = KeyPairGenerator.getInstance("ECDSA", "BC")
    generator.initialize(new ECGenParameterSpec("P-521"))
    generator
  }

  def keyPem: (publicKeyPem: String, privateKeyPem: String) = {
    val keyPair = keys
    (keyPair.publicKey.toPem, keyPair.privateKey.toPem)
  }

  def keys: (publicKey: BCECPublicKey, privateKey: BCECPrivateKey) = {
    val keyPair    = generateKeyPair
    val publicKey  = keyPair.getPublic.asInstanceOf[BCECPublicKey]
    val privateKey = keyPair.getPrivate.asInstanceOf[BCECPrivateKey]
    (publicKey, privateKey)
  }

  private def generateKeyPair: KeyPair = keyPairGen.generateKeyPair
}
