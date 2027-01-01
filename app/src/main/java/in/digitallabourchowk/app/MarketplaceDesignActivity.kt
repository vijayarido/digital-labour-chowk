package \`in\`.digitallabourchowk.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import \`in\`.digitallabourchowk.app.core.data.DemoJob
import \`in\`.digitallabourchowk.app.core.data.DemoJobStore
import \`in\`.digitallabourchowk.app.core.data.ServiceCategoryCatalog
import \`in\`.digitallabourchowk.app.core.model.AppLanguage

private val MarketOrange = Color(0xFFFF7A35)
private val MarketGold = Color(0xFFFFC857)
private val MarketInk = Color(0xFF172B4D)
private val MarketMuted = Color(0xFF788397)
private val MarketBg = Color(0xFFF7F8FA)
private val MarketLine = Color(0xFFEDF0F4)
private val MarketBlue = Color(0xFF2457A6)
private val MarketGreen = Color(0xFF16845B)

private enum class MarketRole { WORKER, EMPLOYER }
private enum class MarketTab { HOME, CATEGORIES, POST, SEARCH, PROFILE }
private enum class MarketExtra { BOOKINGS, MESSAGES, NOTIFICATIONS, PREMIUM, HELP, SAVED, REVIEWS, ATTENDANCE, KHATA }

private fun marketTr(language: AppLanguage, hi: String, gu: String, en: String) = when (language) {
    AppLanguage.HINDI -> hi
    AppLanguage.GUJARATI -> gu
    AppLanguage.ENGLISH -> en
}

class MarketplaceDesignActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.WHITE
        window.navigationBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        setContent { MarketplaceDesignApp() }
    }
}

@Composable
private fun MarketplaceDesignApp() {
    var roleValue by rememberSaveable { mutableStateOf(MarketRole.WORKER.name) }
    var tabValue by rememberSaveable { mutableStateOf(MarketTab.HOME.name) }
    var languageValue by rememberSaveable { mutableStateOf(AppLanguage.HINDI.name) }
    var query by rememberSaveable { mutableStateOf("") }
    var area by rememberSaveable { mutableStateOf("વાંકાનેર") }
    var selectedCategory by rememberSaveable { mutableStateOf("") }
    var extraValue by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val role = MarketRole.valueOf(roleValue)
    val tab = MarketTab.valueOf(tabValue)
    val language = AppLanguage.valueOf(languageValue)
    val jobs = remember { mutableStateListOf<DemoJob>().apply { addAll(DemoJobStore.load(context)) } }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = MarketOrange,
            onPrimary = Color.White,
            secondary = MarketBlue,
            tertiary = MarketGold,
            background = MarketBg,
            surface = Color.White,
            onSurface = MarketInk
        )
    ) {
        Scaffold(
            containerColor = MarketBg,
            topBar = {
                MarketHeader(
                    language = language,
                    role = role,
                    area = area,
                    onRole = { roleValue = it.name; tabValue = MarketTab.HOME.name; extraValue = "" },
                    onLanguage = { languageValue = it.name },
                    onArea = { area = it },
                    onNotifications = { extraValue = MarketExtra.NOTIFICATIONS.name }
                )
            },
            bottomBar = {
                MarketBottomBar(tab, language) {
                    tabValue = it.name
                    extraValue = ""
                }
            }
        ) { insets ->
            Column(Modifier.fillMaxSize().padding(insets)) {
                AnimatedContent(
                    targetState = if (extraValue.isNotBlank()) "extra:$extraValue" else "tab:$tabValue",
                    transitionSpec = {
                        (fadeIn(tween(180)) + slideInHorizontally(tween(220)) { it / 16 })
                            .togetherWith(fadeOut(tween(120)) + slideOutHorizontally(tween(180)) { -it / 20 })
                    },
                    label = "marketplace-page"
                ) { destination ->
                    if (destination.startsWith("extra:")) {
                        ExtraMarketPage(
                            extra = MarketExtra.valueOf(destination.removePrefix("extra:")),
                            onBack = { extraValue = "" }
                        )
                    } else {
                        when (MarketTab.valueOf(destination.removePrefix("tab:"))) {
                            MarketTab.HOME -> MarketHome(role, language, area, query, { query = it }, jobs,
                                onArea = { area = it },
                                onTab = { tabValue = it.name; extraValue = "" },
                                onExtra = { extraValue = it.name },
                                onCategory = { selectedCategory = it; tabValue = MarketTab.SEARCH.name; extraValue = "" })
                            MarketTab.CATEGORIES -> MarketCategories(language, query, { query = it }) {
                                selectedCategory = it
                                tabValue = MarketTab.SEARCH.name
                            }
                            MarketTab.POST -> MarketPostJob(area, onArea = { area = it }) { title, locality, wage, details ->
                                jobs.add(0, DemoJob(System.currentTimeMillis().toString(), title, locality, wage, details, System.currentTimeMillis()))
                                DemoJobStore.save(context, jobs)
                                extraValue = MarketExtra.BOOKINGS.name
                            }
                            MarketTab.SEARCH -> MarketWorkerSearch(language, query, { query = it }, selectedCategory, area, { area = it })
                            MarketTab.PROFILE -> MarketProfile(role, language, onExtra = { extraValue = it.name }, onRole = {
                                roleValue = it.name
                                tabValue = MarketTab.HOME.name
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketHeader(
    language: AppLanguage,
    role: MarketRole,
    area: String,
    onRole: (MarketRole) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onArea: (String) -> Unit,
    onNotifications: () -> Unit
) {
    Surface(color = Color.White, shadowElevation = 1.dp) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 7.dp, bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFFFFF0E7)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Handyman, contentDescription = null, tint = MarketOrange, modifier = Modifier.size(25.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("DIGITAL LABOUR CHOWK", fontSize = 14.sp, fontWeight = FontWeight.Black, color = MarketInk, letterSpacing = .35.sp)
                    Text("काम मिले • हुनर की पहचान बने", fontSize = 10.sp, color = MarketMuted)
                }
                IconButton(onClick = onNotifications, modifier = Modifier.size(42.dp)) {
                    Icon(Icons.Default.NotificationsNone, contentDescription = "Notifications", tint = MarketInk)
                }
            }
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0xFFF3F5F8), shape = RoundedCornerShape(50)) {
                    Row(Modifier.padding(3.dp)) {
                        listOf(MarketRole.WORKER, MarketRole.EMPLOYER).forEach { item ->
                            val label = if (item == MarketRole.WORKER)
                                marketTr(language, "कामगार", "કામદાર", "Worker")
                            else marketTr(language, "काम देने वाला", "કામ આપનાર", "Employer")
                            Surface(
                                modifier = Modifier.clickable { onRole(item) },
                                color = if (role == item) MarketInk else Color.Transparent,
                                shape = RoundedCornerShape(40)
                            ) {
                                Text(label, Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                    color = if (role == item) Color.White else MarketMuted,
                                    fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                listOf(AppLanguage.HINDI to "हि", AppLanguage.GUJARATI to "ગુ", AppLanguage.ENGLISH to "EN").forEach { (item, label) ->
                    val active = language == item
                    Surface(
                        modifier = Modifier.padding(start = 3.dp).clickable { onLanguage(item) },
                        color = if (active) Color(0xFFFFF0E7) else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(label, Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                            color = if (active) MarketOrange else MarketMuted,
                            fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(MarketBg).clickable {
                    onArea(if (area == "વાંકાનેર") "રાજકોટ" else "વાંકાનેર")
                }.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, null, tint = MarketOrange, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
                Text("તમારું લોકેશન / आपका इलाका", color = MarketMuted, fontSize = 10.sp)
                Spacer(Modifier.width(5.dp))
                Text(area, color = MarketInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("बदलें", color = MarketBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ExpandMore, null, tint = MarketMuted, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun MarketBottomBar(selected: MarketTab, language: AppLanguage, onSelect: (MarketTab) -> Unit) {
    Surface(color = Color.White, shadowElevation = 12.dp) {
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 5.dp, vertical = 5.dp), horizontalArrangement = Arrangement.SpaceAround) {
            val entries = listOf(
                Triple(MarketTab.HOME, Icons.Default.Home, marketTr(language, "होम", "હોમ", "Home")),
                Triple(MarketTab.CATEGORIES, Icons.Default.Category, marketTr(language, "काम", "કામ", "Services")),
                Triple(MarketTab.POST, Icons.Default.AddCircle, marketTr(language, "पोस्ट", "પોસ્ટ", "Post")),
                Triple(MarketTab.SEARCH, Icons.Default.Search, marketTr(language, "खोजें", "શોધો", "Search")),
                Triple(MarketTab.PROFILE, Icons.Default.Person, marketTr(language, "प्रोफाइल", "પ્રોફાઇલ", "Profile"))
            )
            entries.forEach { (tab, icon, label) ->
                val active = selected == tab
                val iconSize by animateDpAsState(if (active) 23.dp else 21.dp, tween(180, easing = FastOutSlowInEasing), label = "nav-icon")
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { onSelect(tab) }.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.clip(RoundedCornerShape(10.dp))
                            .background(if (active) Color(0xFFFFF0E7) else Color.Transparent)
                            .padding(horizontal = 13.dp, vertical = 4.dp)
                    ) { Icon(icon, contentDescription = label, tint = if (active) MarketOrange else MarketMuted, modifier = Modifier.size(iconSize)) }
                    Text(label, fontSize = 9.sp, color = if (active) MarketOrange else MarketMuted, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun MarketHome(
    role: MarketRole,
    language: AppLanguage,
    area: String,
    query: String,
    onQuery: (String) -> Unit,
    jobs: List<DemoJob>,
    onArea: (String) -> Unit,
    onTab: (MarketTab) -> Unit,
    onExtra: (MarketExtra) -> Unit,
    onCategory: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        item {
            Column {
                Text(
                    if (role == MarketRole.WORKER) marketTr(language, "नमस्ते! आज काम ढूँढें 👋", "નમસ્તે! આજે કામ શોધો 👋", "Hello! Find work today 👋")
                    else marketTr(language, "आज सही कारीगर खोजें 👋", "આજે યોગ્ય કારીગર શોધો 👋", "Find the right professional 👋"),
                    fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = MarketInk
                )
                Text(
                    marketTr(language, "आपके हुनर और जरूरत के लिए लोकल मार्केटप्लेस", "તમારા કૌશલ્ય અને જરૂરિયાત માટે લોકલ માર્કેટપ્લેસ", "A local marketplace for skills and work"),
                    fontSize = 12.sp, color = MarketMuted, modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, null, tint = MarketMuted)
                Spacer(Modifier.width(8.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = query, onValueChange = onQuery, modifier = Modifier.weight(1f),
                    placeholder = { Text("कौन सा काम या कारीगर चाहिए?", fontSize = 12.sp) },
                    singleLine = true, shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Transparent, focusedBorderColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent
                    )
                )
                IconButton(onClick = { onTab(MarketTab.SEARCH) }) { Icon(Icons.Default.ArrowForward, null, tint = MarketOrange) }
            }
        }
        item {
            MarketHero(role, onAction = { onTab(if (role == MarketRole.WORKER) MarketTab.SEARCH else MarketTab.POST) })
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("काम की कैटेगरी", color = MarketInk, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text("अपने हुनर के हिसाब से चुनें", color = MarketMuted, fontSize = 11.sp)
                }
                TextButton(onClick = { onTab(MarketTab.CATEGORIES) }) {
                    Text("सभी देखें", color = MarketOrange, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Icon(Icons.Default.ArrowForward, null, tint = MarketOrange, modifier = Modifier.size(14.dp))
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxWidth().height(218.dp),
                userScrollEnabled = false,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(ServiceCategoryCatalog.all.take(8)) { category ->
                    MarketCategoryTile(category.localizedName(language), marketCategoryIcon(category.id)) { onCategory(category.id) }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (role == MarketRole.WORKER) "आपके लिए काम" else "आपके इलाके के कारीगर", color = MarketInk, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text("डेमो जानकारी • लाइव नेटवर्क अभी नहीं", color = MarketMuted, fontSize = 10.sp)
                }
                TextButton(onClick = { onTab(if (role == MarketRole.WORKER) MarketTab.SEARCH else MarketTab.SEARCH) }) { Text("और देखें", color = MarketOrange, fontSize = 11.sp) }
            }
        }
        if (role == MarketRole.WORKER && jobs.isEmpty()) {
            item { MarketEmptyCard("अभी नई नौकरी पोस्ट नहीं हुई", "जब employer काम पोस्ट करेगा, वह यहाँ दिखाई देगा।", Icons.Default.Work) }
        } else if (role == MarketRole.WORKER) {
            items(jobs.take(3), key = { it.id }) { MarketJobCard(it) { onTab(MarketTab.POST) } }
        } else {
            items(demoWorkers().take(3)) { worker -> MarketWorkerCard(worker) { onExtra(MarketExtra.MESSAGES) } }
        }
        item {
            Text("ઝડપી સેવાઓ  •  Quick actions", color = MarketInk, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MarketQuickAction("बुकिंग", Icons.Default.CalendarMonth, Modifier.weight(1f)) { onExtra(MarketExtra.BOOKINGS) }
                MarketQuickAction("मैसेज", Icons.Default.ChatBubbleOutline, Modifier.weight(1f)) { onExtra(MarketExtra.MESSAGES) }
                MarketQuickAction("डिजिटल खाता", Icons.Default.ReceiptLong, Modifier.weight(1f)) { onExtra(MarketExtra.KHATA) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MarketQuickAction("हाज़िरी", Icons.Default.FactCheck, Modifier.weight(1f)) { onExtra(MarketExtra.ATTENDANCE) }
                MarketQuickAction("सेव किए", Icons.Default.FavoriteBorder, Modifier.weight(1f)) { onExtra(MarketExtra.SAVED) }
                MarketQuickAction("मदद", Icons.Default.SupportAgent, Modifier.weight(1f)) { onExtra(MarketExtra.HELP) }
            }
        }
    }
}

@Composable
private fun MarketHero(role: MarketRole, onAction: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Color(0xFFFFE9D9)).padding(17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Surface(color = Color.White.copy(alpha = .78f), shape = RoundedCornerShape(30.dp)) {
                Text("LOCAL WORK • REAL SKILLS", Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    color = Color(0xFF9C4D1E), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .5.sp)
            }
            Text(
                if (role == MarketRole.WORKER) "आपका हुनर,\nआपकी पहचान।" else "सही काम के लिए\nसही हुनर।",
                color = MarketInk, fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.Black,
                modifier = Modifier.padding(top = 10.dp)
            )
            Text(
                if (role == MarketRole.WORKER) "अपने इलाके में काम खोजें।" else "अपने काम के लिए कारीगर खोजें।",
                color = Color(0xFF795B4A), fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp)
            )
            Button(
                onClick = onAction,
                modifier = Modifier.padding(top = 13.dp).height(39.dp),
                shape = RoundedCornerShape(11.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MarketOrange)
            ) {
                Text(if (role == MarketRole.WORKER) "काम खोजें" else "काम पोस्ट करें", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ArrowForward, null, modifier = Modifier.padding(start = 5.dp).size(14.dp))
            }
        }
        Box(
            Modifier.padding(start = 7.dp).size(88.dp).clip(RoundedCornerShape(25.dp))
                .background(Color(0xFFFFD1B5)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Handyman, null, tint = Color(0xFF9A4E23), modifier = Modifier.size(49.dp))
            Box(Modifier.align(Alignment.TopEnd).padding(9.dp).size(11.dp).background(MarketGold, CircleShape))
        }
    }
}

@Composable
private fun MarketCategoryTile(label: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Color.White)
            .clickable(onClick = onClick).padding(vertical = 10.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFFFFF1E9)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = MarketOrange, modifier = Modifier.size(23.dp))
        }
        Text(label, color = MarketInk, fontSize = 9.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp), lineHeight = 11.sp)
    }
}

private fun marketCategoryIcon(id: String): ImageVector = when {
    id.contains("electric") || id.contains("solar") || id.contains("cctv") || id.contains("ac_") -> Icons.Default.Bolt
    id.contains("plumb") || id.contains("water") || id.contains("borewell") || id.contains("sanitary") -> Icons.Default.WaterDrop
    id.contains("clean") || id.contains("house") || id.contains("cook") -> Icons.Default.Home
    id.contains("car") || id.contains("bike") || id.contains("driver") || id.contains("vehicle") -> Icons.Default.DirectionsCar
    id.contains("garden") || id.contains("agricultural") -> Icons.Default.Park
    id.contains("wood") || id.contains("furniture") || id.contains("carpenter") -> Icons.Default.Chair
    id.contains("load") || id.contains("delivery") || id.contains("pack") -> Icons.Default.LocalShipping
    else -> Icons.Default.Handyman
}

@Composable
private fun MarketCategories(language: AppLanguage, query: String, onQuery: (String) -> Unit, onSelect: (String) -> Unit) {
    val found = ServiceCategoryCatalog.search(query, language)
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("सभी काम और सेवाएँ", fontSize = 23.sp, fontWeight = FontWeight.Black, color = MarketInk)
            Text("अपना काम चुनें — 64+ कैटेगरी", fontSize = 12.sp, color = MarketMuted)
            OutlinedTextField(query, onQuery, Modifier.fillMaxWidth().padding(top = 12.dp), singleLine = true,
                placeholder = { Text("जैसे राजमिस्त्री, electrician...") },
                leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(14.dp))
        }
        ServiceCategoryCatalog.all.map { it.groupId }.distinct().forEach { group ->
            val groupItems = found.filter { it.groupId == group }
            if (groupItems.isNotEmpty()) {
                item {
                    Text(ServiceCategoryCatalog.groupName(group, language), color = MarketInk,
                        fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 8.dp))
                }
                items(groupItems, key = { it.id }) { category ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(category.id) },
                        color = Color.White, shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFFFF1E9)), contentAlignment = Alignment.Center) {
                                Icon(marketCategoryIcon(category.id), null, tint = MarketOrange)
                            }
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f)) {
                                Text(category.localizedName(language), color = MarketInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(category.nameEn, color = MarketMuted, fontSize = 10.sp)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = MarketMuted)
                        }
                    }
                }
            }
        }
        if (found.isEmpty()) item { MarketEmptyCard("कैटेगरी नहीं मिली", "दूसरा शब्द लिखकर खोजें।", Icons.Default.Search) }
    }
}

@Composable
private fun MarketWorkerSearch(
    language: AppLanguage,
    query: String,
    onQuery: (String) -> Unit,
    categoryId: String,
    area: String,
    onArea: (String) -> Unit
) {
    val category = ServiceCategoryCatalog.all.firstOrNull { it.id == categoryId }
    val workers = demoWorkers().filter {
        query.isBlank() || it.name.contains(query, true) || it.skill.contains(query, true) ||
            it.skillHi.contains(query, true) || it.skillGu.contains(query, true)
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("कारीगर और हुनर खोजें", color = MarketInk, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text("Sample profiles • उपलब्धता सत्यापित नहीं", color = MarketMuted, fontSize = 11.sp)
            OutlinedTextField(query, onQuery, Modifier.fillMaxWidth().padding(top = 10.dp), singleLine = true,
                label = { Text("हुनर या नाम खोजें") }, leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(14.dp))
            OutlinedTextField(area, onArea, Modifier.fillMaxWidth().padding(top = 7.dp), singleLine = true,
                label = { Text("इलाका / शहर") }, leadingIcon = { Icon(Icons.Default.LocationOn, null) }, shape = RoundedCornerShape(14.dp))
            if (category != null) {
                AssistChip(onClick = { onQuery(category.nameEn) }, label = { Text(category.localizedName(language)) },
                    leadingIcon = { Icon(marketCategoryIcon(category.id), null, modifier = Modifier.size(16.dp)) })
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                AssistChip(onClick = {}, label = { Text("रेट") }, leadingIcon = { Icon(Icons.Default.Tune, null, modifier = Modifier.size(15.dp)) })
                AssistChip(onClick = {}, label = { Text("अनुभव") })
                AssistChip(onClick = {}, label = { Text("उपलब्धता") })
            }
        }
        items(workers) { worker -> MarketWorkerCard(worker) {} }
        if (workers.isEmpty()) item { MarketEmptyCard("कोई demo profile नहीं मिली", "दूसरा हुनर या नाम खोजें।", Icons.Default.PersonSearch) }
    }
}

private data class MarketWorker(val name: String, val skill: String, val skillHi: String, val skillGu: String, val years: String, val rate: String, val area: String, val initials: String)

private fun demoWorkers() = listOf(
    MarketWorker("Ramesh Parmar", "Mason", "राजमिस्त्री", "કડિયા", "8 साल अनुभव", "₹700 / दिन", "Wankaner", "RP"),
    MarketWorker("Imran Sheikh", "Electrician", "इलेक्ट्रीशियन", "ઇલેક્ટ્રિશિયન", "5 साल अनुभव", "₹600 / दिन", "Rajkot", "IS"),
    MarketWorker("Mahesh Rathod", "Painter", "पेंटर", "પેઇન્ટર", "6 साल अनुभव", "₹650 / दिन", "Morbi", "MR"),
    MarketWorker("Kiran Makwana", "Plumber", "प्लंबर", "પ્લમ્બર", "4 साल अनुभव", "₹550 / दिन", "Wankaner", "KM")
)

@Composable
private fun MarketWorkerCard(worker: MarketWorker, onOpen: () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(17.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Column(Modifier.padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(49.dp).clip(RoundedCornerShape(15.dp)).background(Color(0xFFEAF0FA)), contentAlignment = Alignment.Center) {
                    Text(worker.initials, color = MarketBlue, fontWeight = FontWeight.Black, fontSize = 15.sp)
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(worker.name, color = MarketInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(worker.skillHi + " • " + worker.years, color = MarketMuted, fontSize = 11.sp)
                    Text("DEMO PROFILE • " + worker.area, color = Color(0xFF9A5B00), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.Default.BookmarkBorder, null, tint = MarketMuted)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Payments, null, tint = MarketGreen, modifier = Modifier.size(16.dp))
                Text(worker.rate, color = MarketInk, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 5.dp))
                Spacer(Modifier.weight(1f))
                Text("संपर्क backend जुड़ने पर", color = MarketMuted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun MarketJobCard(job: DemoJob, onOpen: () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(17.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(job.title, Modifier.weight(1f), color = MarketInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Surface(color = Color(0xFFFFF3D9), shape = RoundedCornerShape(20.dp)) {
                    Text("DEMO", Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = Color(0xFF9A5B00), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = MarketMuted, modifier = Modifier.size(15.dp))
                Text(job.locality, color = MarketMuted, fontSize = 11.sp, modifier = Modifier.padding(start = 3.dp))
                Spacer(Modifier.width(12.dp))
                Icon(Icons.Default.Payments, null, tint = MarketGreen, modifier = Modifier.size(15.dp))
                Text("₹" + job.wage, color = MarketInk, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 3.dp))
            }
            if (job.description.isNotBlank()) Text(job.description, color = MarketMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 7.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MarketPostJob(area: String, onArea: (String) -> Unit, onSave: (String, String, String, String) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var wage by rememberSaveable { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("काम पोस्ट करें", color = MarketInk, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text("काम की जानकारी भरें — यह पोस्ट अभी इसी फोन में सेव होगी।", color = MarketMuted, fontSize = 12.sp)
        Spacer(Modifier.height(15.dp))
        MarketFormLabel("काम का नाम")
        OutlinedTextField(title, { title = it; error = "" }, Modifier.fillMaxWidth(), placeholder = { Text("जैसे 2 राजमिस्त्री चाहिए") }, singleLine = true, shape = RoundedCornerShape(13.dp))
        Spacer(Modifier.height(10.dp))
        MarketFormLabel("इलाका / शहर")
        OutlinedTextField(area, onArea, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(13.dp))
        Spacer(Modifier.height(10.dp))
        MarketFormLabel("मजदूरी / बजट (₹)")
        OutlinedTextField(wage, { wage = it; error = "" }, Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(13.dp))
        Spacer(Modifier.height(10.dp))
        MarketFormLabel("काम का विवरण")
        OutlinedTextField(details, { details = it }, Modifier.fillMaxWidth(), placeholder = { Text("काम, समय, टीम की जरूरत आदि लिखें") }, minLines = 4, shape = RoundedCornerShape(13.dp))
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
        Button(
            onClick = {
                if (title.isBlank() || area.isBlank() || wage.isBlank()) error = "काम, इलाका और बजट भरना जरूरी है।"
                else onSave(title.trim(), area.trim(), wage.trim(), details.trim())
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(51.dp),
            shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = MarketOrange)
        ) { Text("पोस्ट सेव करें", fontWeight = FontWeight.Bold) }
        Text("DEMO MODE • यह पोस्ट दूसरे फोन पर नहीं दिखेगी।", color = MarketMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 9.dp))
    }
}

@Composable
private fun MarketProfile(role: MarketRole, language: AppLanguage, onExtra: (MarketExtra) -> Unit, onRole: (MarketRole) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("आपका अकाउंट", color = MarketInk, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(55.dp).clip(CircleShape).background(Color(0xFFFFF0E7)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, null, tint = MarketOrange, modifier = Modifier.size(29.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (role == MarketRole.WORKER) "कामगार प्रोफाइल" else "Employer प्रोफाइल", color = MarketInk, fontWeight = FontWeight.Bold)
                        Text("डेमो प्रोफाइल • अकाउंट सेटअप बाद में", color = MarketMuted, fontSize = 10.sp)
                    }
                    Icon(Icons.Default.Edit, null, tint = MarketMuted)
                }
            }
        }
        item { MarketProfileAction("मेरी बुकिंग", "काम और बुकिंग की स्थिति", Icons.Default.CalendarMonth) { onExtra(MarketExtra.BOOKINGS) } }
        item { MarketProfileAction("मैसेज", "बातचीत और काम की जानकारी", Icons.Default.ChatBubbleOutline) { onExtra(MarketExtra.MESSAGES) } }
        item { MarketProfileAction("सेव किए हुए कारीगर", "पसंदीदा प्रोफाइल", Icons.Default.FavoriteBorder) { onExtra(MarketExtra.SAVED) } }
        item { MarketProfileAction("हाज़िरी और डिजिटल खाता", "दिन, एडवांस और बाकी भुगतान", Icons.Default.ReceiptLong) { onExtra(MarketExtra.KHATA) } }
        item { MarketProfileAction("मेरी रेटिंग और रिव्यू", "काम का फीडबैक", Icons.Default.StarOutline) { onExtra(MarketExtra.REVIEWS) } }
        item { MarketProfileAction("Premium visibility", "कोई नौकरी या कमाई की गारंटी नहीं", Icons.Default.WorkspacePremium) { onExtra(MarketExtra.PREMIUM) } }
        item { MarketProfileAction("मदद और सुरक्षा", "रिपोर्ट और सहायता", Icons.Default.Shield) { onExtra(MarketExtra.HELP) } }
        item {
            OutlinedButton(onClick = { onRole(if (role == MarketRole.WORKER) MarketRole.EMPLOYER else MarketRole.WORKER) }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(13.dp)) {
                Icon(Icons.Default.SwapHoriz, null, modifier = Modifier.size(18.dp))
                Text("  " + marketTr(language, "दूसरी भूमिका में जाएँ", "બીજી ભૂમિકામાં જાઓ", "Switch role"))
            }
        }
        item { Text("लॉगिन, OTP और cloud sync अभी इस UI build में बंद हैं।", color = MarketMuted, fontSize = 10.sp) }
    }
}

@Composable
private fun MarketProfileAction(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(horizontal = 13.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(39.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFFFF1E9)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MarketOrange, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = MarketInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(subtitle, color = MarketMuted, fontSize = 10.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = MarketMuted)
        }
    }
}

@Composable
private fun MarketFormLabel(text: String) {
    Text(text, color = MarketInk, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 5.dp))
}

@Composable
private fun MarketQuickAction(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.clickable(onClick = onClick), color = Color.White, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(vertical = 13.dp, horizontal = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = MarketOrange, modifier = Modifier.size(21.dp))
            Text(label, color = MarketInk, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp), maxLines = 1)
        }
    }
}

private data class ExtraMarketContent(val title: String, val subtitle: String, val icon: ImageVector, val detail: String)

@Composable
private fun ExtraMarketPage(extra: MarketExtra, onBack: () -> Unit) {
    val content = when (extra) {
        MarketExtra.BOOKINGS -> ExtraMarketContent("बुकिंग और काम", "Booking management", Icons.Default.CalendarMonth, "काम की रिक्वेस्ट, स्वीकार / अस्वीकार और काम पूरा होने की स्थिति यहाँ दिखाई देगी। अभी यह local UI preview है।")
        MarketExtra.MESSAGES -> ExtraMarketContent("मैसेज", "Messages", Icons.Default.ChatBubbleOutline, "कामगार और ग्राहक के बीच चैट, फोटो और voice notes का UI यहाँ रहेगा। असली संदेश भेजना backend जुड़ने के बाद होगा।")
        MarketExtra.NOTIFICATIONS -> ExtraMarketContent("नोटिफिकेशन", "Notifications", Icons.Default.NotificationsNone, "काम की रिक्वेस्ट, booking updates और जरूरी सूचनाएँ यहाँ आएँगी। Push notification अभी चालू नहीं है।")
        MarketExtra.PREMIUM -> ExtraMarketContent("Premium visibility", "Profile promotion", Icons.Default.WorkspacePremium, "Premium विकल्प प्रोफाइल की visibility बढ़ाने के लिए होगा। यह नौकरी, कमाई या booking की गारंटी नहीं देता।")
        MarketExtra.HELP -> ExtraMarketContent("मदद और सुरक्षा", "Help & safety", Icons.Default.Shield, "गलत नौकरी, भुगतान विवाद, दुर्व्यवहार या संदिग्ध प्रोफाइल की रिपोर्ट करने का flow यहाँ रहेगा।")
        MarketExtra.SAVED -> ExtraMarketContent("सेव किए हुए", "Saved workers", Icons.Default.FavoriteBorder, "पसंदीदा कारीगर और प्रोफाइल की सूची यहाँ दिखाई देगी।")
        MarketExtra.REVIEWS -> ExtraMarketContent("रेटिंग और रिव्यू", "Reviews", Icons.Default.StarOutline, "रिव्यू केवल पूरा हुआ काम होने के बाद जोड़ा जाएगा। Demo mode में कोई नकली rating नहीं दिखाई जाती।")
        MarketExtra.ATTENDANCE -> ExtraMarketContent("हाज़िरी", "Attendance", Icons.Default.FactCheck, "काम के दिनों की हाज़िरी, टीम के सदस्यों और दिन के हिसाब से रिकॉर्ड यहाँ रहेगा।")
        MarketExtra.KHATA -> ExtraMarketContent("डिजिटल खाता", "Digital khata", Icons.Default.ReceiptLong, "एडवांस, रोज़ का भुगतान और बाकी रकम का हिसाब यहाँ दिखेगा।")
    }
    val title = content.title
    val subtitle = content.subtitle
    val icon = content.icon
    val detail = content.detail
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = MarketInk) }
            Column(Modifier.weight(1f)) {
                Text(title, color = MarketInk, fontWeight = FontWeight.Black, fontSize = 22.sp)
                Text(subtitle, color = MarketMuted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Surface(color = Color.White, shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(72.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFFFFF1E9)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = MarketOrange, modifier = Modifier.size(34.dp))
                }
                Text("यह फीचर ऐप के UI में शामिल है", color = MarketInk, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(top = 15.dp))
                Text(detail, color = MarketMuted, fontSize = 12.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 8.dp))
                Surface(color = Color(0xFFFFF4D8), shape = RoundedCornerShape(10.dp), modifier = Modifier.padding(top = 16.dp)) {
                    Text("UI PREVIEW • BACKEND LATER", Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = Color(0xFF8B5B08), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun MarketEmptyCard(title: String, description: String, icon: ImageVector) {
    Surface(color = Color.White, shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFFFF1E9)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MarketOrange, modifier = Modifier.size(23.dp))
            }
            Text(title, color = MarketInk, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
            Text(description, color = MarketMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
