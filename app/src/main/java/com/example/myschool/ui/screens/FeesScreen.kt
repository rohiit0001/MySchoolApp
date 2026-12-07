package com.example.myschool.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myschool.data.local.entity.FeeEntity
import com.example.myschool.ui.viewmodel.FeesViewModel
import kotlin.random.Random

@Composable
fun FeesScreen(
    viewModel: FeesViewModel,
    userRole: String = "ADMIN",
    studentName: String? = null
) {
    val context = LocalContext.current
    val allFees by viewModel.fees.collectAsState()
    var selectedFilter by remember { mutableStateOf("ALL") }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedFeeForPayment by remember { mutableStateOf<FeeEntity?>(null) }
    var completedPaymentReceipt by remember { mutableStateOf<String?>(null) }

    // If student, filter exclusively to logged-in student's fee record
    val fees = if (userRole == "STUDENT" && !studentName.isNullOrEmpty()) {
        allFees.filter { it.studentName.contains(studentName.split(" ").first(), ignoreCase = true) }
    } else {
        allFees
    }

    val totalCollected = fees.sumOf { it.paidAmount }
    val totalOutstanding = fees.sumOf { (it.totalFee - it.paidAmount).coerceAtLeast(0.0) }
    val pendingCount = fees.count { it.status != "PAID" }

    val filteredFees = when (selectedFilter) {
        "PENDING" -> fees.filter { it.status == "PENDING" }
        "PARTIAL" -> fees.filter { it.status == "PARTIAL" }
        "PAID" -> fees.filter { it.status == "PAID" }
        else -> fees
    }

    Scaffold(
        floatingActionButton = {
            if (userRole == "ADMIN") {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Fee Record")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (userRole == "STUDENT") "My Fee Statement & Online Payment" else "Fee Directory & Dues Overview",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Paid Amount", style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = "₹${totalCollected.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                OutlinedCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Balance Due", style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = "₹${totalOutstanding.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                OutlinedCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Status", style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = if (pendingCount > 0) "Dues Pending" else "Up to Date",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (pendingCount > 0) MaterialTheme.colorScheme.error else Color(0xFF2E7D32)
                        )
                    }
                }
            }

            if (userRole != "STUDENT") {
                Spacer(modifier = Modifier.height(12.dp))

                // Filter Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ALL", "PENDING", "PARTIAL", "PAID").forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredFees.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No fee records found.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    filteredFees.forEach { fee ->
                        item(key = fee.id) {
                            FeeItemCard(
                                fee = fee,
                                userRole = userRole,
                                onRecordPayment = { selectedFeeForPayment = fee },
                                onDelete = { viewModel.deleteFee(fee) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddFeeDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, className, total, paid, dueDate ->
                viewModel.addOrUpdateFee(0L, name, className, total, paid, dueDate)
                showAddDialog = false
            }
        )
    }

    if (userRole == "STUDENT") {
        selectedFeeForPayment?.let { fee ->
            OnlinePaymentDialog(
                fee = fee,
                userRole = userRole,
                onDismiss = { selectedFeeForPayment = null },
                onPaymentSuccess = { paymentAmount, txnId ->
                    viewModel.updatePayment(fee, paymentAmount)
                    selectedFeeForPayment = null
                    completedPaymentReceipt = txnId
                    Toast.makeText(context, "Online Payment Successful! Txn ID: $txnId", Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    completedPaymentReceipt?.let { txnId ->
        AlertDialog(
            onDismissRequest = { completedPaymentReceipt = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("Fee Payment Successful!") },
            text = {
                Column {
                    Text("Your payment has been successfully recorded.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Transaction Reference ID:", style = MaterialTheme.typography.labelMedium)
                    Text(txnId, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = {
                Button(onClick = { completedPaymentReceipt = null }) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
fun FeeItemCard(
    fee: FeeEntity,
    userRole: String,
    onRecordPayment: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = when (fee.status) {
        "PAID" -> Color(0xFF2E7D32)
        "PARTIAL" -> Color(0xFFE65100)
        else -> MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = fee.studentName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${fee.className} • Due: ${fee.dueDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = fee.status,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }

                    if (userRole == "ADMIN") {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Record",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Paid: ₹${fee.paidAmount.toInt()} / Total: ₹${fee.totalFee.toInt()}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    val remaining = (fee.totalFee - fee.paidAmount).coerceAtLeast(0.0)
                    if (remaining > 0) {
                        Text(
                            text = "Balance Due: ₹${remaining.toInt()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // PAY FEE BUTTON ONLY VISIBLE FOR STUDENT PORTAL
                if (fee.status != "PAID" && userRole == "STUDENT") {
                    Button(
                        onClick = onRecordPayment,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payment,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pay Fee Online",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnlinePaymentDialog(
    fee: FeeEntity,
    userRole: String,
    onDismiss: () -> Unit,
    onPaymentSuccess: (Double, String) -> Unit
) {
    val remaining = (fee.totalFee - fee.paidAmount).coerceAtLeast(0.0)
    var payAmountText by remember { mutableStateOf(remaining.toInt().toString()) }
    var selectedMethod by remember { mutableStateOf("UPI") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Online Fee Gateway") },
        text = {
            Column {
                Text(
                    text = "Student: ${fee.studentName} (${fee.className})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Total Outstanding Balance: ₹${remaining.toInt()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Select Payment Option:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { selectedMethod = "UPI" }) {
                    RadioButton(selected = selectedMethod == "UPI", onClick = { selectedMethod = "UPI" })
                    Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("UPI (GPay / PhonePe / Paytm / BHIM)", style = MaterialTheme.typography.bodyMedium)
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { selectedMethod = "CARD" }) {
                    RadioButton(selected = selectedMethod == "CARD", onClick = { selectedMethod = "CARD" })
                    Icon(imageVector = Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Debit / Credit Card", style = MaterialTheme.typography.bodyMedium)
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { selectedMethod = "BANK" }) {
                    RadioButton(selected = selectedMethod == "BANK", onClick = { selectedMethod = "BANK" })
                    Icon(imageVector = Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Net Banking", style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = payAmountText,
                    onValueChange = { payAmountText = it },
                    label = { Text("Payment Amount (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = payAmountText.toDoubleOrNull() ?: 0.0
                    if (amount > 0) {
                        val randomTxn = "TXN-${Random.nextInt(100000, 999999)}"
                        onPaymentSuccess(amount, randomTxn)
                    }
                },
                enabled = (payAmountText.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Text("Proceed to Pay ₹${payAmountText}")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddFeeDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double, Double, String) -> Unit
) {
    var studentName by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("Grade 10") }
    var totalFee by remember { mutableStateOf("") }
    var paidAmount by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("Dec 15, 2026") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Student Fee Record") },
        text = {
            Column {
                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it },
                    label = { Text("Student Name *") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text("Class / Grade *") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = totalFee,
                    onValueChange = { totalFee = it },
                    label = { Text("Total Fee (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = paidAmount,
                    onValueChange = { paidAmount = it },
                    label = { Text("Initial Paid Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due Date *") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val total = totalFee.toDoubleOrNull() ?: 0.0
                    val paid = paidAmount.toDoubleOrNull() ?: 0.0
                    if (studentName.isNotBlank() && total > 0) {
                        onConfirm(studentName, className, total, paid, dueDate)
                    }
                },
                enabled = studentName.isNotBlank() && (totalFee.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
