package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private data class Vec3(val x: Float, val y: Float, val z: Float)

private val CubeVertices = listOf(
    Vec3(-1f, -1f, -1f), Vec3(1f, -1f, -1f), Vec3(1f, 1f, -1f), Vec3(-1f, 1f, -1f),
    Vec3(-1f, -1f, 1f), Vec3(1f, -1f, 1f), Vec3(1f, 1f, 1f), Vec3(-1f, 1f, 1f)
)

private val CubeFaces = listOf(
    listOf(0, 1, 2, 3), listOf(4, 5, 6, 7),
    listOf(0, 1, 5, 4), listOf(2, 3, 7, 6),
    listOf(0, 3, 7, 4), listOf(1, 2, 6, 5)
)

private val OctaVertices = listOf(
    Vec3(0f, 1.35f, 0f), Vec3(0f, -1.35f, 0f),
    Vec3(1f, 0f, 0f), Vec3(-1f, 0f, 0f),
    Vec3(0f, 0f, 1f), Vec3(0f, 0f, -1f)
)

private val OctaFaces = listOf(
    listOf(0, 2, 4), listOf(0, 4, 3), listOf(0, 3, 5), listOf(0, 5, 2),
    listOf(1, 4, 2), listOf(1, 3, 4), listOf(1, 5, 3), listOf(1, 2, 5)
)

/**
 * Interactive real-time 3D perspective projection Canvas rendering shaded rotating
 * geometric polyhedra (cubes & octahedra) with painter's algorithm depth sorting
 * and directional Lambertian lighting. Respects graphicsQuality ("LOW", "MEDIUM", "HIGH").
 */
@Composable
fun MathAcademy3DCanvas(
    modifier: Modifier = Modifier,
    graphicsQuality: String = "HIGH",
    primaryTint: Color = Color(0xFFF59E0B),
    secondaryTint: Color = Color(0xFF60A5FA),
    tertiaryTint: Color = Color(0xFF34D399)
) {
    if (graphicsQuality == "LOW") {
        // Lightweight static ambient glow rings for low-end devices
        Canvas(modifier = modifier) {
            drawCircle(
                color = primaryTint.copy(alpha = 0.14f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.82f, size.height * 0.28f),
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = secondaryTint.copy(alpha = 0.12f),
                radius = size.minDimension * 0.28f,
                center = Offset(size.width * 0.18f, size.height * 0.72f),
                style = Stroke(width = 2f)
            )
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "academy_3d")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rot_angle"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseScale = size.minDimension * 0.16f

        // Orbital wireframe arc
        drawCircle(
            color = Color.White.copy(alpha = 0.10f),
            radius = size.minDimension * 0.48f,
            center = Offset(w * 0.82f, h * 0.36f),
            style = Stroke(width = 1.6f)
        )

        // Primary rotating shaded octahedron (top-right)
        drawPolyhedron(
            vertices = OctaVertices,
            faces = OctaFaces,
            center = Offset(w * 0.84f, h * 0.34f + sin(angle * 2f) * 8f),
            scale = baseScale * 1.12f,
            rx = angle * 0.7f,
            ry = angle,
            rz = angle * 0.3f,
            baseColor = primaryTint,
            wireAlpha = 0.55f
        )

        // Secondary rotating shaded cube (bottom-left)
        drawPolyhedron(
            vertices = CubeVertices,
            faces = CubeFaces,
            center = Offset(w * 0.14f, h * 0.74f + cos(angle * 2f) * 6f),
            scale = baseScale * 0.76f,
            rx = -angle * 0.5f,
            ry = angle * 0.8f,
            rz = angle * 0.4f,
            baseColor = secondaryTint,
            wireAlpha = 0.45f
        )

        if (graphicsQuality == "HIGH") {
            // Third floating prism octahedron (top-left)
            drawPolyhedron(
                vertices = OctaVertices,
                faces = OctaFaces,
                center = Offset(w * 0.22f, h * 0.22f + sin(angle * 3f) * 5f),
                scale = baseScale * 0.46f,
                rx = angle,
                ry = -angle * 0.6f,
                rz = 0.4f,
                baseColor = tertiaryTint,
                wireAlpha = 0.45f
            )

            // Floating luminous dust sparkles
            for (i in 0 until 10) {
                val px = ((i * 0.13f + angle * 0.015f) % 1f) * w
                val py = ((i * 0.29f + 0.1f) % 0.9f) * h + sin(angle * 2f + i) * 6f
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f + 0.15f * sin(angle * 3f + i)),
                    radius = if (i % 3 == 0) 3.2f else 2f,
                    center = Offset(px, py)
                )
            }
        }
    }
}

