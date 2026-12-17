package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import com.example.model.IconShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

fun IconShape.toComposeShape(): Shape = when (this) {
    IconShape.CIRCLE -> CircleShape
    IconShape.ROUNDED_SQUARE -> RoundedCornerShape(percent = 28)
    IconShape.SQUIRCLE -> SquircleShape
    IconShape.TEARDROP -> TeardropShape
    IconShape.PEBBLE -> PebbleShape
    IconShape.HEXAGON -> HexagonShape
    IconShape.FLOWER -> FlowerShape
}

private val SquircleShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val rx = w / 2f
    val ry = h / 2f
    val exponent = 0.65f
    val steps = 48
    for (i in 0..steps) {
        val theta = 2.0 * PI * i / steps
        val cosT = cos(theta).toFloat()
        val sinT = sin(theta).toFloat()
        val x = rx + rx * sign(cosT) * kotlin.math.abs(cosT).pow(exponent)
        val y = ry + ry * sign(sinT) * kotlin.math.abs(sinT).pow(exponent)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private val TeardropShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.5f, 0f)
        cubicTo(w * 0.85f, 0f, w, h * 0.22f, w, h * 0.5f)
        cubicTo(w, h * 0.86f, w * 0.88f, h, w * 0.88f, h)
        lineTo(w * 0.5f, h)
        cubicTo(w * 0.18f, h, 0f, h * 0.82f, 0f, h * 0.5f)
        cubicTo(0f, h * 0.18f, w * 0.18f, 0f, w * 0.5f, 0f)
        close()
    }
    addPath(path)
}

private val PebbleShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.52f, 0f)
        cubicTo(w * 0.90f, 0f, w, h * 0.16f, w, h * 0.48f)
        cubicTo(w, h * 0.84f, w * 0.82f, h, w * 0.46f, h)
        cubicTo(w * 0.12f, h, 0f, h * 0.84f, 0f, h * 0.52f)
        cubicTo(0f, h * 0.18f, w * 0.16f, 0f, w * 0.52f, 0f)
        close()
    }
    addPath(path)
}

private val HexagonShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = minOf(cx, cy) * 0.98f
    for (i in 0 until 6) {
        val angle = (PI / 3.0) * i - PI / 2.0
        val x = cx + r * cos(angle).toFloat()
        val y = cy + r * sin(angle).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private val FlowerShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val baseR = minOf(cx, cy) * 0.88f
    val amp = minOf(cx, cy) * 0.11f
    val petals = 8
    val steps = 64
    for (i in 0..steps) {
        val theta = 2.0 * PI * i / steps
        val r = baseR + amp * cos(petals * theta).toFloat()
        val x = cx + r * cos(theta).toFloat()
        val y = cy + r * sin(theta).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}
