package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private sealed interface MathToken {
    data class Plain(val text: String) : MathToken
    data class Frac(val num: String, val den: String) : MathToken
    data class Integral(val lower: String, val upper: String) : MathToken
    data class Sqrt(val radicand: String) : MathToken
    data class Sup(val base: String, val exp: String) : MathToken
    data class Pow(val exp: String) : MathToken
    data class Sub(val base: String, val sub: String) : MathToken
    data class SubSup(val base: String, val sub: String, val exp: String) : MathToken
    data class Vec(val label: String) : MathToken
    data class Lim(val expr: String) : MathToken
    data class Log(val base: String) : MathToken
}

/**
 * Renders Vietnamese text mixed with textbook-standard mathematical expressions:
 * - \frac{num}{den} -> vertical stacked fraction with crisp horizontal bar
 * - \int_{low}^{high} -> tall integral sign with stacked upper/lower limits
 * - \sqrt{expr} -> crisp radical sign with overline vinculum
 * - \vec{u} -> variable with centered over-arrow
 * - \sup{base}{exp} / \sub{base}{sub} / \subsup{base}{sub}{exp} -> proper raised/lowered scripts
 * - \log{base} -> log with true subscript base
 * - \lim{x→2} -> lim with expression stacked underneath
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathText(
    text: String,
    color: Color,
    fontSize: TextUnit = 16.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = (fontSize.value * 1.48f).sp,
    fontFamily: FontFamily = LocalTextStyle.current.fontFamily ?: FontFamily.Default,
    modifier: Modifier = Modifier,
) {
    val tokens = remember(text) { parseMathTokens(text) }
    val scriptSize = (fontSize.value * 0.68f).sp
    val smallFracSize = (fontSize.value * 0.80f).sp

    // Group words cleanly into FlowRow while keeping math widgets intact on their baseline
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.Start,
        verticalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        tokens.forEach { token ->
            when (token) {
                is MathToken.Plain -> {
                    val words = splitPreservingSpaces(token.text)
                    words.forEach { chunk ->
                        Text(
                            text = chunk,
                            color = color,
                            fontSize = fontSize,
                            fontWeight = fontWeight,
                            fontFamily = fontFamily,
                            lineHeight = lineHeight,
                        )
                    }
                }

                is MathToken.Frac -> {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 3.dp, vertical = 1.dp)
                            .width(IntrinsicSize.Max)
                            .widthIn(min = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = token.num,
                            color = color,
                            fontSize = smallFracSize,
                            fontWeight = fontWeight,
                            fontFamily = fontFamily,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.dp)
                                .height(1.4.dp)
                                .background(color)
                        )
                        Text(
                            text = token.den,
                            color = color,
                            fontSize = smallFracSize,
                            fontWeight = fontWeight,
                            fontFamily = fontFamily,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }

                is MathToken.Integral -> {
                    Row(
                        modifier = Modifier.padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "∫",
                            color = color,
                            fontSize = (fontSize.value * 1.82f).sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.offset(y = (-1).dp),
                        )
                        Column(
                            modifier = Modifier.padding(start = 1.dp, end = 3.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            Text(
                                text = token.upper,
                                color = color,
                                fontSize = (fontSize.value * 0.58f).sp,
                                lineHeight = (fontSize.value * 0.72f).sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily,
                                maxLines = 1,
                            )
                            Text(
                                text = token.lower,
                                color = color,
                                fontSize = (fontSize.value * 0.58f).sp,
                                lineHeight = (fontSize.value * 0.72f).sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily,
                                maxLines = 1,
                            )
                        }
                    }
                }

                is MathToken.Sqrt -> {
                    Row(
                        modifier = Modifier.padding(horizontal = 1.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height((fontSize.value * 1.18f).dp)
                                .drawBehind {
                                    val w = size.width
                                    val h = size.height
                                    val path = Path().apply {
                                        moveTo(0f, h * 0.58f)
                                        lineTo(w * 0.30f, h * 0.52f)
                                        lineTo(w * 0.56f, h * 0.94f)
                                        lineTo(w, h * 0.06f)
                                    }
                                    drawPath(
                                        path = path,
                                        color = color,
                                        style = Stroke(
                                            width = 1.5.dp.toPx(),
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round,
                                        ),
                                    )
                                }
                        )
                        Column(
                            modifier = Modifier
                                .drawBehind {
                                    drawLine(
                                        color = color,
                                        start = Offset(0f, 1.dp.toPx()),
                                        end = Offset(size.width, 1.dp.toPx()),
                                        strokeWidth = 1.4.dp.toPx(),
                                    )
                                }
                                .padding(top = 2.dp, start = 1.dp, end = 2.dp),
                        ) {
                            Text(
                                text = token.radicand,
                                color = color,
                                fontSize = fontSize,
                                fontWeight = fontWeight,
                                fontFamily = fontFamily,
                                maxLines = 1,
                            )
                        }
                    }
                }

                is MathToken.Vec -> {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 1.dp)
                            .width(IntrinsicSize.Max)
                            .widthIn(min = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .drawBehind {
                                    val y = size.height * 0.65f
                                    drawLine(
                                        color = color,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                    drawLine(
                                        color = color,
                                        start = Offset(size.width - 3.dp.toPx(), y - 2.5.dp.toPx()),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                    drawLine(
                                        color = color,
                                        start = Offset(size.width - 3.dp.toPx(), y + 2.5.dp.toPx()),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                }
                        )
                        Text(
                            text = token.label,
                            color = color,
                            fontSize = fontSize,
                            fontWeight = fontWeight,
                            fontStyle = FontStyle.Italic,
                            fontFamily = fontFamily,
                            maxLines = 1,
                            modifier = Modifier.offset(y = (-2).dp),
                        )
                    }
                }

                is MathToken.Sup -> {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = token.base,
                            color = color,
                            fontSize = fontSize,
                            fontWeight = fontWeight,
                            fontFamily = fontFamily,
                            lineHeight = lineHeight,
                            maxLines = 1,
                        )
                        Text(
                            text = token.exp,
                            color = color,
                            fontSize = scriptSize,
                            lineHeight = scriptSize,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily,
                            maxLines = 1,
                            modifier = Modifier.offset(y = (-3).dp),
                        )
                    }
                }

                is MathToken.Pow -> {
                    Text(
                        text = token.exp,
                        color = color,
                        fontSize = scriptSize,
                        lineHeight = scriptSize,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily,
                        maxLines = 1,
                        modifier = Modifier.offset(y = (-8).dp),
                    )
                }

                is MathToken.Sub -> {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = token.base,
                            color = color,
                            fontSize = fontSize,
                            fontWeight = fontWeight,
                            fontFamily = fontFamily,
                            lineHeight = lineHeight,
                        )
                        Text(
                            text = token.sub,
                            color = color,
                            fontSize = scriptSize,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily,
                            modifier = Modifier.offset(y = 3.dp),
                        )
                    }
                }

                is MathToken.SubSup -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = token.base,
                            color = color,
                            fontSize = fontSize,
                            fontWeight = fontWeight,
                            fontFamily = fontFamily,
                        )
                        Column(
                            modifier = Modifier.padding(start = 1.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                        ) {
                            Text(
                                text = token.exp,
                                color = color,
                                fontSize = (fontSize.value * 0.58f).sp,
                                lineHeight = (fontSize.value * 0.68f).sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily,
                                maxLines = 1,
                            )
                            Text(
                                text = token.sub,
                                color = color,
                                fontSize = (fontSize.value * 0.58f).sp,
                                lineHeight = (fontSize.value * 0.68f).sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily,
                                maxLines = 1,
                            )
                        }
                    }
                }

                is MathToken.Log -> {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.padding(end = 1.dp),
                    ) {
                        Text(
                            text = "log",
                            color = color,
                            fontSize = fontSize,
                            fontWeight = fontWeight,
                            fontFamily = fontFamily,
                        )
                        Text(
                            text = token.base,
                            color = color,
                            fontSize = scriptSize,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily,
                            modifier = Modifier.offset(y = 3.dp),
                        )
                    }
                }

                is MathToken.Lim -> {
                    Column(
                        modifier = Modifier.padding(horizontal = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "lim",
                            color = color,
                            fontSize = fontSize,
                            fontWeight = fontWeight,
                            fontFamily = fontFamily,
                        )
                        Text(
                            text = token.expr,
                            color = color,
                            fontSize = (fontSize.value * 0.58f).sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily,
                            modifier = Modifier.offset(y = (-3).dp),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private fun splitPreservingSpaces(raw: String): List<String> {
    if (raw.isEmpty()) return emptyList()
    val result = mutableListOf<String>()
    val buf = StringBuilder()
    var lastWasSpace = raw[0].isWhitespace()
    for (ch in raw) {
        val isSpace = ch.isWhitespace()
        if (isSpace != lastWasSpace) {
            if (buf.isNotEmpty()) {
                result.add(buf.toString())
                buf.clear()
            }
            lastWasSpace = isSpace
        }
        buf.append(ch)
    }
    if (buf.isNotEmpty()) result.add(buf.toString())
    return result
}

private fun readBraced(s: String, startIndex: Int): Pair<String, Int>? {
    if (startIndex >= s.length || s[startIndex] != '{') return null
    var depth = 0
    val out = StringBuilder()
    var i = startIndex
    while (i < s.length) {
        val ch = s[i]
        if (ch == '{') {
            if (depth > 0) out.append(ch)
            depth++
        } else if (ch == '}') {
            depth--
            if (depth == 0) return out.toString() to (i + 1)
            out.append(ch)
        } else {
            out.append(ch)
        }
        i++
    }
    return null
}

private fun parseMathTokens(input: String): List<MathToken> {
    val tokens = mutableListOf<MathToken>()
    val plain = StringBuilder()

    fun flushPlain() {
        if (plain.isNotEmpty()) {
            tokens.add(MathToken.Plain(plain.toString()))
            plain.clear()
        }
    }

    var i = 0
    while (i < input.length) {
        if (input[i] == '\\') {
            when {
                input.startsWith("\\frac", i) -> {
                    val first = readBraced(input, i + 5)
                    val second = first?.let { readBraced(input, it.second) }
                    if (first != null && second != null) {
                        flushPlain()
                        tokens.add(MathToken.Frac(first.first, second.first))
                        i = second.second
                        continue
                    }
                }
                input.startsWith("\\int", i) -> {
                    val first = readBraced(input, i + 4)
                    val second = first?.let { readBraced(input, it.second) }
                    if (first != null && second != null) {
                        flushPlain()
                        tokens.add(MathToken.Integral(first.first, second.first))
                        i = second.second
                        continue
                    }
                }
                input.startsWith("\\sqrt", i) -> {
                    val arg = readBraced(input, i + 5)
                    if (arg != null) {
                        flushPlain()
                        tokens.add(MathToken.Sqrt(arg.first))
                        i = arg.second
                        continue
                    }
                }
                input.startsWith("\\vec", i) -> {
                    val arg = readBraced(input, i + 4)
                    if (arg != null) {
                        flushPlain()
                        tokens.add(MathToken.Vec(arg.first))
                        i = arg.second
                        continue
                    }
                }
                input.startsWith("\\subsup", i) -> {
                    val base = readBraced(input, i + 7)
                    val sub = base?.let { readBraced(input, it.second) }
                    val exp = sub?.let { readBraced(input, it.second) }
                    if (base != null && sub != null && exp != null) {
                        flushPlain()
                        tokens.add(MathToken.SubSup(base.first, sub.first, exp.first))
                        i = exp.second
                        continue
                    }
                }
                input.startsWith("\\sup", i) -> {
                    val base = readBraced(input, i + 4)
                    val exp = base?.let { readBraced(input, it.second) }
                    if (base != null && exp != null) {
                        flushPlain()
                        tokens.add(MathToken.Sup(base.first, exp.first))
                        i = exp.second
                        continue
                    }
                }
                input.startsWith("\\pow", i) -> {
                    val exp = readBraced(input, i + 4)
                    if (exp != null) {
                        flushPlain()
                        tokens.add(MathToken.Pow(exp.first))
                        i = exp.second
                        continue
                    }
                }
                input.startsWith("\\sub", i) -> {
                    val base = readBraced(input, i + 4)
                    val sub = base?.let { readBraced(input, it.second) }
                    if (base != null && sub != null) {
                        flushPlain()
                        tokens.add(MathToken.Sub(base.first, sub.first))
                        i = sub.second
                        continue
                    }
                }
                input.startsWith("\\log", i) -> {
                    val base = readBraced(input, i + 4)
                    if (base != null) {
                        flushPlain()
                        tokens.add(MathToken.Log(base.first))
                        i = base.second
                        continue
                    }
                }
                input.startsWith("\\lim", i) -> {
                    val expr = readBraced(input, i + 4)
                    if (expr != null) {
                        flushPlain()
                        tokens.add(MathToken.Lim(expr.first))
                        i = expr.second
                        continue
                    }
                }
            }
        }
        plain.append(input[i])
        i++
    }
    flushPlain()
    return tokens
}
