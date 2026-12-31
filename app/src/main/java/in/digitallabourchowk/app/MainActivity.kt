package `in`.digitallabourchowk.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.foundation.Image
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import `in`.digitallabourchowk.app.core.data.DemoJob
import `in`.digitallabourchowk.app.core.data.DemoJobStore
import `in`.digitallabourchowk.app.core.data.ServiceCategoryCatalog
import `in`.digitallabourchowk.app.core.model.AppLanguage

private val Blue = Color(0xFF155EEF)
private val Navy = Color(0xFF123B78)
private val Orange = Color(0xFFFF7A36)
private val Yellow = Color(0xFFFFC857)
private val Canvas = Color(0xFFF4F7FC)
private val Ink = Color(0xFF182230)
private val Muted = Color(0xFF667085)

private enum class Role { WORKER, EMPLOYER }
private enum class Page { HOME, CATEGORIES, JOBS, POST, WORKERS, PROFILE, BOOKINGS, MESSAGES, PREMIUM, NOTIFICATIONS, ADMIN, HELP }

private fun tr(language: AppLanguage, hi: String, gu: String, en: String) = when (language) {
    AppLanguage.HINDI -> hi
    AppLanguage.GUJARATI -> gu
    AppLanguage.ENGLISH -> en
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MarketApp() }
    }
}

