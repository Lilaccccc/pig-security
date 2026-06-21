package org.security
package internal

import utils.base.ColoredLogger
import utils.db.migrate
import utils.redis.{RedisFactory, RedisOps}
import utils.route.{Controller, HttpService, Routes, initControllers}

import org.apache.pekko.http.cors.scaladsl.CorsDirectives.cors
import org.bouncycastle.jce.provider.BouncyCastleProvider

import java.security.Security

object InitService extends ColoredLogger {
  def apply: Unit = {
    initProvider
    initDb
    RedisOps.init
    startHttp
  }

  private def initProvider: Unit = Security.addProvider(BouncyCastleProvider())

  private def initDb: Unit = migrate()

  private def startHttp: Unit = {
    val endpointList = initControllers[Controller].flatMap(_.serverEndpointList)
    HttpService.init(cors()(Routes.toRoute(endpointList)), closeTask)
  }

  private def closeTask = () => RedisFactory.shutdown
}
