package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DataRepository
import com.example.data.WithdrawalItem
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawScreen(
    repository: DataRepository,
    onNavigateToHistory: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Repo states
    val availableBalance by repository.availableBalance.collectAsState()
    val totalEarnings by repository.totalEarnings.collectAsState()
    val withdrawals by repository.withdrawals.collectAsState()

    val isPaymentMethodSaved by repository.isPaymentMethodSaved.collectAsState()
    val savedWithdrawalMethod by repository.savedWithdrawalMethod.collectAsState()
    val savedAccountHolderName by repository.savedAccountHolderName.collectAsState()
    val savedBankName by repository.savedBankName.collectAsState()
    val savedAccountNumber by repository.savedAccountNumber.collectAsState()
    val savedIfscCode by repository.savedIfscCode.collectAsState()
    val savedUpiId by repository.savedUpiId.collectAsState()

    // Form inputs state
    var withdrawalMethod by remember { mutableStateOf("BANK") } // "BANK" or "UPI"
    var accountHolderName by remember { mutableStateOf("") }
    var selectedBank by remember { mutableStateOf("Select your bank") }
    var accountNumber by remember { mutableStateOf("") }
    var ifscCode by remember { mutableStateOf("") }
    var upiId by remember { mutableStateOf("") }
    var withdrawAmountStr by remember { mutableStateOf("") }

    // Preset values if saved
    LaunchedEffect(isPaymentMethodSaved, savedWithdrawalMethod, savedAccountHolderName, savedBankName, savedAccountNumber, savedIfscCode, savedUpiId) {
        if (isPaymentMethodSaved) {
            withdrawalMethod = savedWithdrawalMethod
            accountHolderName = savedAccountHolderName
            selectedBank = savedBankName
            accountNumber = savedAccountNumber
            ifscCode = savedIfscCode
            upiId = savedUpiId
        }
    }

    // Dropdown state
    var bankDropdownExpanded by remember { mutableStateOf(false) }
    val bankList = listOf("HDFC Bank", "State Bank of India (SBI)", "ICICI Bank", "Axis Bank", "Punjab National Bank (PNB)")

    // Quick select chips
    val quickAmounts = listOf("100", "200", "500", "1000", "2000")

    // Human verification bottom sheet state
    var showVerificationSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        // App bar
        CenterAlignedTopAppBar(
            title = {
                Text(
                    "Withdrawal",
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Monospace
                )
            },
            navigationIcon = {
                IconButton(onClick = { Toast.makeText(context, "Redirecting to Dashboard central nodes.", Toast.LENGTH_SHORT).show() }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = NeonGreen)
                }
            },
            actions = {
                IconButton(onClick = onNavigateToHistory) {
                    Icon(imageVector = Icons.Default.History, contentDescription = "Withdraw History", tint = TextWhite)
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = CyberBlack)
        )

        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top twin stats cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left: Available Balance
                    CyberCard(
                        modifier = Modifier.weight(1f),
                        borderColor = NeonGreen
                    ) {
                        Text(
                            text = "Available Balance",
                            color = TextGray,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = String.format(Locale.US, "₹%.2f", availableBalance),
                            color = NeonGreen,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Withdrawable",
                            color = NeonGreen.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Right: Total Earnings
                    CyberCard(
                        modifier = Modifier.weight(1f),
                        borderColor = NeonPurple
                    ) {
                        Text(
                            text = "Total Earnings",
                            color = TextGray,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = String.format(Locale.US, "₹%.2f", totalEarnings),
                            color = NeonPurpleLight,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "All Time",
                            color = NeonPurpleLight.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Withdrawal Method Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select Withdrawal Method",
                        color = TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Option 1: Bank Withdrawal
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CyberDarkCard)
                                .border(
                                    width = 1.5.dp,
                                    color = if (withdrawalMethod == "BANK") NeonGreen else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = !isPaymentMethodSaved) { withdrawalMethod = "BANK" }
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(NeonGreen.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccountBalance,
                                            contentDescription = null,
                                            tint = NeonGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (withdrawalMethod == "BANK") {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = NeonGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Bank Info",
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "To bank account",
                                    color = TextGray,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        // Option 2: UPI Withdrawal
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CyberDarkCard)
                                .border(
                                    width = 1.5.dp,
                                    color = if (withdrawalMethod == "UPI") NeonGreen else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = !isPaymentMethodSaved) { withdrawalMethod = "UPI" }
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(NeonPurple.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.QrCode,
                                            contentDescription = null,
                                            tint = NeonPurpleLight,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (withdrawalMethod == "UPI") {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = NeonGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "UPI Transfer",
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "To any UPI ID",
                                    color = TextGray,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    // Secure Tip Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (withdrawalMethod == "BANK") "Your money will be transferred securely to your bank account." else "Your money will be transferred securely to your UPI ID.",
                            color = TextGray,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Conditional Details Form Section (Bank vs UPI)
                if (withdrawalMethod == "BANK") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Bank Details",
                            color = TextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )

                        // Account holder
                        CyberTextField(
                            value = accountHolderName,
                            onValueChange = { accountHolderName = it },
                            label = "Account Holder Name",
                            placeholder = "Name as in passbook",
                            readOnly = isPaymentMethodSaved,
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = NeonGreen)
                            }
                        )

                        // Bank Name Dropdown field
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedBank,
                                onValueChange = {},
                                readOnly = true,
                                enabled = false, // Tap gesture captured by multiplier
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isPaymentMethodSaved) { bankDropdownExpanded = true },
                                label = { Text("Bank Name", color = TextGray, fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.AccountBalance, contentDescription = null, tint = NeonGreen)
                                },
                                trailingIcon = {
                                    if (!isPaymentMethodSaved) {
                                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = TextWhite)
                                    } else {
                                        Icon(imageVector = Icons.Default.Lock, contentDescription = "Locked", tint = NeonGreen, modifier = Modifier.size(16.dp))
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = if (selectedBank == "Select your bank") TextGray else TextWhite,
                                    disabledBorderColor = BorderGray,
                                    disabledLabelColor = TextGray,
                                    disabledLeadingIconColor = NeonGreen,
                                    disabledTrailingIconColor = if (isPaymentMethodSaved) NeonGreen else TextWhite
                                )
                            )

                            if (!isPaymentMethodSaved) {
                                DropdownMenu(
                                    expanded = bankDropdownExpanded,
                                    onDismissRequest = { bankDropdownExpanded = false },
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .background(CyberDarkCard)
                                ) {
                                    bankList.forEach { bank ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = bank,
                                                    color = TextWhite,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 14.sp
                                                )
                                            },
                                            onClick = {
                                                selectedBank = bank
                                                bankDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Account number
                        CyberTextField(
                            value = accountNumber,
                            onValueChange = { accountNumber = it },
                            label = "Account Number",
                            placeholder = "Enter complete ledger number",
                            readOnly = isPaymentMethodSaved,
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.CreditCard, contentDescription = null, tint = NeonGreen)
                            }
                        )

                        // IFSC Code with "Find IFSC" link
                        Box(modifier = Modifier.fillMaxWidth()) {
                            CyberTextField(
                                value = ifscCode,
                                onValueChange = { ifscCode = it.uppercase() },
                                label = "IFSC Code",
                                placeholder = "HDFC0XXXXXX",
                                readOnly = isPaymentMethodSaved,
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = null, tint = NeonGreen)
                                }
                            )

                            // Float IFSC helper link on the right of the input
                            if (!isPaymentMethodSaved) {
                                Text(
                                    text = "Find IFSC",
                                    color = NeonGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .padding(end = 12.dp, top = 8.dp)
                                        .clickable {
                                            Toast.makeText(context, "Redirecting to central IFSC databases.", Toast.LENGTH_SHORT).show()
                                        }
                                )
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "UPI Details",
                            color = TextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )

                        // Account holder / UPI Name
                        CyberTextField(
                            value = accountHolderName,
                            onValueChange = { accountHolderName = it },
                            label = "UPI Account Name",
                            placeholder = "Name as in UPI account",
                            readOnly = isPaymentMethodSaved,
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = NeonGreen)
                            }
                        )

                        // UPI ID
                        CyberTextField(
                            value = upiId,
                            onValueChange = { upiId = it },
                            label = "UPI ID",
                            placeholder = "username@bank or phone@upi",
                            readOnly = isPaymentMethodSaved,
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.QrCode, contentDescription = null, tint = NeonPurpleLight)
                            }
                        )
                    }
                }

                // One-Time Save Button / Locked State Badge Indicator
                Spacer(modifier = Modifier.height(4.dp))
                if (!isPaymentMethodSaved) {
                    CyberButton(
                        text = "Save Payment Method (One-Time)",
                        onClick = {
                            if (withdrawalMethod == "BANK") {
                                if (accountHolderName.isBlank() || selectedBank == "Select your bank" || accountNumber.isBlank() || ifscCode.isBlank()) {
                                    Toast.makeText(context, "Please configure your bank details completely first.", Toast.LENGTH_SHORT).show()
                                } else {
                                    repository.savePaymentMethod(
                                        method = "BANK",
                                        holderName = accountHolderName,
                                        bankName = selectedBank,
                                        accountNo = accountNumber,
                                        ifsc = ifscCode,
                                        upiId = ""
                                    )
                                    Toast.makeText(context, "Payment Method saved and locked successfully!", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                if (accountHolderName.isBlank() || upiId.isBlank() || !upiId.contains("@")) {
                                    Toast.makeText(context, "Please enter a valid UPI Account Name and UPI ID.", Toast.LENGTH_SHORT).show()
                                } else {
                                    repository.savePaymentMethod(
                                        method = "UPI",
                                        holderName = accountHolderName,
                                        bankName = "",
                                        accountNo = "",
                                        ifsc = "",
                                        upiId = upiId
                                    )
                                    Toast.makeText(context, "Payment Method saved and locked successfully!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        backgroundColor = NeonGreen
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonGreen.copy(alpha = 0.08f))
                            .border(1.dp, NeonGreen.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = NeonGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Payment details locked permanently for secure transfers.",
                            color = NeonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Withdrawal Amount Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Withdrawal Amount",
                        color = TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        CyberTextField(
                            value = withdrawAmountStr,
                            onValueChange = { withdrawAmountStr = it },
                            label = "Enter amount",
                            placeholder = "100",
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.CurrencyRupee, contentDescription = null, tint = NeonGreen)
                            }
                        )

                        Text(
                            text = "Min. ₹10",
                            color = NeonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 12.dp, top = 8.dp)
                        )
                    }

                    // 5 quick-select amount chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickAmounts.forEach { amount ->
                            val isSelected = withdrawAmountStr == amount
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) NeonGreen else CyberDarkCard)
                                    .clickable {
                                        withdrawAmountStr = amount
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "₹$amount",
                                    color = if (isSelected) CyberBlack else TextWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    // Processing time info
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp)) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = NeonPurpleLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Withdrawal will be processed within 24 hours.",
                            color = TextGray,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Primary Button: "Withdraw Now ->"
                CyberButton(
                    text = "Withdraw Now →",
                    onClick = {
                        // Check if payment method is saved first
                        if (!isPaymentMethodSaved) {
                            Toast.makeText(context, "Please save your payment method first to proceed.", Toast.LENGTH_LONG).show()
                            return@CyberButton
                        }

                        // Validation
                        val amt = withdrawAmountStr.toDoubleOrNull()
                        if (withdrawalMethod == "BANK") {
                            if (accountHolderName.isBlank() || selectedBank == "Select your bank" || accountNumber.isBlank() || ifscCode.isBlank()) {
                                Toast.makeText(context, "Please configure your bank details completely first.", Toast.LENGTH_SHORT).show()
                                return@CyberButton
                            }
                        } else {
                            if (accountHolderName.isBlank() || upiId.isBlank() || !upiId.contains("@")) {
                                Toast.makeText(context, "Please enter a valid UPI ID (e.g. name@upi).", Toast.LENGTH_SHORT).show()
                                return@CyberButton
                            }
                        }

                        if (amt == null || amt < 10) {
                            Toast.makeText(context, "Minimum withdrawal limit is ₹10.", Toast.LENGTH_SHORT).show()
                        } else if (amt > availableBalance) {
                            Toast.makeText(context, "Inadequate balance. Max withdrawable is ₹${String.format(Locale.US, "%.2f", availableBalance)}.", Toast.LENGTH_SHORT).show()
                        } else {
                            // Validation success, trigger the bottom sheet popup
                            showVerificationSheet = true
                        }
                    }
                )

                // Recent Withdrawals header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Withdrawals",
                        color = TextWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Text(
                        "View All",
                        color = NeonGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.clickable { onNavigateToHistory() }
                    )
                }

                // Listed withdrawal items
                withdrawals.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyberDarkCard)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(BorderGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = TextWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = String.format(Locale.US, "₹%.2f", item.amountRupees),
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = item.dateTimeStr,
                                    color = TextGray,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        // Status badge + Target Destination
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Status badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (item.status == "Success") StateSuccess.copy(alpha = 0.15f)
                                        else Color.Yellow.copy(alpha = 0.15f)
                                    )
                                    .padding(vertical = 2.dp, horizontal = 6.dp)
                            ) {
                                Text(
                                    text = item.status,
                                    color = if (item.status == "Success") StateSuccess else Color.Yellow,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "To: ${item.bankName.substringBefore(" ")} →",
                                color = TextGray,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }

            // HUMAN VERIFICATION SHEET (MODAL/POPUP OVERLAY)
            if (showVerificationSheet) {
                // Dimmed overlay background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.82f))
                        .clickable { showVerificationSheet = false }
                ) {
                    // Central/Bottom Modal panel
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .background(CyberDarkCard)
                            .clickable(enabled = false) {} // block click throughs
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Handle bar
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(BorderGray)
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Glowing Security Shield icon
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(NeonGreen.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = "Shield",
                                    tint = NeonGreen,
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                "Human Verification",
                                color = TextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "To protect your account and ensure security, please verify that you are human.",
                                color = TextGray,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Highlighted payment details card
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CyberBlack)
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1.2f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = NeonGreen,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Row {
                                            Text(
                                                "Please pay ",
                                                color = TextWhite,
                                                fontSize = 13.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                            Text(
                                                "₹49",
                                                color = NeonGreen,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                        Text(
                                            "Refundable automatically in 20 minutes.",
                                            color = TextGray,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }

                                Text(
                                    text = "₹49",
                                    color = NeonGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 28.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // THE SLIDE TO PAY SLIDER WIDGET (CRITICAL MATCH)
                            val coroutineScope = rememberCoroutineScope()
                            val dragOffsetAnim = remember { Animatable(0f) }
                            val maxDragDistanceDp = 200.dp
                            val maxDragDistancePx = with(LocalDensity.current) { maxDragDistanceDp.toPx() }
                            var isSlideUnlocked by remember { mutableStateOf(false) }

                            // Infinite transition for shimmer and glow animations on the fill line
                            val sliderInfiniteTransition = rememberInfiniteTransition(label = "slider_glow")
                            val sliderPulseOpacity by sliderInfiniteTransition.animateFloat(
                                initialValue = 0.5f,
                                targetValue = 1.0f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1000, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "slider_pulse"
                            )
                            val sliderShimmerOffset by sliderInfiniteTransition.animateFloat(
                                initialValue = -200f,
                                targetValue = 800f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1500, easing = LinearEasing),
                                    repeatMode = RepeatMode.Restart
                                ),
                                label = "slider_shimmer"
                            )

                            // Smooth animated drag distance
                            val dragOffsetDp = with(LocalDensity.current) { dragOffsetAnim.value.toDp() }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(BorderGray)
                                    .border(1.dp, NeonGreen.copy(alpha = 0.15f), RoundedCornerShape(28.dp)),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                // Progressive fill track that follows the slider thumb with glowing gradient + shimmer loading effect
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(dragOffsetDp + 24.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    NeonGreen.copy(alpha = 0.12f),
                                                    NeonGreen.copy(alpha = 0.7f * sliderPulseOpacity),
                                                    Color.White.copy(alpha = 0.4f),
                                                    NeonGreen.copy(alpha = 0.85f)
                                                ),
                                                startX = sliderShimmerOffset,
                                                endX = sliderShimmerOffset + 300f
                                            )
                                        )
                                )

                                // Background instruction text helper (fades out as slider moves forward)
                                val textAlpha = (1f - (dragOffsetAnim.value / maxDragDistancePx)).coerceIn(0.1f, 0.7f)
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Slide to Pay ₹49",
                                        color = TextWhite.copy(alpha = textAlpha),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                // Interactive sliding handle button (Green glowing orb with arrows)
                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset(dragOffsetAnim.value.roundToInt(), 0) }
                                        .size(48.dp)
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(NeonGreen, NeonGreen.copy(alpha = 0.8f))
                                            )
                                        )
                                        .pointerInput(isSlideUnlocked) {
                                            if (!isSlideUnlocked) {
                                                detectDragGestures(
                                                    onDragEnd = {
                                                        coroutineScope.launch {
                                                            if (dragOffsetAnim.value >= maxDragDistancePx * 0.82f) {
                                                                // Unlocked complete! Animate smoothly to absolute end
                                                                dragOffsetAnim.animateTo(maxDragDistancePx, tween(150))
                                                                isSlideUnlocked = true
                                                                showVerificationSheet = false
                                                                
                                                                // Trigger success withdrawal
                                                                val amountVal = withdrawAmountStr.toDoubleOrNull() ?: 100.0
                                                                val bName = if (withdrawalMethod == "BANK") selectedBank else "UPI ($upiId)"
                                                                repository.triggerVerifyHumanSuccess(amountVal, bName)
                                                                
                                                                Toast.makeText(context, "Slide Confirmed! Human verification complete. Withdrawal initiated successfully!", Toast.LENGTH_LONG).show()
                                                                withdrawAmountStr = ""
                                                            } else {
                                                                // Quick beautiful spring reset bounce
                                                                dragOffsetAnim.animateTo(
                                                                    targetValue = 0f,
                                                                    animationSpec = spring(
                                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                                        stiffness = Spring.StiffnessMediumLow
                                                                    )
                                                                )
                                                            }
                                                        }
                                                    },
                                                    onDrag = { change, dragAmount ->
                                                        change.consume()
                                                        coroutineScope.launch {
                                                            dragOffsetAnim.snapTo((dragOffsetAnim.value + dragAmount.x).coerceIn(0f, maxDragDistancePx))
                                                        }
                                                    }
                                                )
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardDoubleArrowRight,
                                        contentDescription = "Swipe arrow",
                                        tint = CyberBlack,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Secure padlock lock on right side
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "🔒",
                                    tint = if (isSlideUnlocked) NeonGreen else TextGray,
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .padding(end = 16.dp)
                                        .size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Auto refund info tip
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Payment is 100% secure and automatic refund in 20 minutes.",
                                    color = NeonGreen,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            // Three columns sub-statistics
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Sub stat 1
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Secure Payment", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text("100% Protected", color = TextGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                }
                                // Sub stat 2
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = NeonPurpleLight, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("20 Min Refund", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text("Automatic Refund", color = TextGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                }
                                // Sub stat 3
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Icon(imageVector = Icons.Default.AllInclusive, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Unlimited Withdraw", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text("After Verification", color = TextGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Trust tip
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = TextGray, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Your data & money are 100% safe with us.",
                                    color = TextGray,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
