package org.security
package utils.redis

import utils.base.Converters.toJava
import utils.base.config.enums.RedisConfig
import utils.base.{ColoredLogger, config, json}
import utils.redis.RedisFactory.redisClient

import io.circe.parser.*
import io.circe.{Decoder, Encoder}
import redis.clients.jedis.params.{HSetExParams, ScanParams, SetParams}

object RedisOps extends ColoredLogger {
  private lazy val keyPrefix: String = s"${RedisConfig.keyPrefix}:"
  
  extension (key: String) {
    private def addKeyPrefix = s"$keyPrefix$key"
  }

  def set[T: Encoder](key: String, value: T, ttlSeconds: Long = -1L): Unit = {
    val jsonStr = value.json
    if ttlSeconds == -1L then redisClient.set(key.addKeyPrefix, jsonStr, SetParams())
    else redisClient.set(key.addKeyPrefix, jsonStr, SetParams().ex(ttlSeconds))
    println(jsonStr)
  }

  def hset[T: Encoder](key: String, hash: Map[String, T], ttlSeconds: Long = -1L): Unit = {
    val map = hash.map((k, v) => (k, v.json)).toJava
    if ttlSeconds == -1L then redisClient.hset(key.addKeyPrefix, map)
    else redisClient.hsetex(key.addKeyPrefix, HSetExParams().ex(ttlSeconds), map)
  }

  def get[T: Decoder](key: String): Option[T] = decode[T](redisClient.get(key.addKeyPrefix)) match
    case Right(value) => Some(value)
    case Left(e)      => None

  def exists(key: String) = redisClient.exists(key.addKeyPrefix)
  
  def hget[T: Decoder](key: String, field: String): Option[T] = decode[T](redisClient.hget(key.addKeyPrefix, field)) match
    case Right(value) => Some(value)
    case Left(e)      => None

  def init = if RedisConfig.clearnOnStart then {
    deleteByPrefix("")
    info("初始化 Redis 缓存完毕")
  }

  // 删除指定键前缀的键
  def deleteByPrefix(prefix: String, count: Int = 100): Unit = {
    var cursor     = ScanParams.SCAN_POINTER_START
    val scanParams = ScanParams()
    scanParams.`match`(s"$keyPrefix$prefix*")
    scanParams.count(count)

    while {
      val scan = redisClient.scan(cursor, scanParams)
      val keys = scan.getResult
      cursor = scan.getCursor
      if !keys.isEmpty then {
        val pipeline = redisClient.pipelined
        keys.forEach(key => pipeline.del(key))
        pipeline.sync
      }
      cursor != ScanParams.SCAN_POINTER_START
    } do ()
  }
  
  def delete(key: String): Unit = redisClient.del(key.addKeyPrefix)
}
