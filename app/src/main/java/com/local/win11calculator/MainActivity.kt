package com.local.win11calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.win11calculator.model.AngleUnit
import com.local.win11calculator.model.BinaryOperator
import com.local.win11calculator.model.CalculatorAction
import com.local.win11calculator.model.CalculatorMode
import com.local.win11calculator.model.CalculatorState
import com.local.win11calculator.model.ProgrammerBase
import com.local.win11calculator.model.ProgrammerWordSize
import com.local.win11calculator.model.ThemePreference
import com.local.win11calculator.model.UnitCategory
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            Win11CalculatorTheme(state.themePreference) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground
                ) {
                    CalculatorApp(state = state, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun Win11CalculatorTheme(
    themePreference: ThemePreference,
    content: @Composable () -> Unit
) {
    val dark = when (themePreference) {
        ThemePreference.System -> androidx.compose.foundation.isSystemInDarkTheme()
        ThemePreference.Light -> false
        ThemePreference.Dark -> true
    }
    val colors = if (dark) {
        darkColorScheme(
            primary = Color(0xFF60CDFF),
            onPrimary = Color(0xFF00364F),
            surface = Color(0xFF202020),
            onSurface = Color(0xFFF3F3F3),
            background = Color(0xFF1B1B1B),
            onBackground = Color(0xFFF3F3F3),
            surfaceVariant = Color(0xFF2B2B2B),
            onSurfaceVariant = Color(0xFFD8D8D8)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF0067C0),
            onPrimary = Color.White,
            surface = Color(0xFFF7F7F7),
            onSurface = Color(0xFF1A1A1A),
            background = Color(0xFFF3F3F3),
            onBackground = Color(0xFF1A1A1A),
            surfaceVariant = Color(0xFFECECEC),
            onSurfaceVariant = Color(0xFF505050)
        )
    }
    MaterialTheme(colorScheme = colors, typography = MaterialTheme.typography, content = content)
}

@Composable
private fun CalculatorApp(
    state: CalculatorState,
    viewModel: CalculatorViewModel
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val wide = maxWidth >= 720.dp
        if (wide) {
            Row(Modifier.fillMaxSize()) {
                ModeRail(state.mode, viewModel::setMode)
                CalculatorContent(state, viewModel, Modifier.weight(1f))
            }
        } else {
            Scaffold(
                bottomBar = { ModeBar(state.mode, viewModel::setMode) },
                containerColor = MaterialTheme.colorScheme.background
            ) { padding ->
                CalculatorContent(state, viewModel, Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun CalculatorContent(
    state: CalculatorState,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val compactShell = maxHeight < 560.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (compactShell) 8.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactShell) 6.dp else 10.dp)
        ) {
            AppHeader(state, viewModel, compact = compactShell)
            val screenModifier = Modifier
                .weight(1f)
                .fillMaxWidth()
            when (state.mode) {
                CalculatorMode.Standard -> StandardScientificScreen(state, viewModel, scientific = false, modifier = screenModifier)
                CalculatorMode.Scientific -> StandardScientificScreen(state, viewModel, scientific = true, modifier = screenModifier)
                CalculatorMode.Programmer -> ProgrammerScreen(state, viewModel, modifier = screenModifier)
                CalculatorMode.Date -> DateScreen(state, viewModel, modifier = screenModifier)
                CalculatorMode.Converter -> ConverterScreen(state, viewModel, modifier = screenModifier)
            }
        }
    }
}

@Composable
private fun AppHeader(state: CalculatorState, viewModel: CalculatorViewModel, compact: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            state.mode.title,
            fontSize = if (compact) 20.sp else 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(state.themePreference.title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            IconButton(onClick = {
                val next = when (state.themePreference) {
                    ThemePreference.System -> ThemePreference.Light
                    ThemePreference.Light -> ThemePreference.Dark
                    ThemePreference.Dark -> ThemePreference.System
                }
                viewModel.setTheme(next)
            }) {
                Icon(Icons.Outlined.WbSunny, contentDescription = "切换主题")
            }
        }
    }
}

