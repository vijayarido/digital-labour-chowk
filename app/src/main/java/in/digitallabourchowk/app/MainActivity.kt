package `in`.digitallabourchowk.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF101820)
private val Gold = Color(0xFFFFC857)
private val jobs = listOf("घर की पेंटिंग • वांकानेर • ₹700–900/दिन", "ईंट और प्लास्टर • राजकोट • ₹850–1,000/दिन", "इलेक्ट्रिशियन • मोरबी • ₹600–800/दिन", "टाइल फिटिंग • वांकानेर • ₹900–1,200/दिन")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { App() } }
}

@Composable fun App() {
    var role by remember { mutableStateOf("Worker") }
    var page by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Gold)) {
        Scaffold(containerColor = Color(0xFFF4F5F7), topBar = {
            Column(Modifier.fillMaxWidth().background(Navy).padding(18.dp)) {
                Text("DIGITAL LABOUR CHOWK", color = Gold, fontWeight = FontWeight.Black, fontSize = 20.sp)
                Text("काम • हुनर • सम्मान", color = Color.White)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Worker", "Employer").forEach { TextButton(onClick = { role = it }) { Text(it, color = if (role == it) Gold else Color.White) } }
                }
            }
        }, bottomBar = {
            NavigationBar { listOf("Home", "Jobs", "Post", "Workers", "Profile").forEach { item -> NavigationBarItem(selected = page == item, onClick = { page = item }, icon = { Text(when(item){"Home"->"⌂";"Jobs"->"▤";"Post"->"＋";"Workers"->"♙";else->"●"}) }, label = { Text(item) }) } }
        }) { pad ->
            Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
                Text(when(page){"Home"->"नमस्ते! आज काम खोजें";"Jobs"->"उपलब्ध काम";"Post"->"नया काम पोस्ट करें";"Workers"->"कुशल कारीगर खोजें";else->"आपकी प्रोफाइल"}, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
                Spacer(Modifier.height(12.dp))
                when(page) {
                    "Home", "Jobs" -> {
                        OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text("काम या हुनर खोजें") }, singleLine = true)
                        Spacer(Modifier.height(12.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) { items(jobs.filter { it.contains(query, true) }) { job -> Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Column(Modifier.padding(16.dp)) { Text(job, color = Navy, fontWeight = FontWeight.SemiBold); Spacer(Modifier.height(8.dp)); Button(onClick = {}) { Text(if (role == "Worker") "काम के लिए संपर्क करें" else "विवरण देखें") } } } } }
                    }
                    "Post" -> { var title by remember { mutableStateOf("") }; var location by remember { mutableStateOf("") }; var pay by remember { mutableStateOf("") }; OutlinedTextField(title,{title=it},Modifier.fillMaxWidth(),label={Text("काम का नाम")}); OutlinedTextField(location,{location=it},Modifier.fillMaxWidth(),label={Text("स्थान")}); OutlinedTextField(pay,{pay=it},Modifier.fillMaxWidth(),label={Text("मजदूरी")}); Button(onClick={page="Jobs"},Modifier.padding(top=12.dp)) { Text("डेमो पोस्ट सेव करें") } }
                    "Workers" -> listOf("Ramesh Parmar • Mason • 8 साल • ★ 4.9", "Imran Sheikh • Electrician • 5 साल • ★ 4.8", "Mahesh Rathod • Painter • 6 साल • ★ 4.7").forEach { Card(Modifier.fillMaxWidth().padding(bottom=8.dp)) { Text(it, Modifier.padding(16.dp)) } }
                    else -> Text("Worker और Employer के लिए प्रोफाइल डेमो। OTP और Sign in अगले अपडेट में जोड़े जाएंगे।")
                }
            }
        }
    }
}
