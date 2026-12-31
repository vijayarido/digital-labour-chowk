package `in`.digitallabourchowk.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.digitallabourchowk.app.core.data.SupabaseAuthRepository
import `in`.digitallabourchowk.app.core.data.AuthSession
import `in`.digitallabourchowk.app.core.data.SecureSessionStore
import kotlinx.coroutines.launch

class AuthActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessionStore = SecureSessionStore(this)
        setContent {
            var checkingSession by remember { mutableStateOf(true) }
            val repository = remember { SupabaseAuthRepository() }
            LaunchedEffect(Unit) {
                val saved = sessionStore.load()
                if (saved != null) {
                    repository.refreshSession(saved.refreshToken).onSuccess { refreshed ->
                        sessionStore.save(refreshed)
                        openMarketplace()
                    }.onFailure {
                        sessionStore.clear()
                        checkingSession = false
                    }
                } else {
                    checkingSession = false
                }
            }
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF155EEF), secondary = Color(0xFFFF7A36))) {
                if (checkingSession) {
                    Surface(Modifier.fillMaxSize(), color = Color(0xFFF4F7FC)) {
                        Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    }
                } else {
                    PhoneOtpScreen(
                        onAuthenticated = { session ->
                            sessionStore.save(session)
                            openMarketplace()
                        }
                    )
                }
            }
        }
    }

    private fun openMarketplace() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}

@Composable
private fun PhoneOtpScreen(onAuthenticated: (AuthSession) -> Unit) {
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val repository = remember { SupabaseAuthRepository() }
    val navy = Color(0xFF123B78)
    val orange = Color(0xFFFF7A36)

    Surface(Modifier.fillMaxSize(), color = Color(0xFFF4F7FC)) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(82.dp).background(Color(0xFFFFF0C2), RoundedCornerShape(26.dp)), contentAlignment = Alignment.Center) {
                Text("काम", color = navy, fontWeight = FontWeight.Black, fontSize = 25.sp)
            }
            Spacer(Modifier.height(18.dp))
            Text("Digital Labour Chowk", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = navy)
            Text("लेबर चौक अब सड़क पर नहीं, फोन में!", color = Color(0xFF667085), fontSize = 13.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(if (otpSent) "मोबाइल OTP सत्यापित करें" else "मोबाइल नंबर से शुरू करें", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = navy)
                    Text(if (otpSent) "आपके मोबाइल पर आया 6 अंकों का OTP डालें।" else "अपना 10 अंकों का भारतीय मोबाइल नंबर डालें।", color = Color(0xFF667085), fontSize = 13.sp)
                    OutlinedTextField(
                        value = phone, onValueChange = { phone = it.filter(Char::isDigit).take(10); message = "" },
                        modifier = Modifier.fillMaxWidth(), label = { Text("मोबाइल नंबर") }, prefix = { Text("+91 ") },
                        singleLine = true, enabled = !otpSent && !busy, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    if (otpSent) {
                        OutlinedTextField(
                            value = otp, onValueChange = { otp = it.filter(Char::isDigit).take(6); message = "" },
                            modifier = Modifier.fillMaxWidth(), label = { Text("6 अंकों का OTP") },
                            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                    if (message.isNotBlank()) Text(message, color = if (message.startsWith("सफल")) Color(0xFF16803C) else MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    Button(
                        onClick = {
                            scope.launch {
                                busy = true
                                message = ""
                                if (!otpSent) {
                                    repository.sendPhoneOtp(phone).onSuccess {
                                        otpSent = true
                                        message = "OTP भेजने का अनुरोध सफल हुआ।"
                                    }.onFailure { message = it.message ?: "OTP भेजने में समस्या हुई।" }
                                } else {
                                    repository.verifyPhoneOtp(phone, otp).onSuccess {
                                        message = "सफल! लॉगिन हो गया।"
                                        onAuthenticated(it)
                                    }.onFailure { message = it.message ?: "OTP सत्यापित नहीं हुआ।" }
                                }
                                busy = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        enabled = !busy && if (otpSent) otp.length == 6 else phone.length == 10,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = orange)
                    ) {
                        if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text(if (otpSent) "OTP सत्यापित करें" else "OTP भेजें", fontWeight = FontWeight.Bold)
                    }
                    if (otpSent) TextButton(onClick = { otpSent = false; otp = ""; message = "" }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("नंबर बदलें") }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("आपकी जानकारी सुरक्षित रखने के लिए OTP आवश्यक है।", color = Color(0xFF667085), fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}
