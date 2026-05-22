package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EconomicsCalculator
import com.example.model.MathOptimizer
import com.example.model.ProductionRow
import com.example.ui.components.EconomicsProductionChart
import com.example.ui.components.MathOptimizationChart
import com.example.ui.theme.MyApplicationTheme
import kotlin.math.E
import kotlin.math.pow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    CalculatorDashboard(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

enum class CalculatorMode {
    MATH_OPTIMIZER,
    ECONOMICS_LAWS
}

enum class MathSubMode {
    CONTINUOUS_SUM,
    INTEGER_BREAK
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorDashboard(modifier: Modifier = Modifier) {
    var currentMode by rememberSaveable { mutableStateOf(CalculatorMode.MATH_OPTIMIZER) }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Header (Clean Minimalism style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu Icon",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Production Max",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    letterSpacing = (-0.5).sp,
                    modifier = Modifier.testTag("app_title")
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info Icon",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings Icon",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Mode Navigation Tabrow (Ultra Clean Minimalism capsule implementation)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabWeight = 1f
            
            // Math Tab
            Box(
                modifier = Modifier
                    .weight(tabWeight)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (currentMode == CalculatorMode.MATH_OPTIMIZER)
                            MaterialTheme.colorScheme.secondaryContainer
                        else
                            Color.Transparent
                    )
                    .clickable { currentMode = CalculatorMode.MATH_OPTIMIZER }
                    .padding(vertical = 10.dp)
                    .testTag("mode_math_tab"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (currentMode == CalculatorMode.MATH_OPTIMIZER)
                            MaterialTheme.colorScheme.onSecondaryContainer
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Math Optimizer",
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (currentMode == CalculatorMode.MATH_OPTIMIZER)
                            MaterialTheme.colorScheme.onSecondaryContainer
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Economics Tab
            Box(
                modifier = Modifier
                    .weight(tabWeight)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (currentMode == CalculatorMode.ECONOMICS_LAWS)
                            MaterialTheme.colorScheme.secondaryContainer
                        else
                            Color.Transparent
                    )
                    .clickable { currentMode = CalculatorMode.ECONOMICS_LAWS }
                    .padding(vertical = 10.dp)
                    .testTag("mode_economics_tab"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (currentMode == CalculatorMode.ECONOMICS_LAWS)
                            MaterialTheme.colorScheme.onSecondaryContainer
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Econ Returns",
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (currentMode == CalculatorMode.ECONOMICS_LAWS)
                            MaterialTheme.colorScheme.onSecondaryContainer
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        // Main Content Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = currentMode,
                transitionSpec = {
                    slideInHorizontally { width -> if (targetState == CalculatorMode.MATH_OPTIMIZER) -width else width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> if (targetState == CalculatorMode.MATH_OPTIMIZER) width else -width } + fadeOut()
                },
                label = "ModeTransition"
            ) { mode ->
                when (mode) {
                    CalculatorMode.MATH_OPTIMIZER -> MathOptimizerScreen()
                    CalculatorMode.ECONOMICS_LAWS -> EconomicsScreen()
                }
            }
        }
    }
}

@Composable
fun MathOptimizerScreen() {
    var subMode by rememberSaveable { mutableStateOf(MathSubMode.CONTINUOUS_SUM) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sub-mode selectors
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = subMode == MathSubMode.CONTINUOUS_SUM,
                onClick = { subMode = MathSubMode.CONTINUOUS_SUM },
                label = { Text("Constant Sum Partition") },
                modifier = Modifier.testTag("submode_continuous"),
                leadingIcon = if (subMode == MathSubMode.CONTINUOUS_SUM) {
                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else null
            )
            FilterChip(
                selected = subMode == MathSubMode.INTEGER_BREAK,
                onClick = { subMode = MathSubMode.INTEGER_BREAK },
                label = { Text("Integer Break Problem") },
                modifier = Modifier.testTag("submode_integer"),
                leadingIcon = if (subMode == MathSubMode.INTEGER_BREAK) {
                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else null
            )
        }

        when (subMode) {
            MathSubMode.CONTINUOUS_SUM -> ContinuousSumPanel()
            MathSubMode.INTEGER_BREAK -> IntegerBreakPanel()
        }
    }
}

@Composable
fun ContinuousSumPanel() {
    var sumInput by rememberSaveable { mutableStateOf("10.0") }
    var nInput by rememberSaveable { mutableStateOf("") } // empty means optimized
    val focusManager = LocalFocusManager.current

    val sum = sumInput.toDoubleOrNull() ?: 0.0
    val fixedN = nInput.toIntOrNull()?.takeIf { it > 0 }

    val result = remember(sum, fixedN) {
        MathOptimizer.optimizeContinuous(sum, fixedN)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Mathematical Boundary Conditions",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Maximize the product of N variables (x₁ * x₂ * ... * x_N) whose sum is equal to a constant S. Theoretical maximum product is achieved when all components are equal to e (~2.718), making the ideal partition count N = S/e.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
        }
    }

    // Input Control Fields
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = sumInput,
            onValueChange = { sumInput = it },
            label = { Text("Constant Sum (S)") },
            placeholder = { Text("e.g. 10.0") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("math_sum_input"),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        OutlinedTextField(
            value = nInput,
            onValueChange = { nInput = it },
            label = { Text("Variables (N)") },
            placeholder = { Text("Auto-Optimize") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            supportingText = { Text("Leave blank to opt", fontSize = 10.sp) },
            modifier = Modifier
                .weight(1f)
                .testTag("math_n_input"),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )
    }

    if (sum <= 0.0) {
        Text(
            text = "Please enter a valid sum (S > 0)",
            color = MaterialTheme.colorScheme.error,
            fontSize = 13.sp,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    } else {
        // Output result card (Polished Clean Minimalism styling)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ESTIMATED MAXIMUM OUTPUT",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (result.maxProduct > 100000.0) {
                            String.format("%.4e", result.maxProduct)
                        } else {
                            String.format("%.2f", result.maxProduct)
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        letterSpacing = (-1).sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.testTag("math_max_product_result")
                    )
                    Text(
                        text = "units",
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Check Icon",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (result.isNumVariablesFixed) "${result.optimalIntegerN} terms (Fixed)" else "${result.optimalIntegerN} terms (Optimized)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Text(
                        text = "xᵢ = ${String.format("%.3f", result.optimalValuePerVariable)} each",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Partition visualizer list card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Equal Value Partition Breakdown",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Render simple visual segments
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val count = result.optimalIntegerN
                    for (i in 0 until count) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f + (i % 2) * 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "x${i + 1}",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Partition: ${result.optimalIntegerN} terms of exactly ${String.format("%.3f", result.optimalValuePerVariable)} each.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Interactive plot
        MathOptimizationChart(
            sum = sum,
            optimalIntegerN = result.optimalIntegerN,
            selectedN = fixedN
        )
    }
}

@Composable
fun IntegerBreakPanel() {
    var sumInput by rememberSaveable { mutableStateOf("10") }
    val focusManager = LocalFocusManager.current

    val sum = sumInput.toIntOrNull() ?: 0
    val result = remember(sum) {
        MathOptimizer.optimizeInteger(sum)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Classic Integer Break Problem",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Divide a positive integers S into a sum of integer variables to maximize their product. Number theory proves that terms should be as close to e as possible. Since 3 > 2 in efficiency (since 3¹/³ > 2¹/²), we partition S into as many 3s as possible, leaving remainder of 2s or a single 4.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
        }
    }

    OutlinedTextField(
        value = sumInput,
        onValueChange = { sumInput = it },
        label = { Text("Integer Sum (S)") },
        placeholder = { Text("e.g. 10") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("integer_sum_input"),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        )
    )

    if (sum <= 0) {
        Text(
            text = "Please enter a positive integer (S >= 1)",
            color = MaterialTheme.colorScheme.error,
            fontSize = 13.sp,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    } else {
        // Output result card (Polished Clean Minimalism styling)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "MAXIMUM DISCRETE PRODUCT",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (result.product > 100000.0) {
                            String.format("%.4e", result.product)
                        } else {
                            result.product.toLong().toString()
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        letterSpacing = (-1).sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.testTag("discrete_product_result")
                    )
                    Text(
                        text = "units",
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                Divider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "OPTIMAL PARTITION PARTS",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            result.parts.forEach { part ->
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = part.toString(),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "FACTORS COUNT",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${result.parts.size} variables",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                val breakdownString = result.parts.joinToString(" × ")
                Text(
                    text = "Proof sum: " + result.parts.joinToString(" + ") + " = S ($sum)\nMultiplication: $breakdownString = ${result.product.toLong()}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                )
            }
        }
    }
}

// Custom filters and extension fields to prevent compilation errors
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EconomicsScreen() {
    var rawInputsList by rememberSaveable {
        mutableStateOf(EconomicsCalculator.CLASSIC_DATA)
    }

    var laborInputText by rememberSaveable { mutableStateOf("") }
    var tpInputText by rememberSaveable { mutableStateOf("") }
    var customError by rememberSaveable { mutableStateOf<String?>(null) }

    val calculatedRows = remember(rawInputsList) {
        EconomicsCalculator.calculateProduction(rawInputsList)
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Theory of Production: Diminishing Returns",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "When increasing units of a variable factor (labor) are added to fixed resources, the additions to Total Product (Marginal Product) initially rise (Stage I), then begin to fall but remain positive (Stage II), and eventually become negative (Stage III).",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }

        // Inline inputs for custom database adding
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Add / Edit Variable Coordinates",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = laborInputText,
                        onValueChange = { laborInputText = it },
                        label = { Text("Labor Input (L)") },
                        placeholder = { Text("e.g. 11") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("econ_l_input"),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    OutlinedTextField(
                        value = tpInputText,
                        onValueChange = { tpInputText = it },
                        label = { Text("Total Product (TP)") },
                        placeholder = { Text("e.g. 68.0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("econ_tp_input"),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }

                customError?.let { err ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(err, color = MaterialTheme.colorScheme.error, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        modifier = Modifier
                            .weight(1.3f)
                            .height(44.dp)
                            .testTag("add_data_button"),
                        shape = RoundedCornerShape(22.dp),
                        onClick = {
                            val l = laborInputText.toIntOrNull()
                            val tp = tpInputText.toDoubleOrNull()
                            if (l == null || l < 0) {
                                customError = "L must be a non-negative integer"
                                return@Button
                            }
                            if (tp == null || tp < 0.0) {
                                customError = "TP must be a non-negative number"
                                return@Button
                            }
                            customError = null

                            // If L already exists, update it, otherwise insert new
                            val updatedList = rawInputsList.filterNot { it.first == l }.toMutableList()
                            updatedList.add(Pair(l, tp))
                            rawInputsList = updatedList.sortedBy { it.first }

                            // Clear text fields
                            laborInputText = ""
                            tpInputText = ""
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add / Update Unit", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }

                    OutlinedButton(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("reset_econ_button"),
                        shape = RoundedCornerShape(22.dp),
                        onClick = {
                            rawInputsList = EconomicsCalculator.CLASSIC_DATA
                            customError = null
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Default", fontSize = 12.sp)
                    }
                }
            }
        }

        // Production analysis results visual charts
        EconomicsProductionChart(productionData = calculatedRows)

        // Tabulated output (Polished minimal ledger)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Total & Average / Marginal Return Ledger",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Simple table headers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("L", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
                    Text("TP", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(40.dp), textAlign = TextAlign.End)
                    Text("AP", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(45.dp), textAlign = TextAlign.End)
                    Text("MP", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(45.dp), textAlign = TextAlign.End)
                    Text("Region Stage", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(80.dp), textAlign = TextAlign.End)
                    Text("", modifier = Modifier.width(24.dp)) // space for delete
                }

                Spacer(modifier = Modifier.height(4.dp))

                calculatedRows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(row.labor.toString(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
                        Text(row.totalProduct.toInt().toString(), fontSize = 12.sp, modifier = Modifier.width(40.dp), textAlign = TextAlign.End)
                        Text(String.format("%.1f", row.averageProduct), fontSize = 12.sp, modifier = Modifier.width(45.dp), textAlign = TextAlign.End)
                        Text(String.format("%.1f", row.marginalProduct), fontSize = 12.sp, modifier = Modifier.width(45.dp), textAlign = TextAlign.End)

                        val badgeColor = when (row.stage) {
                            "Stage 1" -> Color(0xFF4CAF50)
                            "Stage 2" -> Color(0xFF2196F3)
                            else -> Color(0xFFE91E63)
                        }
                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(vertical = 2.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = row.stage + " " + when (row.stage) {
                                    "Stage 1" -> "⚡"
                                    "Stage 2" -> "✔"
                                    else -> "❌"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                        }

                        // Mini delete button
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Delete entry",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable {
                                    rawInputsList = rawInputsList.filterNot { it.first == row.labor }
                                }
                                .padding(4.dp)
                        )
                    }
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                }
            }
        }
    }
}
