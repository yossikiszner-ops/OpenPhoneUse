package com.phoneuse.ui.theme

import com.phoneuse.i18n.tr
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.selection.selectableGroup
import kotlin.math.roundToInt
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun Modifier.glassRim(shape: Shape, dark: Boolean): Modifier =
    border(0.75.dp, Brush.verticalGradient(listOf(
        Color.White.copy(alpha = if (dark) .32f else .95f),
        Color.White.copy(alpha = .06f),
        Color.Black.copy(alpha = if (dark) .18f else .09f)
    )), shape)

/** The boards' `.ib`: a 44dp round transparent icon button. */
@Composable
fun IconBtn(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = pu.text,
    iconSize: Dp = 22.dp,
    enabled: Boolean = true,
) {
    Box(
        modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(pu.surface.copy(alpha = .65f))
            .glassRim(CircleShape, pu.dark)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

/** Black (text-colour) filled circle, 44dp: send. */
@Composable
fun SendCircle(onClick: () -> Unit, enabled: Boolean, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(if (enabled) pu.primary else pu.primary.copy(alpha = 0.3f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = tr("Send", "보내기") },
        contentAlignment = Alignment.Center,
    ) {
        Icon(PuIcons.Send, null, tint = if (enabled) pu.onPrimary else pu.onPrimary.copy(alpha = 0.8f), modifier = Modifier.size(if (size < 44.dp) 18.dp else 20.dp))
    }
}

/** Black filled circle with a white rounded square: stop. */
@Composable
fun StopCircle(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(pu.primary)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = tr("Stop", "중단") },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(14.dp).clip(RoundedCornerShape(3.dp)).background(pu.onPrimary))
    }
}

/** The boards' switch: [width]×[height], filled with the text colour when on. */
@Composable
fun PuSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    width: Dp = 44.dp,
    height: Dp = 26.dp,
    enabled: Boolean = true,
) {
    val knob = height - 6.dp
    val bg by animateColorAsState(if (checked) pu.primary else pu.switchOff, label = "switchBg")
    val x by animateDpAsState(if (checked) width - knob - 3.dp else 3.dp, label = "switchKnob")
    Box(
        modifier
            .size(width, height)
            .clip(CircleShape)
            .background(bg)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .semantics { contentDescription = label },
    ) {
        Box(
            Modifier
                .offset(x = x, y = 3.dp)
                .size(knob)
                .clip(CircleShape)
                .background(if (checked) pu.onPrimary else Color.White)
                .glassRim(CircleShape, pu.dark),
        )
    }
}

/** ModelSheet radio: 20dp ring, a thick text-colour ring when selected. */
@Composable
fun PuRadio(selected: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(20.dp)
            .border(if (selected) 6.dp else 2.dp, if (selected) pu.primary else pu.radioOff, CircleShape),
    )
}

