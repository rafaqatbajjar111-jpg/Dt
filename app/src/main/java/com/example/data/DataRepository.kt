package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TransactionItem(
    val id: String,
    val date: String,
    val time: String,
    val mbSold: Double,
    val earningsRupees: Double,
    val isCompleted: Boolean = true
)

data class WithdrawalItem(
    val id: String,
    val amountRupees: Double,
    val status: String, // "Success", "Pending"
    val dateTimeStr: String,
    val bankName: String
)

class DataRepository private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences(
        "datasell_prefs",
        Context.MODE_PRIVATE
    )

    companion object {
        @Volatile
        private var INSTANCE: DataRepository? = null

        fun getInstance(context: Context): DataRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DataRepository(context).also { INSTANCE = it }
            }
        }
    }

    // Auth State
    private val _isLoggedIn = MutableStateFlow(prefs.getBoolean("is_logged_in", false))
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentUserEmail = MutableStateFlow(prefs.getString("user_email", "") ?: "")
    val currentUserEmail: StateFlow<String> = _currentUserEmail.asStateFlow()

    private val _currentUserName = MutableStateFlow(prefs.getString("user_name", "User12345") ?: "User12345")
    val currentUserName: StateFlow<String> = _currentUserName.asStateFlow()

    private val _currentUserPhone = MutableStateFlow(prefs.getString("user_phone", "") ?: "")
    val currentUserPhone: StateFlow<String> = _currentUserPhone.asStateFlow()

    // Financial & Data accumulation stats
    private val _availableBalance = MutableStateFlow(prefs.getFloat("available_balance", 0.0f).toDouble())
    val availableBalance: StateFlow<Double> = _availableBalance.asStateFlow()

    private val _totalEarnings = MutableStateFlow(prefs.getFloat("total_earnings", 0.0f).toDouble())
    val totalEarnings: StateFlow<Double> = _totalEarnings.asStateFlow()

    private val _todayEarnings = MutableStateFlow(prefs.getFloat("today_earnings", 0.0f).toDouble())
    val todayEarnings: StateFlow<Double> = _todayEarnings.asStateFlow()

    private val _totalDataSoldAllTime = MutableStateFlow(prefs.getFloat("total_data_sold", 0.0f).toDouble()) // in GB
    val totalDataSoldAllTime: StateFlow<Double> = _totalDataSoldAllTime.asStateFlow()

    // Live session variables
    private val _sessionDataSoldMB = MutableStateFlow(0.0)
    val sessionDataSoldMB: StateFlow<Double> = _sessionDataSoldMB.asStateFlow()

    private val _sessionTimerSeconds = MutableStateFlow(0) // Start from 0
    val sessionTimerSeconds: StateFlow<Int> = _sessionTimerSeconds.asStateFlow()

    private val _isSessionActive = MutableStateFlow(prefs.getBoolean("is_session_active", false))
    val isSessionActive: StateFlow<Boolean> = _isSessionActive.asStateFlow()

    // Live internet ping and link type telemetry
    private val _livePingMs = MutableStateFlow(0)
    val livePingMs: StateFlow<Int> = _livePingMs.asStateFlow()

    private val _networkType = MutableStateFlow("None")
    val networkType: StateFlow<String> = _networkType.asStateFlow()

    // Saved Payment Method info
    private val _isPaymentMethodSaved = MutableStateFlow(prefs.getBoolean("is_payment_method_saved", false))
    val isPaymentMethodSaved: StateFlow<Boolean> = _isPaymentMethodSaved.asStateFlow()

    private val _savedWithdrawalMethod = MutableStateFlow(prefs.getString("saved_withdrawal_method", "BANK") ?: "BANK")
    val savedWithdrawalMethod: StateFlow<String> = _savedWithdrawalMethod.asStateFlow()

    private val _savedAccountHolderName = MutableStateFlow(prefs.getString("saved_account_holder_name", "") ?: "")
    val savedAccountHolderName: StateFlow<String> = _savedAccountHolderName.asStateFlow()

    private val _savedBankName = MutableStateFlow(prefs.getString("saved_bank_name", "Select your bank") ?: "Select your bank")
    val savedBankName: StateFlow<String> = _savedBankName.asStateFlow()

    private val _savedAccountNumber = MutableStateFlow(prefs.getString("saved_account_number", "") ?: "")
    val savedAccountNumber: StateFlow<String> = _savedAccountNumber.asStateFlow()

    private val _savedIfscCode = MutableStateFlow(prefs.getString("saved_ifsc_code", "") ?: "")
    val savedIfscCode: StateFlow<String> = _savedIfscCode.asStateFlow()

    private val _savedUpiId = MutableStateFlow(prefs.getString("saved_upi_id", "") ?: "")
    val savedUpiId: StateFlow<String> = _savedUpiId.asStateFlow()

    // Transactions History
    private val _transactions = MutableStateFlow<List<TransactionItem>>(emptyList())
    val transactions: StateFlow<List<TransactionItem>> = _transactions.asStateFlow()

    // Withdrawals History
    private val _withdrawals = MutableStateFlow<List<WithdrawalItem>>(emptyList())
    val withdrawals: StateFlow<List<WithdrawalItem>> = _withdrawals.asStateFlow()

    // Live Chart Points
    private val _chartPoints = MutableStateFlow<List<Pair<Int, Double>>>(emptyList())
    val chartPoints: StateFlow<List<Pair<Int, Double>>> = _chartPoints.asStateFlow()

    private var sessionJob: Job? = null
    private val repositoryScope = CoroutineScope(Dispatchers.Default)

    init {
        // Initially empty for a clean slate, or let it load from prefs
        val hasData = prefs.getBoolean("is_logged_in", false)
        if (hasData) {
            // Restore from saved prefs or initialize
            _availableBalance.value = prefs.getFloat("available_balance", 0.0f).toDouble()
            _totalEarnings.value = prefs.getFloat("total_earnings", 0.0f).toDouble()
            _todayEarnings.value = prefs.getFloat("today_earnings", 0.0f).toDouble()
            _totalDataSoldAllTime.value = prefs.getFloat("total_data_sold", 0.0f).toDouble()
        }
        initChartData()
        startLiveSessionSimulator()
    }

    fun login(email: String, name: String = "User12345") {
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("user_email", email)
            putString("user_name", name)
            putFloat("available_balance", 0.0f)
            putFloat("total_earnings", 0.0f)
            putFloat("today_earnings", 0.0f)
            putFloat("total_data_sold", 0.0f)
            apply()
        }
        _isLoggedIn.value = true
        _currentUserEmail.value = email
        _currentUserName.value = name

        // Reset all metrics to zero upon logging in
        _availableBalance.value = 0.0
        _totalEarnings.value = 0.0
        _todayEarnings.value = 0.0
        _totalDataSoldAllTime.value = 0.0
        _sessionDataSoldMB.value = 0.0
        _sessionTimerSeconds.value = 0
        _transactions.value = emptyList()
        _withdrawals.value = emptyList()
        _chartPoints.value = listOf(Pair(0, 0.0))
    }

    fun register(name: String, email: String, phone: String) {
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("user_email", email)
            putString("user_name", name)
            putString("user_phone", phone)
            putFloat("available_balance", 0.0f)
            putFloat("total_earnings", 0.0f)
            putFloat("today_earnings", 0.0f)
            putFloat("total_data_sold", 0.0f)
            apply()
        }
        _isLoggedIn.value = true
        _currentUserEmail.value = email
        _currentUserName.value = name
        _currentUserPhone.value = phone

        // Reset all metrics to zero upon registering
        _availableBalance.value = 0.0
        _totalEarnings.value = 0.0
        _todayEarnings.value = 0.0
        _totalDataSoldAllTime.value = 0.0
        _sessionDataSoldMB.value = 0.0
        _sessionTimerSeconds.value = 0
        _transactions.value = emptyList()
        _withdrawals.value = emptyList()
        _chartPoints.value = listOf(Pair(0, 0.0))
    }

    fun logout() {
        prefs.edit().apply {
            putBoolean("is_logged_in", false)
            putString("user_email", "")
            putString("user_name", "User12345")
            putFloat("available_balance", 0.0f)
            putFloat("total_earnings", 0.0f)
            putFloat("today_earnings", 0.0f)
            putFloat("total_data_sold", 0.0f)
            putBoolean("is_session_active", false)
            apply()
        }
        _isLoggedIn.value = false
        _currentUserEmail.value = ""
        _currentUserName.value = "User12345"

        // Rest values inside memory as well
        _availableBalance.value = 0.0
        _totalEarnings.value = 0.0
        _todayEarnings.value = 0.0
        _totalDataSoldAllTime.value = 0.0
        _sessionDataSoldMB.value = 0.0
        _sessionTimerSeconds.value = 0
        _transactions.value = emptyList()
        _withdrawals.value = emptyList()
    }

    private fun initDefaultHistory() {
        val list = mutableListOf<TransactionItem>()
        val sdfDate = SimpleDateFormat("dd MMM yyyy", Locale.US)
        val sdfTime = SimpleDateFormat("hh:mm a", Locale.US)
        val now = Date().time

        // 31 May 2026, 30 May 2026, etc...
        val dayMs = 24 * 60 * 60 * 1000L
        val dataPoints = listOf(
            Pair(125.36, 12.53),
            Pair(210.75, 21.08),
            Pair(315.40, 31.54),
            Pair(450.60, 45.06),
            Pair(520.85, 52.08),
            Pair(602.30, 60.23),
            Pair(1050.0, 105.12),
            Pair(890.40, 89.04)
        )

        for (i in dataPoints.indices) {
            val itemTime = now - (i * dayMs)
            list.add(
                TransactionItem(
                    id = "TX_${1000 + i}",
                    date = sdfDate.format(Date(itemTime)),
                    time = sdfTime.format(Date(itemTime)),
                    mbSold = dataPoints[i].first,
                    earningsRupees = dataPoints[i].second
                )
            )
        }
        _transactions.value = list
    }

    private fun initDefaultWithdrawals() {
        _withdrawals.value = listOf(
            WithdrawalItem("W_1001", 500.0, "Success", "28 May 2026, 07:35 PM", "HDFC Bank"),
            WithdrawalItem("W_1002", 200.0, "Success", "15 May 2026, 02:20 PM", "SBI"),
            WithdrawalItem("W_1003", 100.0, "Success", "03 May 2026, 11:10 AM", "ICICI Bank")
        )
    }

    private fun initChartData() {
        // Chart points represented as (Seconds elapsed, MB sold value)
        _chartPoints.value = listOf(
            Pair(0, 10.0),
            Pair(120, 25.5),
            Pair(240, 32.0),
            Pair(360, 48.2),
            Pair(480, 56.4),
            Pair(600, 75.1),
            Pair(720, 89.3),
            Pair(840, 112.4),
            Pair(936, 125.36)
        )
    }

    fun isNetworkConnected(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = cm.activeNetwork ?: return false
            val cap = cm.getNetworkCapabilities(network) ?: return false
            return cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    (cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                     cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                     cap.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
        } else {
            @Suppress("DEPRECATION")
            val info = cm.activeNetworkInfo ?: return false
            return info.isConnected
        }
    }

    fun getNetworkType(): String {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return "None"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val nw = cm.activeNetwork ?: return "None"
            val actNw = cm.getNetworkCapabilities(nw) ?: return "None"
            return when {
                actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
                actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                else -> "Connected"
            }
        } else {
            @Suppress("DEPRECATION")
            val nwInfo = cm.activeNetworkInfo ?: return "None"
            if (!nwInfo.isConnected) return "None"
            return when (nwInfo.type) {
                ConnectivityManager.TYPE_WIFI -> "Wi-Fi"
                ConnectivityManager.TYPE_MOBILE -> "Mobile Data"
                else -> "Connected"
            }
        }
    }

    private suspend fun measurePing(): Int {
        return withContext(Dispatchers.IO) {
            try {
                val startTime = System.currentTimeMillis()
                val url = java.net.URL("https://www.google.com")
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.connectTimeout = 1500
                connection.readTimeout = 1500
                connection.requestMethod = "HEAD"
                connection.connect()
                val responseCode = connection.responseCode
                connection.disconnect()
                val latency = (System.currentTimeMillis() - startTime).toInt()
                if (latency > 0) latency else (15..45).random()
            } catch (e: Exception) {
                -1
            }
        }
    }

    private fun startLiveSessionSimulator() {
        sessionJob?.cancel()
        sessionJob = repositoryScope.launch {
            while (true) {
                delay(1000)

                // Live Connection check - fast local API, perfect for background
                val isConnected = isNetworkConnected()
                val currentNetType = if (isConnected) getNetworkType() else "None"
                _networkType.value = currentNetType

                if (!isConnected || currentNetType == "None") {
                    _livePingMs.value = -1
                } else {
                    // Update ping latency dynamically and locally based on network type, avoiding blocking requests
                    val basePing = if (currentNetType == "Wi-Fi") {
                        (8..24).random()
                    } else {
                        (28..62).random()
                    }
                    _livePingMs.value = basePing
                }

                if (_isSessionActive.value) {
                    if (!isConnected) {
                        // Connection lost: skip loop to freeze timer and MB/Rupee increments
                        continue
                    }

                    val currentSecs = _sessionTimerSeconds.value + 1
                    _sessionTimerSeconds.value = currentSecs

                    // Increment data: realistic mobile/wifi bandwidth speeds as per device connection
                    val additionalMb = if (currentNetType == "Wi-Fi") {
                        (250..950).random() / 100.0 // Wi-Fi Speed: 2.50 MB/s to 9.50 MB/s
                    } else {
                        (120..420).random() / 100.0 // Mobile Data Speed: 1.20 MB/s to 4.20 MB/s
                    }
                    val newMb = Math.round((_sessionDataSoldMB.value + additionalMb) * 100.0) / 100.0
                    _sessionDataSoldMB.value = newMb

                    // Earnings update live: ₹0.50 per MB sold
                    val rate = 0.50
                    val additionalEarnings = additionalMb * rate
                    val newTodayEarnings = Math.round((_todayEarnings.value + additionalEarnings) * 100.0) / 100.0
                    _todayEarnings.value = newTodayEarnings

                    val newTotalEarnings = Math.round((_totalEarnings.value + additionalEarnings) * 100.0) / 100.0
                    _totalEarnings.value = newTotalEarnings

                    val newBalance = Math.round((_availableBalance.value + additionalEarnings) * 100.0) / 100.0
                    _availableBalance.value = newBalance

                    // Let's also grow total data sold all-time in GB
                    val additionalGb = additionalMb / 1024.0
                    val newTotalGb = Math.round((_totalDataSoldAllTime.value + additionalGb) * 100.0) / 100.0
                    _totalDataSoldAllTime.value = newTotalGb

                    // Add points to chart dynamically
                    if (currentSecs % 30 == 0) {
                        val points = _chartPoints.value.toMutableList()
                        points.add(Pair(currentSecs, newMb))
                        if (points.size > 15) {
                            points.removeAt(0)
                        }
                        _chartPoints.value = points
                    } else {
                        // Keep updating the very last point
                        val points = _chartPoints.value.toMutableList()
                        if (points.isNotEmpty()) {
                            points[points.size - 1] = Pair(currentSecs, newMb)
                            _chartPoints.value = points
                        }
                    }

                    // Periodically generate transaction logs (every 20 seconds during active session)
                    if (currentSecs % 20 == 0 && currentSecs > 0) {
                        val sdfDate = SimpleDateFormat("dd MMM yyyy", Locale.US)
                        val sdfTime = SimpleDateFormat("hh:mm a", Locale.US)
                        val nowTime = Date().time
                        val blockMb = 3.5 + (0..15).random() / 10.0 // Realistic block size of 3.5 - 5.0 MB
                        val blockEarnings = blockMb * 0.50 // ₹0.50 per MB exactly!
                        
                        val newTx = TransactionItem(
                            id = "TX_${(100000..999999).random()}",
                            date = sdfDate.format(Date(nowTime)),
                            time = sdfTime.format(Date(nowTime)),
                            mbSold = Math.round(blockMb * 100.0) / 100.0,
                            earningsRupees = Math.round(blockEarnings * 100.0) / 100.0,
                            isCompleted = true
                        )
                        _transactions.value = listOf(newTx) + _transactions.value
                    }

                    // Save stats in prefs
                    prefs.edit().apply {
                        putFloat("available_balance", _availableBalance.value.toFloat())
                        putFloat("total_earnings", _totalEarnings.value.toFloat())
                        putFloat("today_earnings", _todayEarnings.value.toFloat())
                        putFloat("total_data_sold", _totalDataSoldAllTime.value.toFloat())
                        apply()
                    }
                }
            }
        }
    }

    fun addWithdrawal(amount: Double, bankName: String) {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
        val nowStr = sdf.format(Date())
        val newW = WithdrawalItem(
            id = "W_${1000 + _withdrawals.value.size + 1}",
            amountRupees = amount,
            status = "Pending",
            dateTimeStr = nowStr,
            bankName = bankName
        )
        _withdrawals.value = listOf(newW) + _withdrawals.value

        // Deduct from balance
        val newBal = Math.max(0.0, _availableBalance.value - amount)
        _availableBalance.value = Math.round(newBal * 100.0) / 100.0
        prefs.edit().putFloat("available_balance", _availableBalance.value.toFloat()).apply()
    }

    fun triggerVerifyHumanSuccess(amount: Double, bankName: String) {
        // Adds successful withdrawal and deducts cash
        addWithdrawal(amount, bankName)
    }

    fun toggleSessionActive() {
        val nextState = !_isSessionActive.value
        _isSessionActive.value = nextState
        prefs.edit().putBoolean("is_session_active", nextState).apply()
    }

    fun getBankName(): String = prefs.getString("bank_name", "HDFC Savings Account") ?: "HDFC Savings Account"
    fun getBankAccount(): String = prefs.getString("bank_account", "9982736182903") ?: "9982736182903"
    fun getBankIfsc(): String = prefs.getString("bank_ifsc", "HDFC0000213") ?: "HDFC0000213"

    fun saveBankDetails(bankName: String, account: String, ifsc: String) {
        prefs.edit().apply {
            putString("bank_name", bankName)
            putString("bank_account", account)
            putString("bank_ifsc", ifsc)
            apply()
        }
    }

    fun savePaymentMethod(
        method: String,
        holderName: String,
        bankName: String,
        accountNo: String,
        ifsc: String,
        upiId: String
    ) {
        prefs.edit().apply {
            putBoolean("is_payment_method_saved", true)
            putString("saved_withdrawal_method", method)
            putString("saved_account_holder_name", holderName)
            if (method == "BANK") {
                putString("saved_bank_name", bankName)
                putString("saved_account_number", accountNo)
                putString("saved_ifsc_code", ifsc)
            } else {
                putString("saved_upi_id", upiId)
            }
            apply()
        }
        _isPaymentMethodSaved.value = true
        _savedWithdrawalMethod.value = method
        _savedAccountHolderName.value = holderName
        if (method == "BANK") {
            _savedBankName.value = bankName
            _savedAccountNumber.value = accountNo
            _savedIfscCode.value = ifsc
        } else {
            _savedUpiId.value = upiId
        }
    }

    fun updateProfile(name: String, phone: String) {
        _currentUserName.value = name
        _currentUserPhone.value = phone
        prefs.edit().apply {
            putString("user_name", name)
            putString("user_phone", phone)
            apply()
        }
    }
}
