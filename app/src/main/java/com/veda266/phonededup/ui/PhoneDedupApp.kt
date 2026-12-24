package com.veda266.phonededup.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.veda266.phonededup.AppUiState
import com.veda266.phonededup.MainViewModel
import com.veda266.phonededup.domain.isLikelySpam

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneDedupApp(
    viewModel: MainViewModel,
    onRequestPermissions: () -> Unit,
    onRequestCallScreeningRole: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var number by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("Telemarketing") }
    var reasonMenuOpen by remember { mutableStateOf(false) }
    val reasons = listOf("Telemarketing", "Scam", "Robocall", "Harassment", "Unwanted call")
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    MaterialTheme {
        Scaffold(
            topBar = { TopAppBar(title = { Text("PhoneDedup") }) },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Community protection", style = MaterialTheme.typography.titleMedium)
                        Text("Report unwanted calls and check a number before returning the call.")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = onRequestPermissions) { Text("Phone access") }
                            TextButton(onClick = onRequestCallScreeningRole) { Text("Call screening") }
                        }
                    }
                }
                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Phone number") },
                    singleLine = true
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { viewModel.lookup(number) }, modifier = Modifier.weight(1f), enabled = !state.isLoading) { Text("Check number") }
                    Button(onClick = { viewModel.report(number, reason) }, modifier = Modifier.weight(1f), enabled = !state.isLoading) { Text("Report spam") }
                }
                TextButton(onClick = { reasonMenuOpen = true }) { Text("Reason: $reason") }
                DropdownMenu(expanded = reasonMenuOpen, onDismissRequest = { reasonMenuOpen = false }) {
                    reasons.forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { reason = item; reasonMenuOpen = false }) }
                }
                if (state.isLoading) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                ResultCard(state)
            }
        }
    }
}

@Composable
private fun ResultCard(state: AppUiState) {
    val result = state.lookupResult ?: return
    val likelySpam = isLikelySpam(result.reportCount)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (likelySpam) "Likely spam" else "No strong spam signal", style = MaterialTheme.typography.titleMedium)
            Text(state.normalizedNumber.ifEmpty { result.number })
            Text("Community reports: ${result.reportCount}")
            result.reasons.toSortedMap().forEach { (name, count) -> Text("$name: $count") }
        }
    }
}
