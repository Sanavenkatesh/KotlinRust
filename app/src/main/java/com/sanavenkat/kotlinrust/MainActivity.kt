package com.sanavenkat.kotlinrust

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sanavenkat.kotlinrust.ui.theme.KotlinRustTheme
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KotlinRustTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorScreen(
                        modifier = Modifier.padding(innerPadding),
                        onAdd = { a, b -> NativeCalculator.add(a, b) },
                        onSubtract = { a, b -> NativeCalculator.subtract(a, b) },
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(
    modifier: Modifier = Modifier,
    onAdd: (Double, Double) -> Double = NativeCalculator::add,
    onSubtract: (Double, Double) -> Double = NativeCalculator::subtract,
) {
    var firstInput by rememberSaveable { mutableStateOf("") }
    var secondInput by rememberSaveable { mutableStateOf("") }
    var resultText by rememberSaveable { mutableStateOf<String?>(null) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    fun calculate(operation: (Double, Double) -> Double) {
        val first = firstInput.trim().toDoubleOrNull()
        val second = secondInput.trim().toDoubleOrNull()
        if (first == null || second == null) {
            errorMessage = "Please enter valid numbers."
            resultText = null
            return
        }
        errorMessage = null
        try {
            resultText = formatNumber(operation(first, second))
        } catch (_: UnsatisfiedLinkError) {
            resultText = null
            errorMessage = "Native library 'calculator' could not be loaded."
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Calculator",
            style = MaterialTheme.typography.headlineMedium,
        )

        OutlinedTextField(
            value = firstInput,
            onValueChange = { firstInput = it },
            label = { Text("First number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = secondInput,
            onValueChange = { secondInput = it },
            label = { Text("Second number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = { calculate(onAdd) },
                modifier = Modifier.weight(1f),
            ) {
                Text("Add (+)")
            }
            Button(
                onClick = { calculate(onSubtract) },
                modifier = Modifier.weight(1f),
            ) {
                Text("Subtract (−)")
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Result",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = resultText ?: "—",
                    style = MaterialTheme.typography.headlineLarge,
                )
            }
        }
    }
}

private fun formatNumber(value: Double): String {
    val normalized = if (value == 0.0) 0.0 else value
    return if (normalized.isFinite() && normalized % 1.0 == 0.0 && abs(normalized) < 1e15) {
        normalized.toLong().toString()
    } else {
        normalized.toString()
    }
}

@Preview(showBackground = true)
@Composable
private fun CalculatorScreenPreview() {
    KotlinRustTheme {
        CalculatorScreen(
            onAdd = { a, b -> a + b },
            onSubtract = { a, b -> a - b },
        )
    }
}