private fun DrawScope.drawPolyhedron(
    vertices: List<Vec3>,
    faces: List<List<Int>>,
    center: Offset,
    scale: Float,
    rx: Float,
    ry: Float,
    rz: Float,
    baseColor: Color,
    wireAlpha: Float
) {
    val transformed = vertices.map { v -> rotate(v, rx, ry, rz) }
    val light = normalize(Vec3(-0.4f, -0.7f, 0.9f))
    val cameraDist = 4.6f

    data class ProjectedFace(val points: List<Offset>, val depth: Float, val shade: Float)

    val sortedFaces = faces.map { indices ->
        val p0 = transformed[indices[0]]
        val p1 = transformed[indices[1]]
        val p2 = transformed[indices[2]]
        val e1 = Vec3(p1.x - p0.x, p1.y - p0.y, p1.z - p0.z)
        val e2 = Vec3(p2.x - p0.x, p2.y - p0.y, p2.z - p0.z)
        val normal = normalize(
            Vec3(
                e1.y * e2.z - e1.z * e2.y,
                e1.z * e2.x - e1.x * e2.z,
                e1.x * e2.y - e1.y * e2.x
            )
        )
        val dot = kotlin.math.abs(normal.x * light.x + normal.y * light.y + normal.z * light.z)
        val avgZ = indices.map { transformed[it].z }.average().toFloat()
        val pts = indices.map { idx ->
            val v = transformed[idx]
            val factor = cameraDist / (cameraDist - v.z)
            Offset(center.x + v.x * scale * factor, center.y + v.y * scale * factor)
        }
        ProjectedFace(pts, avgZ, 0.22f + 0.45f * dot)
    }.sortedBy { it.depth }

    for (face in sortedFaces) {
        val path = Path().apply {
            moveTo(face.points.first().x, face.points.first().y)
            for (i in 1 until face.points.size) {
                lineTo(face.points[i].x, face.points[i].y)
            }
            close()
        }
        drawPath(path = path, color = baseColor.copy(alpha = face.shade.coerceIn(0.14f, 0.55f)))
        drawPath(
            path = path,
            color = Color.White.copy(alpha = wireAlpha),
            style = Stroke(width = 1.6f)
        )
    }
}

private fun rotate(v: Vec3, rx: Float, ry: Float, rz: Float): Vec3 {
    val cosX = cos(rx); val sinX = sin(rx)
    val y1 = v.y * cosX - v.z * sinX
    val z1 = v.y * sinX + v.z * cosX

    val cosY = cos(ry); val sinY = sin(ry)
    val x2 = v.x * cosY + z1 * sinY
    val z2 = -v.x * sinY + z1 * cosY

    val cosZ = cos(rz); val sinZ = sin(rz)
    val x3 = x2 * cosZ - y1 * sinZ
    val y3 = x2 * sinZ + y1 * cosZ
    return Vec3(x3, y3, z2)
}

private fun normalize(v: Vec3): Vec3 {
    val len = sqrt(v.x * v.x + v.y * v.y + v.z * v.z).coerceAtLeast(0.0001f)
    return Vec3(v.x / len, v.y / len, v.z / len)
}
