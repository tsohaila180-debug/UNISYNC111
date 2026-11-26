package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.local.CourseEntity
import com.example.localization.AppStrings
import com.example.model.CourseCategory
import com.example.model.CourseStatus
import com.example.model.UserRole
import com.example.ui.theme.CategoryElectiveColor
import com.example.ui.theme.CategoryFacultyReqColor
import com.example.ui.theme.CategoryMajorCoreColor
import com.example.ui.theme.CategoryUnivCoreColor
import com.example.ui.theme.StatusCompletedColor
import com.example.ui.theme.StatusInProgressColor
import com.example.ui.theme.StatusPlannedColor
import com.example.ui.theme.StatusRemainingColor
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RoadmapScreen(
    strings: AppStrings,
    isArabic: Boolean,
    role: UserRole,
    courses: List<CourseEntity>,
    onUpdateStatus: (String, CourseStatus) -> Unit,
    onUpdateNote: (String, String) -> Unit
) {
    // Zoom percentage strictly spans 0% to 200% (mapped cleanly to visual scale 0.35x .. 2.0x)
    var zoomPercent by remember { mutableFloatStateOf(100f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var selectedCourse by remember { mutableStateOf<CourseEntity?>(null) }

    val visualScale = remember(zoomPercent) {
        0.35f + (zoomPercent / 200f) * 1.65f
    }

    val completedCredits = remember(courses) {
        courses.filter { it.status == CourseStatus.COMPLETED }.sumOf { it.credits }
    }
    val totalCredits = remember(courses) { courses.sumOf { it.credits } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header + Progress Summary
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = strings.roadmapTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$completedCredits / $totalCredits ${strings.creditsUnit} • ${strings.completed}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "${zoomPercent.roundToInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Color-coded Category Legend
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LegendPill(strings.catUniversityCore, CategoryUnivCoreColor)
            LegendPill(strings.catFacultyReq, CategoryFacultyReqColor)
            LegendPill(strings.catMajorCore, CategoryMajorCoreColor)
            LegendPill(strings.catElective, CategoryElectiveColor)
        }

        // Zoom Controls (0% to 200%)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { zoomPercent = (zoomPercent - 20f).coerceIn(0f, 200f) },
                    modifier = Modifier.testTag("roadmap_zoom_out")
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Zoom out")
                }
                Slider(
                    value = zoomPercent,
                    onValueChange = { zoomPercent = it.coerceIn(0f, 200f) },
                    valueRange = 0f..200f,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("roadmap_zoom_slider")
                )
                IconButton(
                    onClick = { zoomPercent = (zoomPercent + 20f).coerceIn(0f, 200f) },
                    modifier = Modifier.testTag("roadmap_zoom_in")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Zoom in")
                }
                IconButton(
                    onClick = {
                        zoomPercent = 100f
                        panOffset = Offset.Zero
                    },
                    modifier = Modifier.testTag("roadmap_zoom_reset")
                ) {
                    Icon(Icons.Default.CenterFocusStrong, contentDescription = strings.resetZoom)
                }
            }
        }

        // Interactive Pan & Pinch-Zoom Canvas (0% - 200%)
        val density = LocalDensity.current
        val nodeWidthDp = 165.dp
        val nodeHeightDp = 96.dp
        val colSpacingDp = 190.dp
        val rowSpacingDp = 132.dp
        val startPadDp = 20.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .clipToBounds()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextZoom = (zoomPercent + (zoom - 1f) * 100f).coerceIn(0f, 200f)
                        zoomPercent = nextZoom
                        panOffset = Offset(
                            x = (panOffset.x + pan.x).coerceIn(-650f, 450f),
                            y = (panOffset.y + pan.y).coerceIn(-650f, 450f)
                        )
                    }
                }
                .testTag("roadmap_canvas")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = panOffset.x
                        translationY = panOffset.y
                        scaleX = visualScale
                        scaleY = visualScale
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
            ) {
                val nodePositions = remember(courses, density) {
                    with(density) {
                        courses.associate { course ->
                            val x = (startPadDp + colSpacingDp * course.columnIndex).toPx()
                            val y = (startPadDp + rowSpacingDp * (course.semesterLevel - 1)).toPx()
                            val w = nodeWidthDp.toPx()
                            val h = nodeHeightDp.toPx()
                            course.code to Offset(x + w / 2f, y + h / 2f)
                        }
                    }
                }

                // Prerequisite Dependency Lines
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val lineColor = Color(0xFF94A3B8)
                    courses.forEach { course ->
                        val prereq = course.prerequisiteCode
                        if (!prereq.isNullOrBlank()) {
                            val from = nodePositions[prereq]
                            val to = nodePositions[course.code]
                            if (from != null && to != null) {
                                drawLine(
                                    color = lineColor,
                                    start = from,
                                    end = to,
                                    strokeWidth = 4f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                                )
                            }
                        }
                    }
                }

                // Course Nodes
                courses.forEach { course ->
                    val xPx = with(density) { (startPadDp + colSpacingDp * course.columnIndex).roundToPx() }
                    val yPx = with(density) { (startPadDp + rowSpacingDp * (course.semesterLevel - 1)).roundToPx() }
                    val catColor = categoryColor(course.category)
                    val statColor = statusColor(course.status)

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, catColor),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .offset { IntOffset(xPx, yPx) }
                            .size(width = nodeWidthDp, height = nodeHeightDp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedCourse = course }
                            .testTag("course_node_${course.code}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = course.code,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = catColor
                                )
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(statColor)
                                )
                            }
                            Text(
                                text = if (isArabic) course.titleAr else course.title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${course.credits} ${strings.creditsUnit}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = statusLabel(course.status, strings),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = statColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedCourse?.let { active ->
        val latest = courses.firstOrNull { it.code == active.code } ?: active
        var noteDraft by remember(latest.code, latest.instructorNote) {
            mutableStateOf(latest.instructorNote)
        }
        ModalBottomSheet(onDismissRequest = { selectedCourse = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${latest.code} • ${if (isArabic) latest.titleAr else latest.title}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${strings.prerequisites}: ${latest.prerequisiteCode ?: strings.none} • ${latest.credits} ${strings.creditsUnit}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CourseStatus.entries.forEach { st ->
                        FilterChip(
                            selected = latest.status == st,
                            onClick = { onUpdateStatus(latest.code, st) },
                            label = { Text(statusLabel(st, strings)) },
                            leadingIcon = if (latest.status == st) {
                                { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.testTag("course_status_${st.name}")
                        )
                    }
                }

                if (role == UserRole.INSTRUCTOR) {
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        label = { Text("Instructor Syllabus Note") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onUpdateNote(latest.code, noteDraft)
                            selectedCourse = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.save)
                    }
                } else {
                    if (latest.instructorNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = latest.instructorNote,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { selectedCourse = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.close)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendPill(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = color
            )
        }
    }
}

private fun categoryColor(cat: CourseCategory): Color = when (cat) {
    CourseCategory.UNIVERSITY_CORE -> CategoryUnivCoreColor
    CourseCategory.FACULTY_REQ -> CategoryFacultyReqColor
    CourseCategory.MAJOR_CORE -> CategoryMajorCoreColor
    CourseCategory.ELECTIVE -> CategoryElectiveColor
}

private fun statusColor(status: CourseStatus): Color = when (status) {
    CourseStatus.COMPLETED -> StatusCompletedColor
    CourseStatus.IN_PROGRESS -> StatusInProgressColor
    CourseStatus.PLANNED -> StatusPlannedColor
    CourseStatus.REMAINING -> StatusRemainingColor
}

private fun statusLabel(status: CourseStatus, strings: AppStrings): String = when (status) {
    CourseStatus.COMPLETED -> strings.completed
    CourseStatus.IN_PROGRESS -> strings.inProgress
    CourseStatus.PLANNED -> strings.planned
    CourseStatus.REMAINING -> strings.remaining
}
