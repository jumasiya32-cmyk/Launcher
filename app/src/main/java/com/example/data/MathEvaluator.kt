package com.example.data

import java.text.DecimalFormat

object MathEvaluator {
  private val expressionRegex = Regex("^[0-9+\\-*/().\\s]+$")

  fun evaluateIfMath(input: String): String? {
    val trimmed = input.trim()
    if (trimmed.isEmpty() || !expressionRegex.matches(trimmed)) return null
    if (!trimmed.any { it == '+' || it == '-' || it == '*' || it == '/' }) return null
    return runCatching {
      val value = Parser(trimmed).parseExpression()
      if (value.isNaN() || value.isInfinite()) return null
      val df = DecimalFormat("#.####")
      df.format(value)
    }.getOrNull()
  }

  private class Parser(private val src: String) {
    private var pos = -1
    private var ch = 0

    init {
      nextChar()
    }

    private fun nextChar() {
      pos++
      ch = if (pos < src.length) src[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
      while (ch == ' '.code) nextChar()
      if (ch == charToEat) {
        nextChar()
        return true
      }
      return false
    }

    fun parseExpression(): Double {
      var x = parseTerm()
      while (true) {
        when {
          eat('+'.code) -> x += parseTerm()
          eat('-'.code) -> x -= parseTerm()
          else -> {
            if (pos < src.length) {
              while (ch == ' '.code) nextChar()
              if (ch != -1 && ch != ')'.code) throw IllegalArgumentException("Unexpected char")
            }
            return x
          }
        }
      }
    }

    private fun parseTerm(): Double {
      var x = parseFactor()
      while (true) {
        when {
          eat('*'.code) -> x *= parseFactor()
          eat('/'.code) -> {
            val denom = parseFactor()
            if (denom == 0.0) throw ArithmeticException("Divide by zero")
            x /= denom
          }
          else -> return x
        }
      }
    }

    private fun parseFactor(): Double {
      if (eat('+'.code)) return parseFactor()
      if (eat('-'.code)) return -parseFactor()

      val startPos = pos
      val x: Double
      if (eat('('.code)) {
        x = parseExpression()
        if (!eat(')'.code)) throw IllegalArgumentException("Missing closing paren")
      } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
        while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
        x = src.substring(startPos, pos).toDouble()
      } else {
        throw IllegalArgumentException("Unexpected character")
      }
      return x
    }
  }
}
