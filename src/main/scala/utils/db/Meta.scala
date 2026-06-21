package org.security
package utils.db

import scala.annotation.StaticAnnotation
import scala.annotation.meta.field
import scala.quoted.*

// 表示表名
final class entity(tableName: String) extends StaticAnnotation

// 表示自增主键，非空
@field
final case class id() extends StaticAnnotation

// 表示列名
@field
final case class colName(columnName: String) extends StaticAnnotation

// 表示列类型
@field
final case class colType(columnType: String) extends StaticAnnotation

inline def registerTable[T]: String = ${ registerTableImpl[T] }

private def registerTableImpl[T: Type](using Quotes): Expr[String] = {
  import quotes.reflect.*

  val tpe = TypeRepr.of[T]
  val sym = tpe.typeSymbol

  // 提取 @entity("xxx") 的参数
  val tableName = sym.annotations
    // 检查是否有 @entity 注解
    .filter(ann => ann.tpe.typeSymbol.name.equals("entity"))
    .collectFirst { case Apply(_, List(Literal(StringConstant(paramName)))) =>
      paramName
    }
    .getOrElse("")

  if tableName.isBlank() then report.errorAndAbort("不存在 @table 注解.")

  val fields = sym.caseFields.map { field =>
    val fieldName = field.name
    val fieldType = tpe.memberType(field).show
    val isNull    = fieldType.contains("Option")
    field.annotations.foldLeft((false, isNull, fieldName, fieldType)) { case ((id, isNull, name, tpe), ann) =>
      ann.tpe.typeSymbol.name match
        case "id"      => (true, false, name, tpe)
        case "colName" =>
          ann match
            case Apply(_, List(Literal(StringConstant(colName)))) => (id, isNull, colName, tpe)
            case _                                                => (id, isNull, name, tpe)
        case "colType" =>
          ann match
            case Apply(_, List(Literal(StringConstant(colType)))) => (id, isNull, name, colType)
            case _                                                => (id, isNull, name, tpe)
        case _ => (id, isNull, name, tpe)
    }
  }

  // 生成 SQL
  val sql = generatePgSQL(tableName, fields)
  report.info(sql)

  Expr(sql)
}

// 生成 PostgreSQL 建表 SQL
private def generatePgSQL(tableName: String, fields: List[(Boolean, Boolean, String, String)]): String = {
  val columns = fields.map { case (isId, isNull, colName, colType) =>
    val pgType   = toPgType(colType, isId)
    val nullable = if isNull then "NULL" else "NOT NULL"
    val pk       = if isId then " PRIMARY KEY" else ""

    s"""  "$colName" $pgType $nullable$pk"""
  }

  s"""CREATE TABLE IF NOT EXISTS "$tableName" (
     |${columns.mkString(",\n")}
     |);""".stripMargin
}

// Scala 类型映射到 PostgreSQL 类型
private def toPgType(scalaType: String, isId: Boolean): String = {
  // 处理 Option[...] 包装
  val baseType = scalaType.stripPrefix("scala.Option[").stripSuffix("]")

  // 检查是否是 Array
  val isArray = baseType.contains("Array") || baseType.endsWith("[]")

  // 提取元素类型（去掉 Array 包装）
  val elementType = baseType
    .stripPrefix("scala.Array[")
    .stripSuffix("]")
    .stripSuffix("[]")

  // 自增主键处理
  if isId then
    elementType match
      case t if t.contains("Long") => "BIGSERIAL"
      case t if t.contains("Int")  => "SERIAL"
      case _                       => "SERIAL" // 默认
  // 如果已经通过 @colType 指定了类型，直接使用（但处理 Array 后缀）
  else if !baseType.startsWith("scala.") && !baseType.startsWith("java.") then
    if !isArray then baseType else elementType + "[]"
  else
    // 默认映射
    val mapped = elementType match {
      case t if t.contains("Int")                              => "INTEGER"
      case t if t.contains("Long")                             => "BIGINT"
      case t if t.contains("Float")                            => "REAL"
      case t if t.contains("Double")                           => "DOUBLE PRECISION"
      case t if t.contains("String")                           => "TEXT"
      case t if t.contains("Boolean")                          => "BOOLEAN"
      case t if t.contains("BigDecimal")                       => "NUMERIC"
      case t if t.contains("LocalDate") && !t.contains("Time") => "DATE"
      case t if t.contains("LocalDateTime")                    => "TIMESTAMP"
      case t if t.contains("LocalTime")                        => "TIME"
      case t if t.contains("OffsetTime")                       => "TIME WITH TIME ZONE"
      case t if t.contains("OffsetDateTime")                   => "TIMESTAMP WITH TIME ZONE"
      case _                                                   => "TEXT"
    }
    if !isArray then mapped else mapped + "[]"
}