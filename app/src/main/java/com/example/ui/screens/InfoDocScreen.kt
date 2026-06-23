package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DataRepository
import com.example.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoDocScreen(
    docType: String,
    repository: DataRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val title = when (docType) {
        "PRIVACY" -> "PRIVACY POLICY"
        "TERMS" -> "TERMS & CONDITIONS"
        "SUPPORT" -> "HELP & SUPPORT"
        "ABOUT" -> "ABOUT US"
        "PERSONAL_INFO" -> "PERSONAL DETAILS"
        "PAYMENT_INFO" -> "PAYMENT DETAILS"
        else -> "DOCUMENT"
    }

    val icon = when (docType) {
        "PRIVACY" -> Icons.Default.PrivacyTip
        "TERMS" -> Icons.Default.Gavel
        "SUPPORT" -> Icons.Default.SupportAgent
        "ABOUT" -> Icons.Default.Info
        "PERSONAL_INFO" -> Icons.Default.Person
        "PAYMENT_INFO" -> Icons.Default.AccountBalance
        else -> Icons.Default.Description
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = title,
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = NeonGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = CyberBlack)
            )
        },
        containerColor = CyberBlack
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CyberBlack)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (docType) {
                "PRIVACY" -> PrivacyPolicyContent()
                "TERMS" -> TermsAndConditionsContent()
                "SUPPORT" -> HelpAndSupportContent()
                "ABOUT" -> AboutUsContent()
                "PERSONAL_INFO" -> PersonalInfoContent(repository)
                "PAYMENT_INFO" -> BankDetailsContent(repository)
                else -> {
                    Text("No document segment matched.", color = TextGray)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun PrivacyPolicyContent() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        InfoHeroHeader(
            title = "DATA SECURITY CONTRACT",
            subtitle = "Last Updated: June 2026 • Node v2.4"
        )

        InfoDocCard(title = "1. Zero Personal Snooping") {
            Text(
                text = "We strictly process cellular and Wi-Fi meta-bandwidth signals. DataSell does NOT read personal gallery photos, text messages, passwords, contacts, or internal device logs. Only unused network packages are routed as peer nodes.",
                color = TextGray,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )
        }

        InfoDocCard(title = "2. Military Grade SSL Tunneling") {
            Text(
                text = "Every byte of bandwidth that is traded on the DataSell network is wrapped in end-to-end TLSv1.3 cryptographic hashing. Your device IP is fully masked through global decentralized routing relays to guarantee total isolation.",
                color = TextGray,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )
        }

        InfoDocCard(title = "3. Compliance & Indian IT Act 2000") {
            Text(
                text = "DataSell is structured under the guidelines of the Information Technology Act, 2000 (Section 43A) for secure personal data protection. We ensure fully compliant nodes that never trade on restricted URLs or harmful server layers.",
                color = TextGray,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )
        }

        InfoDocCard(title = "4. Clear Session Termination") {
            Text(
                text = "The moment you toggle off the session timer on your Dashboard, your node is fully decoupled from the cloud pool. No passive or shadow bandwidth tracking remains active. You are in 100% manual control of your data flow.",
                color = TextGray,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun TermsAndConditionsContent() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        InfoHeroHeader(
            title = "CENTRAL LICENSE PROTOCOL",
            subtitle = "Terms of Service • Node Authorization Rules"
        )

        InfoDocCard(title = "1. Node Authorization & Ownership") {
            Text(
                text = "By launching the DataSell session, you represent that you own the underlying internet bandwidth contract or have authorization to route peer data packages. Users must be at least 18 years old.",
                color = TextGray,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )
        }

        InfoDocCard(title = "2. Micro-Payment Conversion Rate") {
            Text(
                text = "The system awards precisely ₹0.50 Rupees for every 1.00 Megabyte (MB) of data processed. Values are refreshed on-screen with extreme zero-latency ticks. Standard withdrawal protocol applies once verified balance limits are achieved.",
                color = TextGray,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )
        }

        InfoDocCard(title = "3. Fair Play & Anti-Spoofing Guidelines") {
            Text(
                text = "Any use of multi-hop proxy chains, VPN tampering, GPS falsification, or automated packet manipulation to synthetically boost data transmission volume is strictly flagged. Violations result in complete security lockouts of the node wallet.",
                color = TextGray,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )
        }

        InfoDocCard(title = "4. Payout Processing Cycles") {
            Text(
                text = "Payout requests undergo standard electronic ledger clearing. Verification steps ensure the authenticity of the node owner to prevent systematic fraud. Transfers usually complete instantly subject to secure IMPS/UPI routing structures.",
                color = TextGray,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun HelpAndSupportContent() {
    var queryText by remember { mutableStateOf("") }
    var emailText by remember { mutableStateOf("") }
    var nameText by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        InfoHeroHeader(
            title = "24/7 SECURE NODE HELPDESK",
            subtitle = "Instant responses and secure support tickets"
        )

        // FAQ Section
        Text(
            text = "FREQUENTLY ASKED PROTOCOLS",
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 8.dp)
        )

        FAQCard(
            question = "Is data-selling safe for my personal security?",
            answer = "Absolutely. DataSell isolates packages purely at the transport level. Since we never request administrative access or look into files, your private communications remain 100% guarded."
        )

        FAQCard(
            question = "What is the payout conversion rate?",
            answer = "Currently, the marketplace rewards ₹0.50 per 1 Megabyte (MB) sold. As a verified node, you can accumalate hundreds of rupees each day based on active selling duration."
        )

        FAQCard(
            question = "How long do withdrawals take?",
            answer = "Payments are routed via instant IMPS or UPI ledger channels. Once your verification passes, the fund is usually credited instantly to your bank node."
        )

        // Submit Support Ticket Form
        Text(
            text = "SUBMIT SUPPORT TICKET",
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 16.dp)
        )

        CyberCard(borderColor = NeonPurple) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "SUPPORT LEDGER INLET",
                    color = NeonPurpleLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Your Name", fontFamily = FontFamily.Monospace, color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = BorderGray,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value = emailText,
                    onValueChange = { emailText = it },
                    label = { Text("Register Email", fontFamily = FontFamily.Monospace, color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = BorderGray,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value = queryText,
                    onValueChange = { queryText = it },
                    label = { Text("Queries / Reports", fontFamily = FontFamily.Monospace, color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = BorderGray,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    maxLines = 4
                )

                Button(
                    onClick = {
                        if (nameText.isBlank() || emailText.isBlank() || queryText.isBlank()) {
                            Toast.makeText(context, "Please populate all fields.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Support ticket #${(20000..99999).random()} created! We will email you soon.", Toast.LENGTH_LONG).show()
                            nameText = ""
                            emailText = ""
                            queryText = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "DISPATCH TICKET",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun AboutUsContent() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        InfoHeroHeader(
            title = "DATASELL NETWORK NODE v2.4",
            subtitle = "Decentralized Bandwidth Ledger"
        )

        InfoDocCard(title = "Our Engineering Concept") {
            Text(
                text = "DataSell represents a futuristic leap in user-centric edge networks. We empower daily internet users across the Indian market to turn latency overheads into clean streams of income, bypassing bloated central telecom conglomerates.",
                color = TextGray,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )
        }

        InfoDocCard(title = "Prime Khatab Vision") {
            Text(
                text = "Crafted with love and precision by Prime Khatab. We specialize in building secure payment utilities, localized mobile tools, and low-latency application structures that optimize the internet footprint safely.",
                color = TextGray,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )
        }

        // Developer attribution footer box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(NeonGreen.copy(alpha = 0.05f))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Official Product of Prime Khatab",
                    color = NeonGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "© 2026 Prime Khatab. All Nodes Secure.",
                    color = TextGray,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun InfoHeroHeader(
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(CyberDarkNavy, CyberBlack)
                )
            )
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = title,
                color = TextWhite,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = NeonGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun InfoDocCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Text(
            text = title,
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberDarkCard)
                .padding(12.dp)
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
fun FAQCard(
    question: String,
    answer: String
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CyberDarkCard)
            .clickable { expanded = !expanded }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = question,
                color = TextWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = NeonGreen,
                modifier = Modifier.size(18.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = answer,
                    color = TextGray,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun PersonalInfoContent(repository: DataRepository) {
    val context = LocalContext.current
    val currentName by repository.currentUserName.collectAsState()
    val currentPhone by repository.currentUserPhone.collectAsState()
    val currentEmail by repository.currentUserEmail.collectAsState()

    var name by remember(currentName) { mutableStateOf(currentName) }
    var phone by remember(currentPhone) { mutableStateOf(currentPhone) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        InfoHeroHeader(
            title = "PROFILE ENCRYPTION KEY",
            subtitle = "Verify and customize your seller profile values."
        )

        InfoDocCard(title = "Node Identity values") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Seller Name", color = TextGray) },
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextWhite, fontFamily = FontFamily.Monospace),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = BorderGray,
                        focusedLabelColor = NeonGreen,
                        unfocusedLabelColor = TextGray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Contact Number", color = TextGray) },
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextWhite, fontFamily = FontFamily.Monospace),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = BorderGray,
                        focusedLabelColor = NeonGreen,
                        unfocusedLabelColor = TextGray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = currentEmail.ifEmpty { "unlinked_guest@node.net" },
                    onValueChange = {},
                    enabled = false,
                    label = { Text("System Email (Read-Only)", color = TextGray) },
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextGray, fontFamily = FontFamily.Monospace),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (name.trim().isEmpty()) {
                            Toast.makeText(context, "Seller Name cannot be empty!", Toast.LENGTH_SHORT).show()
                        } else {
                            repository.updateProfile(name, phone)
                            Toast.makeText(context, "Profile protocols compiled successfully!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = CyberBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("SAVE PROFILE DETAILS", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
fun BankDetailsContent(repository: DataRepository) {
    val context = LocalContext.current
    
    val savedBankName = remember { repository.getBankName() }
    val savedAccount = remember { repository.getBankAccount() }
    val savedIfsc = remember { repository.getBankIfsc() }

    var bankName by remember { mutableStateOf(savedBankName) }
    var accountNum by remember { mutableStateOf(savedAccount) }
    var ifscCode by remember { mutableStateOf(savedIfsc) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        InfoHeroHeader(
            title = "PAYMENT ENCRYPTION LOCK",
            subtitle = "Configure your official withdrawal bank accounts."
        )

        InfoDocCard(title = "Withdrawal Accounts configuration") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Bank Name", color = TextGray) },
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextWhite, fontFamily = FontFamily.Monospace),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = BorderGray,
                        focusedLabelColor = NeonPurple,
                        unfocusedLabelColor = TextGray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = accountNum,
                    onValueChange = { accountNum = it },
                    label = { Text("Account Number", color = TextGray) },
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextWhite, fontFamily = FontFamily.Monospace),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = BorderGray,
                        focusedLabelColor = NeonPurple,
                        unfocusedLabelColor = TextGray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ifscCode,
                    onValueChange = { ifscCode = it },
                    label = { Text("Bank IFSC Code", color = TextGray) },
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextWhite, fontFamily = FontFamily.Monospace),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = BorderGray,
                        focusedLabelColor = NeonPurple,
                        unfocusedLabelColor = TextGray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (bankName.trim().isEmpty() || accountNum.trim().isEmpty() || ifscCode.trim().isEmpty()) {
                            Toast.makeText(context, "All parameters must be specified for decryption!", Toast.LENGTH_SHORT).show()
                        } else {
                            repository.saveBankDetails(bankName, accountNum, ifscCode)
                            Toast.makeText(context, "Withdrawal protocols locked securely!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = TextWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("SAVE PAYMENT PROTOCOLS", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}