@Composable
private fun ModeRail(selected: CalculatorMode, onSelected: (CalculatorMode) -> Unit) {
    NavigationRail(
        modifier = Modifier.fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Spacer(Modifier.height(12.dp))
        modeItems().forEach { item ->
            NavigationRailItem(
                selected = selected == item.mode,
                onClick = { onSelected(item.mode) },
                icon = { Icon(item.icon, contentDescription = item.mode.title) },
                label = { Text(item.mode.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
        }
    }
}

@Composable
private fun ModeBar(selected: CalculatorMode, onSelected: (CalculatorMode) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
        modeItems().forEach { item ->
            NavigationBarItem(
                selected = selected == item.mode,
                onClick = { onSelected(item.mode) },
                icon = { Icon(item.icon, contentDescription = item.mode.title) },
                label = { Text(item.mode.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
        }
    }
}

private data class ModeItem(val mode: CalculatorMode, val icon: ImageVector)

private fun modeItems() = listOf(
    ModeItem(CalculatorMode.Standard, Icons.Outlined.Calculate),
    ModeItem(CalculatorMode.Scientific, Icons.Outlined.Functions),
    ModeItem(CalculatorMode.Programmer, Icons.Outlined.Code),
    ModeItem(CalculatorMode.Date, Icons.Outlined.CalendarMonth),
    ModeItem(CalculatorMode.Converter, Icons.Outlined.SwapHoriz)
)

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun StandardScientificScreen(
    state: CalculatorState,
    viewModel: CalculatorViewModel,
    scientific: Boolean,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val compact = maxHeight < 620.dp
        val veryCompact = maxHeight < 430.dp
        val keyHeight = when {
            veryCompact -> 34.dp
            compact -> 42.dp
            else -> 56.dp
        }
        val spacing = when {
            veryCompact -> 4.dp
            compact -> 6.dp
            else -> 8.dp
        }
        val scrollState = rememberScrollState()
        val contentModifier = if (compact) {
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        } else {
            Modifier.fillMaxSize()
        }

        Column(contentModifier, verticalArrangement = Arrangement.spacedBy(spacing)) {
            DisplayPanel(state, compact = compact, veryCompact = veryCompact)
            if (scientific) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(if (veryCompact) 2.dp else 4.dp)
                ) {
                    AngleUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = state.angleUnit == unit,
                            onClick = { viewModel.dispatch(CalculatorAction.SetAngleUnit(unit)) },
                            label = { Text(unit.title) }
                        )
                    }
                    ScientificFunctionButton("sin", compact) { viewModel.dispatch(CalculatorAction.Unary("sin")) }
                    ScientificFunctionButton("cos", compact) { viewModel.dispatch(CalculatorAction.Unary("cos")) }
                    ScientificFunctionButton("tan", compact) { viewModel.dispatch(CalculatorAction.Unary("tan")) }
                    ScientificFunctionButton("log", compact) { viewModel.dispatch(CalculatorAction.Unary("log")) }
                    ScientificFunctionButton("ln", compact) { viewModel.dispatch(CalculatorAction.Unary("ln")) }
                    ScientificFunctionButton("x!", compact) { viewModel.dispatch(CalculatorAction.Unary("factorial")) }
                    ScientificFunctionButton("π", compact) { viewModel.dispatch(CalculatorAction.Input("pi")) }
                    ScientificFunctionButton("e", compact) { viewModel.dispatch(CalculatorAction.Input("e")) }
                    ScientificFunctionButton("^", compact) { viewModel.dispatch(CalculatorAction.Input("^")) }
                }
            }
            MemoryRow(state, viewModel, compact = compact)
            val rows = listOf(
                listOf("C", "CE", "⌫", "÷"),
                listOf("x²", "√x", "1/x", "×"),
                listOf("7", "8", "9", "-"),
                listOf("4", "5", "6", "+"),
                listOf("1", "2", "3", "="),
                listOf("+/-", "0", ".", "%")
            )
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { label ->
                        CalculatorKey(
                            label = label,
                            modifier = Modifier
                                .weight(1f)
                                .height(keyHeight),
                            emphasis = label == "=",
                            compact = compact,
                            onClick = { handleStandardKey(label, viewModel) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DisplayPanel(
    state: CalculatorState,
    compact: Boolean = false,
    veryCompact: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    when {
                        veryCompact -> 6.dp
                        compact -> 10.dp
                        else -> 16.dp
                    }
                ),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = state.expression.ifBlank { " " },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = if (veryCompact) 12.sp else 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = state.display,
                fontSize = when {
                    veryCompact -> 24.sp
                    compact -> 30.sp
                    else -> 40.sp
                },
                lineHeight = when {
                    veryCompact -> 28.sp
                    compact -> 34.sp
                    else -> 44.sp
                },
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End,
                maxLines = if (veryCompact) 1 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            if (state.history.isNotEmpty() && !veryCompact) {
                Spacer(Modifier.height(if (compact) 4.dp else 8.dp))
                state.history.take(if (compact) 1 else 3).forEach { entry ->
                    Text(
                        text = "${entry.expression} = ${entry.result}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
private fun MemoryRow(
    state: CalculatorState,
    viewModel: CalculatorViewModel,
    compact: Boolean = false
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("MC", "MR", "M+", "M-").forEach { label ->
            TextButton(
                onClick = {
                    when (label) {
                        "MC" -> viewModel.memoryClear()
                        "MR" -> viewModel.memoryRecall()
                        "M+" -> viewModel.memoryAdd()
                        "M-" -> viewModel.memorySubtract()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(if (compact) 32.dp else 44.dp)
                    .defaultMinSize(minWidth = 1.dp, minHeight = 1.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    label,
                    fontSize = if (compact) 14.sp else 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Text(
            text = "M=${state.memory.stripTrailingZeros().toPlainString()}",
            modifier = Modifier
                .weight(1.5f)
                .align(Alignment.CenterVertically),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = if (compact) 14.sp else 16.sp
        )
    }
}

private fun handleStandardKey(label: String, viewModel: CalculatorViewModel) {
    when (label) {
        "C" -> viewModel.dispatch(CalculatorAction.Clear)
        "CE" -> viewModel.dispatch(CalculatorAction.ClearEntry)
        "⌫" -> viewModel.dispatch(CalculatorAction.Backspace)
        "=" -> viewModel.dispatch(CalculatorAction.Evaluate)
        "+/-" -> viewModel.dispatch(CalculatorAction.ToggleSign)
        "%" -> viewModel.dispatch(CalculatorAction.Percent)
        "÷" -> viewModel.dispatch(CalculatorAction.Input("/"))
        "×" -> viewModel.dispatch(CalculatorAction.Input("*"))
        "x²" -> viewModel.dispatch(CalculatorAction.Unary("square"))
        "√x" -> viewModel.dispatch(CalculatorAction.Unary("sqrt"))
        "1/x" -> viewModel.dispatch(CalculatorAction.Unary("reciprocal"))
        else -> viewModel.dispatch(CalculatorAction.Input(label))
    }
}

@Composable
private fun ScientificFunctionButton(
    label: String,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .height(if (compact) 34.dp else 40.dp)
            .defaultMinSize(minWidth = 1.dp, minHeight = 1.dp),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = if (compact) 10.dp else 16.dp, vertical = 0.dp)
    ) {
        Text(
            label,
            maxLines = 1,
            color = MaterialTheme.colorScheme.primary,
            fontSize = if (compact) 14.sp else 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CalculatorKey(
    label: String,
    modifier: Modifier,
    emphasis: Boolean = false,
    enabled: Boolean = true,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val colors = if (emphasis) {
        ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    } else {
        ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
        )
    }
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minWidth = 1.dp, minHeight = 1.dp),
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = colors,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = if (compact) 4.dp else 8.dp, vertical = 0.dp)
    ) {
        Text(
            label,
            fontSize = if (compact) 15.sp else 18.sp,
            fontWeight = if (emphasis) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun ProgrammerScreen(
    state: CalculatorState,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val programmer = state.programmerState
    BoxWithConstraints(modifier.fillMaxSize()) {
        val compact = maxHeight < 620.dp
        val veryCompact = maxHeight < 430.dp
        val keyHeight = when {
            veryCompact -> 34.dp
            compact -> 38.dp
            else -> 52.dp
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(if (veryCompact) 4.dp else if (compact) 6.dp else 8.dp)
        ) {
            Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)) {
                Column(
                    Modifier.padding(if (veryCompact) 6.dp else if (compact) 10.dp else 14.dp),
                    verticalArrangement = Arrangement.spacedBy(if (veryCompact) 3.dp else 6.dp)
                ) {
                    Text(
                        programmer.inputText,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        fontSize = if (veryCompact) 22.sp else if (compact) 28.sp else 36.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = if (veryCompact) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    viewModel.programmerBaseValues().forEach { (base, value) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(base.title, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            Text(value, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ProgrammerBase.entries.forEach { base ->
                    FilterChip(
                        selected = programmer.base == base,
                        onClick = { viewModel.programmerBase(base) },
                        label = { Text(base.title) }
                    )
                }
                ProgrammerWordSize.entries.forEach { size ->
                    FilterChip(
                        selected = programmer.wordSize == size,
                        onClick = { viewModel.programmerWordSize(size) },
                        label = { Text(size.title) }
                    )
                }
            }
            Text(
                text = viewModel.programmerBits().joinToString(" "),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(BinaryOperator.And, BinaryOperator.Or, BinaryOperator.Xor, BinaryOperator.Lsh, BinaryOperator.Rsh).forEach { op ->
                    CalculatorKey(
                        label = op.symbol,
                        modifier = Modifier
                            .weight(1f)
                            .height(if (veryCompact) 32.dp else if (compact) 36.dp else 44.dp),
                        compact = compact,
                        onClick = { viewModel.programmerOperation(op) }
                    )
                }
            }
            val rows = listOf(
                listOf("A", "B", "C", "CE"),
                listOf("D", "E", "F", "⌫"),
                listOf("7", "8", "9", "="),
                listOf("4", "5", "6", "0"),
                listOf("1", "2", "3", "0")
            )
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { label ->
                        val digit = label.singleOrNull()
                        val enabled = digit == null || label in listOf("CE", "⌫", "=") ||
                            programmer.base.radix > (digit.digitToIntOrNull(16) ?: 99)
                        CalculatorKey(
                            label = label,
                            modifier = Modifier
                                .weight(1f)
                                .height(keyHeight),
                            emphasis = label == "=",
                            enabled = enabled,
                            compact = compact,
                            onClick = {
                                when (label) {
                                    "CE" -> viewModel.programmerClear()
                                    "⌫" -> viewModel.programmerBackspace()
                                    "=" -> viewModel.programmerEvaluate()
                                    else -> label.firstOrNull()?.let(viewModel::programmerDigit)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConverterScreen(
    state: CalculatorState,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val converter = state.converterState
    val units = viewModel.unitsFor(converter.category, converter.currencyRate)
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DropdownField(
            label = "类别",
            value = converter.category.title,
            options = UnitCategory.entries.map { it.title },
            onSelected = { title ->
                UnitCategory.entries.firstOrNull { it.title == title }?.let(viewModel::setConverterCategory)
            }
        )
        OutlinedTextField(
            value = converter.input,
            onValueChange = viewModel::setConverterInput,
            label = { Text("输入") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (converter.category == UnitCategory.Currency) {
            OutlinedTextField(
                value = converter.currencyRate,
                onValueChange = viewModel::setCurrencyRate,
                label = { Text("手动汇率：1 美元 = 多少人民币") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DropdownField(
                label = "从",
                value = converter.fromUnit,
                options = units.map { it.name },
                modifier = Modifier.weight(1f),
                onSelected = viewModel::setConverterFrom
            )
            DropdownField(
                label = "到",
                value = converter.toUnit,
                options = units.map { it.name },
                modifier = Modifier.weight(1f),
                onSelected = viewModel::setConverterTo
            )
        }
        Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(18.dp)) {
                Text("结果", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(converter.result, fontSize = 36.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun DropdownField(
    label: String,
    value: String,
    options: List<String>,
    modifier: Modifier = Modifier,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun DateScreen(
    state: CalculatorState,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val dateState = state.dateState
    var startText by remember(dateState.startDate) { mutableStateOf(dateState.startDate.toString()) }
    var endText by remember(dateState.endDate) { mutableStateOf(dateState.endDate.toString()) }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("日期差", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = startText,
                    onValueChange = {
                        startText = it
                        it.toLocalDateOrNull()?.let(viewModel::setStartDate)
                    },
                    label = { Text("开始日期 YYYY-MM-DD") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = endText,
                    onValueChange = {
                        endText = it
                        it.toLocalDateOrNull()?.let(viewModel::setEndDate)
                    },
                    label = { Text("结束日期 YYYY-MM-DD") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(dateState.differenceText, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("日期加减", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = dateState.offsetDays,
                    onValueChange = viewModel::setOffsetDays,
                    label = { Text("天数，可输入负数") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(dateState.offsetResultText, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun String.toLocalDateOrNull(): LocalDate? = runCatching { LocalDate.parse(this) }.getOrNull()