@Composable
private fun MarketApp() {
    var roleName by rememberSaveable { mutableStateOf(Role.WORKER.name) }
    var pageName by rememberSaveable { mutableStateOf(Page.HOME.name) }
    var languageName by rememberSaveable { mutableStateOf(AppLanguage.HINDI.name) }
    var search by rememberSaveable { mutableStateOf("") }
    var area by rememberSaveable { mutableStateOf("વાંકાનેર") }
    var categoryId by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val role = Role.valueOf(roleName)
    val page = Page.valueOf(pageName)
    val language = AppLanguage.valueOf(languageName)
    val jobs = remember { mutableStateListOf<DemoJob>().apply { addAll(DemoJobStore.load(context)) } }

    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, secondary = Orange, tertiary = Yellow, background = Canvas, surface = Color.White, onSurface = Ink)) {
        Scaffold(
            containerColor = Canvas,
            topBar = {
                Column(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painter = painterResource(id = R.drawable.ic_labour_chowk), contentDescription = "Digital Labour Chowk logo", modifier = Modifier.size(46.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("DIGITAL LABOUR CHOWK", color = Ink, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            Text("लेबर चौक अब सड़क पर नहीं, फोन में!", color = Muted, fontSize = 11.sp)
                        }
                        Surface(color = Color(0xFFFFF4D6), shape = CircleShape) {
                            IconButton(onClick = { pageName = Page.NOTIFICATIONS.name }) { Icon(Icons.Default.Category, contentDescription = "Notifications", tint = Navy) }
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color(0xFFF4F6FA), shape = RoundedCornerShape(28.dp)) {
                            Row(Modifier.padding(3.dp)) {
                                listOf(Role.WORKER, Role.EMPLOYER).forEach { item ->
                                    val label = if (item == Role.WORKER) tr(language, "कामगार", "કામદાર", "Worker") else tr(language, "काम देने वाला", "કામ આપનાર", "Employer")
                                    Surface(Modifier.clickable { roleName = item.name; pageName = Page.HOME.name }, color = if (role == item) Yellow else Color.Transparent, shape = RoundedCornerShape(22.dp)) {
                                        Text(label, Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = if (role == item) Navy else Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        listOf(AppLanguage.HINDI to "हि", AppLanguage.GUJARATI to "ગુ", AppLanguage.ENGLISH to "EN").forEach { (item, label) ->
                            TextButton(onClick = { languageName = item.name }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                                Text(label, color = if (language == item) Yellow else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val items = listOf(
                        Triple(Page.HOME, Icons.Default.Home, tr(language, "होम", "હોમ", "Home")),
                        Triple(Page.CATEGORIES, Icons.Default.Category, tr(language, "कैटेगरी", "કેટેગરી", "Categories")),
                        Triple(Page.POST, Icons.Default.Add, tr(language, "पोस्ट", "પોસ્ટ", "Post")),
                        Triple(Page.WORKERS, Icons.Default.Search, tr(language, "खोजें", "શોધો", "Search")),
                        Triple(Page.PROFILE, Icons.Default.Person, tr(language, "प्रोफाइल", "પ્રોફાઇલ", "Profile"))
                    )
                    items.forEach { (destination, icon, label) ->
                        NavigationBarItem(selected = page == destination, onClick = { pageName = destination.name }, icon = { Icon(icon, contentDescription = label) }, label = { Text(label, maxLines = 1) })
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (page) {
                    Page.HOME -> HomePage(role, language, area, { area = it }, jobs,
                        { pageName = it.name }, { categoryId = it; pageName = Page.WORKERS.name }, { search = it; pageName = Page.WORKERS.name })
                    Page.CATEGORIES -> CategoriesPage(language, search, { search = it }, { categoryId = it; pageName = Page.WORKERS.name })
                    Page.JOBS -> JobsPage(language, jobs, role) { pageName = Page.POST.name }
                    Page.POST -> PostJobPage(area, { area = it }) { title, locality, wage, description ->
                        jobs.add(0, DemoJob(System.currentTimeMillis().toString(), title, locality, wage, description, System.currentTimeMillis()))
                        DemoJobStore.save(context, jobs)
                        pageName = Page.JOBS.name
                    }
                    Page.WORKERS -> WorkersPage(language, search, { search = it }, categoryId, area, { area = it })
                    Page.PROFILE -> ProfilePage(role, { roleName = it.name }, { pageName = it.name })
                    Page.BOOKINGS -> FeaturePage("बुकिंग और अनुरोध", "Bookings & requests", "डेमो बुकिंग। Live booking backend जुड़ने के बाद ही उपलब्ध होगी।")
                    Page.MESSAGES -> FeaturePage("मैसेज", "Messages", "यह local demo chat है। संदेश किसी दूसरे व्यक्ति तक नहीं भेजे जाते।")
                    Page.PREMIUM -> PremiumPage()
                    Page.NOTIFICATIONS -> FeaturePage("नोटिफिकेशन", "Notifications", "डेमो सूचना केंद्र। Push notifications अभी connected नहीं हैं।")
                    Page.ADMIN -> FeaturePage("एडमिन समीक्षा", "Admin preview", "यह केवल preview है। Live admin access server-side authorization से सुरक्षित होगा।")
                    Page.HELP -> FeaturePage("मदद और सुरक्षा", "Help & safety", "गलत नौकरी, दुर्व्यवहार या विवाद की रिपोर्ट करें। यह अभी demo-only है।")
                }
            }
        }
    }
}

@Composable
private fun HomePage(role: Role, language: AppLanguage, area: String, onArea: (String) -> Unit, jobs: List<DemoJob>, navigate: (Page) -> Unit, category: (String) -> Unit, search: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text(if (role == Role.WORKER) tr(language, "नमस्ते! आज काम ढूँढें 👋", "નમસ્તે! આજે કામ શોધો 👋", "Find your next work opportunity 👋") else tr(language, "अपने काम के लिए सही हुनर खोजें 👋", "તમારા કામ માટે યોગ્ય કૌશલ્ય શોધો 👋", "Find the right skilled worker 👋"), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text(tr(language, "अपने आसपास काम और हुनर खोजें", "તમારી આસપાસ કામ અને કૌશલ્ય શોધો", "Discover local work and skills"), color = Muted, fontSize = 13.sp)
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("⌖", color = Orange, fontSize = 22.sp)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) { Text("आपका इलाका", fontSize = 11.sp, color = Muted); Text(area, fontWeight = FontWeight.Bold) }
                    TextButton(onClick = { onArea(if (area == "વાંકાનેર") "રાજકોટ" else "વાંકાનેર") }) { Text("बदलें") }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Color(0xFFFFF0C2), RoundedCornerShape(22.dp)).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("आपके काम का भरोसेमंद साथी", color = Color(0xFF8A5100), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(if (role == Role.WORKER) "आज अपना अगला काम खोजें" else "सही हुनरमंद को खोजें", color = Navy, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 5.dp))
                        Text("लोकल काम • साफ रेट • आसान बुकिंग", color = Color(0xFF705B35), fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                    }
                    Box(Modifier.size(76.dp).background(Color(0xFFFFD66B), CircleShape), contentAlignment = Alignment.Center) {
                        Text("काम\n✦", color = Navy, fontWeight = FontWeight.Black, fontSize = 19.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
                Button(onClick = { navigate(if (role == Role.WORKER) Page.JOBS else Page.POST) }, modifier = Modifier.padding(top = 13.dp), colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Color.White), shape = RoundedCornerShape(12.dp)) {
                    Text(if (role == Role.WORKER) "काम देखें  ›" else "काम पोस्ट करें  ›", fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            SectionHeading("सेवा कैटेगरी", "सभी देखें") { navigate(Page.CATEGORIES) }
            Spacer(Modifier.height(8.dp))
            ServiceCategoryCatalog.all.take(8).chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    pair.forEach { item -> CategoryTile(item.localizedName(language), Modifier.weight(1f)) { category(item.id) } }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        item { SectionHeading("आपके आसपास के काम", "सभी") { navigate(Page.JOBS) } }
        if (jobs.isEmpty()) item { EmptyState("अभी कोई नया job post नहीं", "काम पोस्ट होने पर यहाँ दिखाई देगा।") }
        else items(jobs.take(3), key = { it.id }) { JobCard(it) { navigate(Page.JOBS) } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickAction("बुकिंग", Modifier.weight(1f)) { navigate(Page.BOOKINGS) }
                QuickAction("मैसेज", Modifier.weight(1f)) { navigate(Page.MESSAGES) }
                QuickAction("प्रीमियम", Modifier.weight(1f)) { navigate(Page.PREMIUM) }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        TextButton(onClick = onClick) { Text(action, color = Blue) }
    }
}

@Composable
private fun CategoryTile(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(modifier.clickable(onClick = onClick), color = Color.White, shape = RoundedCornerShape(15.dp), shadowElevation = 1.dp) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).background(Color(0xFFFFF1E8), RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) { Text("✦", color = Orange, fontSize = 20.sp) }
            Spacer(Modifier.width(8.dp))
            Text(label, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickAction(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(modifier.clickable(onClick = onClick), color = Color.White, shape = RoundedCornerShape(14.dp)) {
        Text(label, Modifier.padding(vertical = 16.dp), color = Blue, fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun CategoriesPage(language: AppLanguage, query: String, onQuery: (String) -> Unit, onSelect: (String) -> Unit) {
    val found = ServiceCategoryCatalog.search(query, language)
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("सभी काम और सेवाएँ", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("64+ searchable service categories", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(query, onQuery, Modifier.fillMaxWidth(), singleLine = true, leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text("काम या हुनर खोजें") })
        }
        ServiceCategoryCatalog.all.map { it.groupId }.distinct().forEach { group ->
            val entries = found.filter { it.groupId == group }
            if (entries.isNotEmpty()) {
                item(key = "group_$group") { Text(ServiceCategoryCatalog.groupName(group, language), Modifier.padding(top = 8.dp), color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                items(entries, key = { it.id }) { item ->
                    Surface(Modifier.fillMaxWidth().clickable { onSelect(item.id) }, color = Color.White, shape = RoundedCornerShape(13.dp)) {
                        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("✦", color = Orange, fontSize = 20.sp)
                            Spacer(Modifier.width(12.dp))
                            Text(item.localizedName(language), Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
                            Text("›", color = Blue, fontSize = 22.sp)
                        }
                    }
                }
            }
        }
        if (found.isEmpty()) item { EmptyState("कैटेगरी नहीं मिली", "दूसरा शब्द लिखकर खोजें।") }
    }
}

@Composable
private fun JobsPage(language: AppLanguage, jobs: List<DemoJob>, role: Role, onPost: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        item {
            Text(tr(language, "काम के अवसर", "કામની તકો", "Work opportunities"), fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("DEMO LISTINGS • live job network connected નથી", color = Muted, fontSize = 11.sp)
            if (role == Role.EMPLOYER) Button(onClick = onPost, modifier = Modifier.padding(top = 8.dp)) { Text("नया काम पोस्ट करें") }
        }
        if (jobs.isEmpty()) item { EmptyState("अभी कोई job post नहीं", "Employer role में जाकर demo job पोस्ट करें।") }
        items(jobs, key = { it.id }) { JobCard(it) {} }
    }
}

@Composable
private fun JobCard(job: DemoJob, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp), colors = CardDefaults.elevatedCardColors(containerColor = Color.White)) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(job.title, Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Ink, fontSize = 16.sp)
                Surface(color = Color(0xFFFFF3D6), shape = RoundedCornerShape(18.dp)) { Text("DEMO", Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = Color(0xFF9A5B00), fontSize = 9.sp, fontWeight = FontWeight.Bold) }
            }
            Text("⌖  " + job.locality + "     •     ₹" + job.wage, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
            if (job.description.isNotBlank()) Text(job.description, color = Ink, fontSize = 13.sp, modifier = Modifier.padding(top = 7.dp))
            Text("यह पोस्ट इसी फोन के demo data में है।", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun PostJobPage(defaultArea: String, onArea: (String) -> Unit, onSave: (String, String, String, String) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var area by rememberSaveable { mutableStateOf(defaultArea) }
    var wage by rememberSaveable { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("नया काम पोस्ट करें", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text("काम की साफ जानकारी दें।", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(title, { title = it; error = "" }, Modifier.fillMaxWidth(), label = { Text("काम का नाम *") }, singleLine = true)
        Spacer(Modifier.height(9.dp))
        OutlinedTextField(area, { area = it; onArea(it); error = "" }, Modifier.fillMaxWidth(), label = { Text("इलाका / शहर *") }, singleLine = true)
        Spacer(Modifier.height(9.dp))
        OutlinedTextField(wage, { wage = it; error = "" }, Modifier.fillMaxWidth(), label = { Text("मजदूरी / बजट (₹) *") }, singleLine = true)
        Spacer(Modifier.height(9.dp))
        OutlinedTextField(details, { details = it }, Modifier.fillMaxWidth(), label = { Text("काम का विवरण") }, minLines = 3)
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Button(onClick = {
            if (title.isBlank() || area.isBlank() || wage.isBlank()) error = "काम, स्थान और मजदूरी भरना जरूरी है।"
            else onSave(title.trim(), area.trim(), wage.trim(), details.trim())
        }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("डेमो पोस्ट सेव करें", fontWeight = FontWeight.Bold) }
        Text("पोस्ट इस फोन में सेव होगी; दूसरे यूज़र को नहीं दिखेगी।", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 9.dp))
    }
}

@Composable
private fun WorkersPage(language: AppLanguage, query: String, onQuery: (String) -> Unit, categoryId: String, area: String, onArea: (String) -> Unit) {
    val category = ServiceCategoryCatalog.all.firstOrNull { it.id == categoryId }
    val samples = listOf(
        listOf("Ramesh Parmar", "राजमिस्त्री", "કડિયા", "Mason", "8 साल"),
        listOf("Imran Sheikh", "इलेक्ट्रीशियन", "ઇલેક્ટ્રિશિયન", "Electrician", "5 साल"),
        listOf("Mahesh Rathod", "पेंटर", "પેઇન્ટર", "Painter", "6 साल"),
        listOf("Kiran Makwana", "प्लंबर", "પ્લમ્બર", "Plumber", "4 साल")
    ).filter { row -> query.isBlank() || row.any { it.contains(query, true) } || category?.nameEn?.contains(query, true) == true }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("कारीगर खोजें", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("Sample profiles • उपलब्धता सत्यापित नहीं", color = Muted, fontSize = 11.sp)
            OutlinedTextField(query, onQuery, Modifier.fillMaxWidth().padding(top = 8.dp), singleLine = true, label = { Text("हुनर / नाम खोजें") }, leadingIcon = { Icon(Icons.Default.Search, null) })
            OutlinedTextField(area, onArea, Modifier.fillMaxWidth().padding(top = 8.dp), singleLine = true, label = { Text("इलाका (manual search)") })
            if (category != null) AssistChip(onClick = { onQuery(category.nameEn) }, label = { Text(category.localizedName(language)) })
        }
        items(samples) { worker ->
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).background(Color(0xFFEAF1FF), CircleShape), contentAlignment = Alignment.Center) { Text(worker[0].take(1), color = Blue, fontSize = 21.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(worker[0], fontWeight = FontWeight.Bold, color = Ink)
                        Text(worker[1] + " • " + worker[4], color = Muted, fontSize = 12.sp)
                        Text("DEMO PROFILE • " + area, color = Color(0xFF9A5B00), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("☆", color = Orange, fontSize = 22.sp)
                }
            }
        }
        if (samples.isEmpty()) item { EmptyState("कोई demo profile नहीं मिली", "दूसरा हुनर या नाम खोजें।") }
    }
}

@Composable
private fun ProfilePage(role: Role, onRole: (Role) -> Unit, navigate: (Page) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("आपकी प्रोफाइल", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(54.dp).background(Color(0xFFFFF1E8), CircleShape), contentAlignment = Alignment.Center) { Text("👤", fontSize = 25.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column { Text(if (role == Role.WORKER) "Worker profile (demo)" else "Employer profile (demo)", fontWeight = FontWeight.Bold); Text("नाम, skills और संपर्क जानकारी बाद में जोड़ें।", color = Muted, fontSize = 11.sp) }
                }
            }
        }
        item { ProfileLink("मेरी बुकिंग", "Bookings & requests") { navigate(Page.BOOKINGS) } }
        item { ProfileLink("मैसेज", "Messages") { navigate(Page.MESSAGES) } }
        item { ProfileLink("Premium visibility", "कोई job guarantee नहीं") { navigate(Page.PREMIUM) } }
        item { ProfileLink("मदद और रिपोर्ट", "Help & safety") { navigate(Page.HELP) } }
        item { ProfileLink("Admin preview", "Live admin role protected") { navigate(Page.ADMIN) } }
        item { Button(onClick = { onRole(if (role == Role.WORKER) Role.EMPLOYER else Role.WORKER) }, modifier = Modifier.fillMaxWidth()) { Text("दूसरी भूमिका में जाएँ") } }
        item { Text("OTP, sign-in और cloud account अभी connected नहीं हैं।", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun ProfileLink(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(Modifier.fillMaxWidth().clickable(onClick = onClick), color = Color.White, shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(title, color = Ink, fontWeight = FontWeight.Bold); Text(subtitle, color = Muted, fontSize = 11.sp) }
            Text("›", color = Blue, fontSize = 23.sp)
        }
    }
}

@Composable
private fun PremiumPage() {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Premium visibility", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Column(Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(22.dp)).padding(20.dp)) {
            Text("✦ PREMIUM", color = Yellow, fontWeight = FontWeight.Black)
            Text("अपनी प्रोफाइल को ज़्यादा लोगों तक पहुँचाने का विकल्प।", Modifier.padding(top = 10.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("यह नौकरी, booking या income की guarantee नहीं देता।", Modifier.padding(top = 8.dp), color = Color.White.copy(alpha = .82f), fontSize = 12.sp)
        }
        Text("इस demo में payment नहीं लिया जाएगा। Live premium के लिए backend, pricing और payment provider चाहिए।", color = Muted, fontSize = 13.sp)
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("अभी उपलब्ध नहीं") }
    }
}

@Composable
private fun FeaturePage(title: String, subtitle: String, description: String) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text(subtitle, color = Muted, fontSize = 12.sp)
        EmptyState("Demo preview", description)
    }
}

@Composable
private fun EmptyState(title: String, description: String) {
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp)).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("✦", color = Orange, fontSize = 27.sp)
        Text(title, color = Ink, fontWeight = FontWeight.Bold)
        Text(description, color = Muted, fontSize = 12.sp)
    }
}
