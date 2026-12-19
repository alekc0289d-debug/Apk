package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.core.I18n
import com.example.ui.theme.LocalAppPrefs
import com.example.ui.theme.LocalUchqunColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private data class DrawStroke(
    val points: List<Offset>,
    val color: Color,
    val widthPx: Float,
    val marker: Boolean
)

private class PhotoEditState(val uri: Uri) {
    var rotation by mutableIntStateOf(0)
    var flipX by mutableStateOf(false)
    val strokes = mutableStateListOf<DrawStroke>()
}

@Composable
fun PhotoEditorScreen(
    uris: List<Uri>,
    onCancel: () -> Unit,
    onSend: (List<Pair<String, ByteArray>>, String, Boolean) -> Unit
) {
    val uc = LocalUchqunColors.current
    val lang = LocalAppPrefs.current.language
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    BackHandler { onCancel() }

    val states = remember(uris) { uris.map { PhotoEditState(it) } }
    var activeIdx by remember { mutableIntStateOf(0) }
    var drawColor by remember { mutableStateOf(Color(0xFF0C76EE)) }
    var isMarker by remember { mutableStateOf(false) }
    var brushSize by remember { mutableFloatStateOf(12f) }
    var drawMode by remember { mutableStateOf(true) }
    var caption by remember { mutableStateOf("") }
    var asFile by remember { mutableStateOf(false) }
    var exporting by remember { mutableStateOf(false) }
    var bitmaps by remember(uris) { mutableStateOf<Map<Int, Bitmap>>(emptyMap()) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val activeStrokePoints = remember { mutableStateListOf<Offset>() }

    LaunchedEffect(uris) {
        withContext(Dispatchers.IO) {
            val loaded = mutableMapOf<Int, Bitmap>()
            uris.forEachIndexed { idx, uri ->
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { inp ->
                        BitmapFactory.decodeStream(inp)?.let { loaded[idx] = it }
                    }
                }
            }
            bitmaps = loaded
        }
    }

    val activeState = states.getOrNull(activeIdx) ?: return
    val currentBitmap = remember(bitmaps, activeIdx, activeState.rotation, activeState.flipX) {
        val raw = bitmaps[activeIdx] ?: return@remember null
        val m = Matrix().apply {
            postRotate(activeState.rotation.toFloat())
            if (activeState.flipX) postScale(-1f, 1f)
        }
        Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top toolbar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCancel, modifier = Modifier.testTag("editor_close_button")) {
                Icon(Icons.Rounded.Close, contentDescription = I18n.tr("close", lang), tint = Color.White)
            }
            Text(I18n.tr("photo_editor", lang), style = MaterialTheme.typography.titleMedium, color = Color.White, modifier = Modifier.weight(1f))
            IconButton(onClick = { activeState.rotation = (activeState.rotation + 90) % 360 }) {
                Icon(Icons.AutoMirrored.Rounded.RotateRight, contentDescription = "Rotate", tint = Color.White)
            }
            IconButton(onClick = { activeState.flipX = !activeState.flipX }) {
                Icon(Icons.Rounded.Flip, contentDescription = "Mirror", tint = Color.White)
            }
            IconButton(onClick = { if (activeState.strokes.isNotEmpty()) activeState.strokes.removeAt(activeState.strokes.lastIndex) }) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo", tint = Color.White)
            }
        }

        // Canvas Preview
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp)
                .onSizeChanged { canvasSize = it },
            contentAlignment = Alignment.Center
        ) {
            if (currentBitmap == null) {
                CircularProgressIndicator(color = uc.accent)
            } else {
                Image(
                    bitmap = currentBitmap.asImageBitmap(),
                    contentDescription = "Preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(drawMode, drawColor, brushSize, isMarker, activeIdx) {
                            if (!drawMode) return@pointerInput
                            detectDragGestures(
                                onDragStart = { offset -> activeStrokePoints.clear(); activeStrokePoints.add(offset) },
                                onDrag = { change, _ -> change.consume(); activeStrokePoints.add(change.position) },
                                onDragEnd = {
                                    if (activeStrokePoints.size > 1) {
                                        activeState.strokes.add(
                                            DrawStroke(
                                                points = activeStrokePoints.toList(),
                                                color = if (isMarker) drawColor.copy(alpha = 0.42f) else drawColor,
                                                widthPx = if (isMarker) brushSize * 2.1f else brushSize,
                                                marker = isMarker
                                            )
                                        )
                                    }
                                    activeStrokePoints.clear()
                                }
                            )
                        }
                ) {
                    activeState.strokes.forEach { st ->
                        if (st.points.size > 1) {
                            val p = androidx.compose.ui.graphics.Path().apply {
                                moveTo(st.points.first().x, st.points.first().y)
                                st.points.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(p, st.color, style = Stroke(st.widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                    }
                    if (activeStrokePoints.size > 1) {
                        val p = androidx.compose.ui.graphics.Path().apply {
                            moveTo(activeStrokePoints.first().x, activeStrokePoints.first().y)
                            activeStrokePoints.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            p,
                            if (isMarker) drawColor.copy(alpha = 0.42f) else drawColor,
                            style = Stroke(if (isMarker) brushSize * 2.1f else brushSize, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
        }

        // Thumbnails strip for multiple photos
        if (states.size > 1) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                itemsIndexed(states) { i, _ ->
                    val bmp = bitmaps[i]
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(2.dp, if (i == activeIdx) uc.accent else Color.Transparent, RoundedCornerShape(10.dp))
                            .clickable { activeIdx = i }
                    ) {
                        if (bmp != null) {
                            Image(bmp.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }

        // Drawing controls
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = { isMarker = false; drawMode = true }) {
                Icon(Icons.Rounded.Brush, contentDescription = "Pen", tint = if (!isMarker) uc.accent else Color.White)
            }
            IconButton(onClick = { isMarker = true; drawMode = true }) {
                Icon(Icons.Rounded.Highlight, contentDescription = "Marker", tint = if (isMarker) uc.accent else Color.White)
            }
            val swatches = listOf(Color.White, Color(0xFF0C76EE), Color(0xFFEF4444), Color(0xFF22C55E), Color(0xFFFACC15), Color(0xFFA855F7))
            swatches.forEach { c ->
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(if (drawColor == c) 2.dp else 0.dp, Color.White, CircleShape)
                        .clickable { drawColor = c }
                )
            }
        }
        Slider(
            value = brushSize,
            onValueChange = { brushSize = it },
            valueRange = 4f..32f,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)
        )

        // Caption + Send as file toggle + Send button
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                placeholder = { Text("Izoh…", color = Color.LightGray) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = uc.accent, unfocusedBorderColor = Color.DarkGray),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = if (asFile) uc.accent else Color(0xFF1F2937),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.clickable { asFile = !asFile }
            ) {
                Text(
                    text = if (asFile) "Fayl" else "Rasm",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(uc.accent)
                    .clickable(enabled = !exporting) {
                        exporting = true
                        scope.launch {
                            val out = withContext(Dispatchers.IO) {
                                states.mapIndexedNotNull { idx, st ->
                                    val raw = bitmaps[idx] ?: return@mapIndexedNotNull null
                                    val m = Matrix().apply {
                                        postRotate(st.rotation.toFloat())
                                        if (st.flipX) postScale(-1f, 1f)
                                    }
                                    val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true).copy(Bitmap.Config.ARGB_8888, true)
                                    if (st.strokes.isNotEmpty() && canvasSize.width > 0 && canvasSize.height > 0) {
                                        val c = Canvas(rotated)
                                        val scaleX = rotated.width.toFloat() / canvasSize.width
                                        val scaleY = rotated.height.toFloat() / canvasSize.height
                                        st.strokes.forEach { d ->
                                            val paint = Paint().apply {
                                                color = d.color.toArgb()
                                                strokeWidth = d.widthPx * ((scaleX + scaleY) / 2f)
                                                style = Paint.Style.STROKE
                                                strokeCap = Paint.Cap.ROUND
                                                strokeJoin = Paint.Join.ROUND
                                                isAntiAlias = true
                                            }
                                            val path = Path().apply {
                                                moveTo(d.points.first().x * scaleX, d.points.first().y * scaleY)
                                                d.points.drop(1).forEach { lineTo(it.x * scaleX, it.y * scaleY) }
                                            }
                                            c.drawPath(path, paint)
                                        }
                                    }
                                    val baos = ByteArrayOutputStream()
                                    rotated.compress(Bitmap.CompressFormat.JPEG, if (asFile) 98 else 85, baos)
                                    "photo_${idx + 1}.jpg" to baos.toByteArray()
                                }
                            }
                            exporting = false
                            onSend(out, caption.trim(), asFile)
                        }
                    }
                    .testTag("editor_send_button"),
                contentAlignment = Alignment.Center
            ) {
                if (exporting) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = I18n.tr("send", lang), tint = Color.White)
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}
