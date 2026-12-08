package com.techkadak.app.data.calx

import kotlin.math.*

/**
 * Real expression evaluator used by CALCX. Supports basic, scientific and
 * programmer operations. Pure Kotlin — works fully offline.
 */
object CalculatorEngine {

    // ── Standard / Scientific evaluation ─────────────────────────────────
    fun evaluate(expr: String): Double? {
        val tokens = tokenize(expr) ?: return null
        val parser = Parser(tokens)
        val value = try {
            parser.parseExpression()
        } catch (_: Exception) {
            return null
        }
        return if (value.isFinite()) value else null
    }

    private data class Token(val type: String, val text: String, val value: Double = 0.0)

    private fun tokenize(s: String): List<Token>? {
        val tokens = mutableListOf<Token>()
        var i = 0
        val src = s.replace("×", "*").replace("÷", "/").replace("−", "-").replace("π", "pi").trim()
        while (i < src.length) {
            val c = src[i]
            when {
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < src.length && (src[i].isDigit() || src[i] == '.')) i++
                    val num = src.substring(start, i).toDoubleOrNull() ?: return null
                    tokens.add(Token("num", src.substring(start, i), num))
                    continue
                }
                c.isLetter() -> {
                    val start = i
                    while (i < src.length && src[i].isLetter()) i++
                    val word = src.substring(start, i).lowercase()
                    when (word) {
                        "pi" -> tokens.add(Token("num", word, PI))
                        "e" -> tokens.add(Token("num", word, E))
                        "sin", "cos", "tan", "asin", "acos", "atan", "ln", "log",
                        "sqrt", "cbrt", "abs", "floor", "ceil", "round", "exp" ->
                            tokens.add(Token("func", word))
                        else -> return null
                    }
                    continue
                }
                c in "+-*/%^()!" -> {
                    tokens.add(Token(c.toString(), c.toString()))
                    i++
                }
                c.isWhitespace() -> i++
                else -> return null
            }
        }
        return tokens
    }

    private class Parser(private val tokens: List<Token>) {
        private var pos = 0

        fun parseExpression(): Double {
            var v = parseTerm()
            while (pos < tokens.size && tokens[pos].text in arrayOf("+", "-")) {
                val op = tokens[pos++].text
                val rhs = parseTerm()
                v = if (op == "+") v + rhs else v - rhs
            }
            return v
        }

        private fun parseTerm(): Double {
            var v = parseFactor()
            while (pos < tokens.size && tokens[pos].text in arrayOf("*", "/", "%")) {
                val op = tokens[pos++].text
                val rhs = parseFactor()
                v = when (op) {
                    "*" -> v * rhs
                    "/" -> if (rhs == 0.0) throw Exception("div0") else v / rhs
                    else -> if (rhs == 0.0) throw Exception("div0") else v % rhs
                }
            }
            return v
        }

        private fun parseFactor(): Double {
            if (pos < tokens.size && tokens[pos].text in arrayOf("+", "-")) {
                val sign = if (tokens[pos++].text == "-") -1.0 else 1.0
                return sign * parseFactor()
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            if (pos < tokens.size && tokens[pos].text == "^") {
                pos++
                val exp = parseFactor()
                return base.pow(exp)
            }
            return base
        }

        private fun parsePostfix(): Double {
            var v = parsePrimary()
            while (pos < tokens.size && tokens[pos].text in arrayOf("!", "%")) {
                val op = tokens[pos++].text
                v = if (op == "!") {
                    val n = v.toLong()
                    if (n < 0 || n > 170) throw Exception("fact")
                    (1..n).fold(1.0) { acc, x -> acc * x }
                } else {
                    v / 100.0
                }
            }
            return v
        }

        private fun parsePrimary(): Double {
            if (pos >= tokens.size) throw Exception("eof")
            val t = tokens[pos]
            return when (t.type) {
                "num" -> {
                    pos++
                    t.value
                }
                "(" -> {
                    pos++
                    val v = parseExpression()
                    if (pos >= tokens.size || tokens[pos].text != ")") throw Exception("paren")
                    pos++
                    v
                }
                "func" -> {
                    pos++
                    if (pos >= tokens.size || tokens[pos].text != "(") throw Exception("func")
                    pos++
                    val arg = parseExpression()
                    if (pos >= tokens.size || tokens[pos].text != ")") throw Exception("func")
                    pos++
                    when (t.text) {
                        "sin" -> sin(arg)
                        "cos" -> cos(arg)
                        "tan" -> tan(arg)
                        "asin" -> asin(arg)
                        "acos" -> acos(arg)
                        "atan" -> atan(arg)
                        "ln" -> ln(arg)
                        "log" -> log10(arg)
                        "sqrt" -> if (arg < 0) throw Exception("sqrt") else sqrt(arg)
                        "cbrt" -> cbrt(arg)
                        "abs" -> abs(arg)
                        "floor" -> floor(arg)
                        "ceil" -> ceil(arg)
                        "round" -> round(arg)
                        "exp" -> exp(arg)
                        else -> throw Exception("fn")
                    }
                }
                else -> throw Exception("unexpected")
            }
        }
    }

    // ── Programmer mode ──────────────────────────────────────────────────
    fun programmerEval(left: Long, right: Long, op: String): Long = when (op) {
        "+" -> left + right
        "-" -> left - right
        "*" -> left * right
        "/" -> if (right == 0L) 0 else left / right
        "%" -> if (right == 0L) 0 else left % right
        "&" -> left and right
        "|" -> left or right
        "^" -> left xor right
        "<<" -> left shl right.toInt().coerceIn(0, 63)
        ">>" -> left shr right.toInt().coerceIn(0, 63)
        else -> 0
    }

    fun formatBase(value: Long, base: Int): String = when (base) {
        2 -> "0b${value.toString(2)}"
        8 -> "0o${value.toString(8)}"
        16 -> "0x${value.toString(16).uppercase()}"
        else -> value.toString()
    }

    // ── Tool formulas ────────────────────────────────────────────────────
    fun emi(p: Double, annualRate: Double, months: Int): Double {
        val r = annualRate / 1200.0
        if (r == 0.0) return p / months
        val f = (1 + r).pow(months)
        return p * r * f / (f - 1)
    }
}
