package com.example.a216675_wan_project1.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a216675_wan_project1.data.VitalTrackViewModel

// ── BMI category helper ──────────────────────
private data class BmiCategory(
    val label: String,
    val color: Color,
    val advice: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private fun getBmiCategory(bmi: Float): BmiCategory = when {
    bmi < 18.5f -> BmiCategory(
        label  = "Underweight",
        color  = Color(0xFF2196F3),
        advice = "You may need to increase your calorie intake. Consider consulting a nutritionist for a balanced meal plan.",
        icon   = Icons.Default.TrendingDown
    )
    bmi < 25f   -> BmiCategory(
        label  = "Normal Weight",
        color  = Color(0xFF4CAF50),
        advice = "Great job! Maintain your healthy lifestyle with regular exercise and a balanced diet.",
        icon   = Icons.Default.CheckCircle
    )
    bmi < 30f   -> BmiCategory(
        label  = "Overweight",
        color  = Color(0xFFFF9800),
        advice = "Consider increasing physical activity and reviewing your diet. Small sustainable changes go a long way.",
        icon   = Icons.Default.Warning
    )
    else        -> BmiCategory(
        label  = "Obese",
        color  = Color(0xFFF44336),
        advice = "Please consult a healthcare professional. Gradual lifestyle changes with medical guidance are recommended.",
        icon   = Icons.Default.Error
    )
}

@Composable
fun BmiScreen(navController: NavController, vm: VitalTrackViewModel) {

    // Pre-fill from user profile so the fields aren't empty
    var weightStr by remember { mutableStateOf(vm.userProfile.weight.toInt().toString()) }
    var heightStr by remember { mutableStateOf(vm.userProfile.height.toInt().toString()) }
    var ageStr    by remember { mutableStateOf(vm.userProfile.age.toString()) }
    var isMale    by remember { mutableStateOf(true) }

    // Calculated result (null = not yet calculated)
    var bmiResult  by remember { mutableStateOf<Float?>(null) }
    var showResult by remember { mutableStateOf(false) }

    // Animated progress for the gauge arc
    val gaugeProgress by animateFloatAsState(
        targetValue   = if (showResult && bmiResult != null)
            ((bmiResult!! - 10f) / 30f).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(800),
        label         = "gauge"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Green Header ──────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(top = 48.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint     = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp).clickable { navController.popBackStack() }
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        "BMI Calculator",
                        style      = MaterialTheme.typography.titleLarge,
                        color      = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Body Mass Index",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // ── Scrollable Body ───────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Gender Selector ───────────────────────
            Card(
                shape  = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Gender",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GenderCard(
                            label    = "Male",
                            icon     = Icons.Default.Male,
                            selected = isMale,
                            modifier = Modifier.weight(1f)
                        ) { isMale = true }

                        GenderCard(
                            label    = "Female",
                            icon     = Icons.Default.Female,
                            selected = !isMale,
                            modifier = Modifier.weight(1f)
                        ) { isMale = false }
                    }
                }
            }

            // ── Measurement Inputs ────────────────────
            Card(
                shape     = RoundedCornerShape(16.dp),
                colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {

                    Text("Your Measurements",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface)

                    // Weight
                    BmiTextField(
                        value         = weightStr,
                        onValueChange = { weightStr = it.filter { c -> c.isDigit() }; showResult = false },
                        label         = "Weight",
                        unit          = "kg",
                        icon          = Icons.Default.Scale
                    )

                    // Height
                    BmiTextField(
                        value         = heightStr,
                        onValueChange = { heightStr = it.filter { c -> c.isDigit() }; showResult = false },
                        label         = "Height",
                        unit          = "cm",
                        icon          = Icons.Default.Height
                    )

                    // Age
                    BmiTextField(
                        value         = ageStr,
                        onValueChange = { ageStr = it.filter { c -> c.isDigit() }; showResult = false },
                        label         = "Age",
                        unit          = "yrs",
                        icon          = Icons.Default.Cake
                    )
                }
            }

            // ── Calculate Button ──────────────────────
            Button(
                onClick = {
                    val w = weightStr.toFloatOrNull()
                    val h = heightStr.toFloatOrNull()
                    if (w != null && h != null && h > 0f) {
                        val hm = h / 100f
                        bmiResult  = w / (hm * hm)
                        showResult = true
                    }
                },
                colors   = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary),
                shape    = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.Calculate, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(8.dp))
                Text("CALCULATE BMI",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize   = 16.sp,
                    color      = MaterialTheme.colorScheme.onPrimary)
            }

            // ── Result Card ───────────────────────────
            if (showResult && bmiResult != null) {
                val bmi      = bmiResult!!
                val category = getBmiCategory(bmi)

                Card(
                    shape  = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = category.color.copy(alpha = 0.10f)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier            = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Big BMI number
                        Text("Your BMI",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            String.format("%.1f", bmi),
                            fontSize   = 56.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color      = category.color
                        )

                        // Category chip
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(category.color)
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(category.icon, contentDescription = null,
                                tint     = Color.White,
                                modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(category.label,
                                color      = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize   = 14.sp)
                        }

                        Spacer(Modifier.height(20.dp))

                        // ── Gauge Bar (BMI scale) ──────────────
                        BmiScaleBar(gaugeProgress = gaugeProgress, bmi = bmi)

                        Spacer(Modifier.height(20.dp))

                        // ── Range reference table ──────────────
                        BmiRangeTable(currentBmi = bmi)

                        Spacer(Modifier.height(16.dp))

                        // ── Advice ─────────────────────────────
                        Card(
                            shape  = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint     = category.color,
                                    modifier = Modifier.size(20.dp).padding(top = 2.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    category.advice,
                                    style     = MaterialTheme.typography.bodyMedium,
                                    color     = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Start
                                )
                            }
                        }

                        // ── Ideal Weight Range ─────────────────
                        val hm          = (heightStr.toFloatOrNull() ?: 163f) / 100f
                        val idealMin    = (18.5f * hm * hm).toInt()
                        val idealMax    = (24.9f * hm * hm).toInt()
                        Spacer(Modifier.height(12.dp))
                        Card(
                            shape  = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Row(
                                modifier              = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint     = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Ideal Weight Range",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                                Text("$idealMin – $idealMax kg",
                                    style      = MaterialTheme.typography.titleMedium,
                                    color      = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            // ── SDG Info Card ─────────────────────────
            Card(
                shape  = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("SDG 3", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold,
                            color = Color.White, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Good Health & Well-being",
                            style      = MaterialTheme.typography.titleMedium,
                            color      = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold)
                        Text("Monitoring your BMI supports a healthier lifestyle and aligns with Malaysia's SDG 3 goals.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ── BMI horizontal scale bar ─────────────────
@Composable
private fun BmiScaleBar(gaugeProgress: Float, bmi: Float) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("BMI Scale",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 6.dp))
        Box(
            modifier = Modifier.fillMaxWidth().height(16.dp)
                .clip(RoundedCornerShape(50))
        ) {
            // Gradient segments
            Row(modifier = Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight()
                    .background(Color(0xFF2196F3)))           // Underweight
                Box(Modifier.weight(1.3f).fillMaxHeight()
                    .background(Color(0xFF4CAF50)))           // Normal
                Box(Modifier.weight(1f).fillMaxHeight()
                    .background(Color(0xFFFF9800)))           // Overweight
                Box(Modifier.weight(0.7f).fillMaxHeight()
                    .background(Color(0xFFF44336)))           // Obese
            }
            // Indicator thumb
            Box(
                modifier = Modifier
                    .fillMaxWidth(gaugeProgress)
                    .fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text("10", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("18.5", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("25", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("30", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("40+", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ── BMI range reference table ─────────────────
@Composable
private fun BmiRangeTable(currentBmi: Float) {
    val ranges = listOf(
        "Underweight"  to "< 18.5",
        "Normal"       to "18.5 – 24.9",
        "Overweight"   to "25.0 – 29.9",
        "Obese"        to "≥ 30.0"
    )

    Card(
        shape     = RoundedCornerShape(12.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ranges.forEach { (label, range) ->
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text(range,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (label != "Obese") {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }
    }
}

// ── Reusable text field ───────────────────────
@Composable
private fun BmiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    unit: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        label         = { Text(label) },
        leadingIcon   = {
            Icon(icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary)
        },
        trailingIcon  = {
            Text(unit, style = MaterialTheme.typography.bodyMedium,
                color      = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier   = Modifier.padding(end = 12.dp))
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape    = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

// ── Gender selector card ──────────────────────
@Composable
private fun GenderCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape  = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant),
        border = if (selected) androidx.compose.foundation.BorderStroke(
            2.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier            = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label,
                tint     = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(6.dp))
            Text(label,
                style      = MaterialTheme.typography.bodyMedium,
                color      = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}