/** The segmented control from ModelSheet (`.seg`). */
@Composable
fun <T> Segmented(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier, iconFor: ((T) -> ImageVector)? = null) {
    if (options.isEmpty()) return
    val c = pu
    val shape = RoundedCornerShape(28.dp)
    val selectedIndex = options.indexOfFirst { it.first == selected }.coerceAtLeast(0)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var dragPosition by remember { mutableFloatStateOf(-1f) }
    val target = if (dragPosition >= 0f) dragPosition else selectedIndex.toFloat()
    val latestSelect by rememberUpdatedState(onSelect)
    val haptic = LocalHapticFeedback.current
    val lensScale by animateFloatAsState(if (dragPosition >= 0f) 1.06f else 1f, spring(dampingRatio = .72f, stiffness = 420f), label = "lensStretch")
    BoxWithConstraints(
        modifier.fillMaxWidth()
            .clip(shape)
            .background(c.segmentBg)
            .border(1.dp, Color.White.copy(alpha = if (c.dark) .16f else .8f), shape)
            .padding(4.dp)
            .selectableGroup(),
    ) {
        val cell = maxWidth / options.size
        val itemHeight = if (iconFor == null) 48.dp else 60.dp
        val settledOffset by animateDpAsState(cell * target, spring(dampingRatio = .78f, stiffness = 480f), label = "glassLens")
        val offset = if (dragPosition >= 0f) cell * target else settledOffset
        Box(
            Modifier.offset(x = offset).width(cell).height(itemHeight)
                .graphicsLayer { scaleX = lensScale; scaleY = 1f + (lensScale - 1f) * .35f }
                .shadow(3.dp, shape).clip(shape)
                .background(Brush.verticalGradient(listOf(
                    if (c.dark) Color(0xFF49515F) else Color.White,
                    c.segmentOn,
                )))
                .border(1.dp, Brush.verticalGradient(listOf(
                    Color.White.copy(alpha = if (c.dark) .38f else .95f),
                    Color.White.copy(alpha = .08f),
                    Color.White.copy(alpha = .32f),
                )), shape),
        )
        Row(Modifier.fillMaxWidth().pointerInput(options, selectedIndex, rtl) {
            val cellPx = size.width.toFloat() / options.size
            detectHorizontalDragGestures(
                onDragStart = { start ->
                    val logical = if (rtl) size.width - start.x else start.x
                    dragPosition = (logical / cellPx - .5f).coerceIn(0f, options.lastIndex.toFloat())
                },
                onDragCancel = { dragPosition = -1f },
                onDragEnd = {
                    if (dragPosition >= 0f) {
                        val next = options[dragPosition.roundToInt().coerceIn(options.indices)].first
                        if (next != selected) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestSelect(next)
                    }
                    dragPosition = -1f
                },
                onHorizontalDrag = { change, amount ->
                    change.consume()
                    val previous = dragPosition.roundToInt()
                    dragPosition = (dragPosition + (if (rtl) -amount else amount) / cellPx)
                        .coerceIn(0f, options.lastIndex.toFloat())
                    if (previous != dragPosition.roundToInt()) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
            )
        }) {
            for ((value, label) in options) {
                val on = value == selected
                Box(
                    Modifier.weight(1f).height(itemHeight).clip(shape)
                        .selectable(selected = on, role = Role.RadioButton, onClick = { onSelect(value) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        iconFor?.let { Icon(it(value), null, Modifier.size(22.dp), tint = if (on) c.text else c.textSub) }
                        Text(label, fontSize = if (iconFor == null) 14.sp else 11.sp,
                            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (on) c.text else c.text2,
                            textAlign = TextAlign.Center, maxLines = 1)
                    }
                }
            }
        }
    }
}

/** The orange "빠름" tag next to the model name. */
@Composable
fun FastTag(modifier: Modifier = Modifier) {
    Text(
        tr("Fast", "빠름"),
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(pu.accentSoft)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = pu.accentText,
    )
}

enum class ButtonKind { PRIMARY, OUTLINE, DANGER }

/** The boards' 48dp card buttons (`.bp` filled with the text colour, `.bo` outlined). */
@Composable
fun PuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.PRIMARY,
    height: Dp = 48.dp,
    radius: Dp = 14.dp,
    enabled: Boolean = true,
    loading: Boolean = false,
    fontSize: Int = 15,
    maxLines: Int = 1,
) {
    val shape = RoundedCornerShape(radius)
    val (bg, fg) = when (kind) {
        ButtonKind.PRIMARY -> pu.primary to pu.onPrimary
        ButtonKind.OUTLINE -> pu.surface to pu.text
        ButtonKind.DANGER -> pu.danger to (if (pu.dark) pu.onPrimary else Color.White)
    }
    Box(
        modifier
            .then(if (maxLines == 1) Modifier.height(height) else Modifier.heightIn(min = height))
            .clip(shape)
            .background(if (enabled) bg else bg.copy(alpha = 0.4f))
            .glassRim(shape, pu.dark)
            .then(if (kind == ButtonKind.OUTLINE) Modifier.border(1.dp, pu.inputBorder, shape) else Modifier)
            .clickable(enabled = enabled && !loading, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), color = fg, strokeWidth = 2.dp)
        } else {
            Text(text, fontSize = fontSize.sp, fontWeight = FontWeight.Medium, color = fg, textAlign = TextAlign.Center, maxLines = maxLines)
        }
    }
}

/** Two equal buttons side by side (`.b2`). */
@Composable
fun ButtonPair(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), content = content)
}
