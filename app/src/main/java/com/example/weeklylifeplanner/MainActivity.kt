package com.example.weeklylifeplanner

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PlannerApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlannerApp() {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp
    val storage = remember(context) { context.getSharedPreferences("weekly_life_planner", Context.MODE_PRIVATE) }
    var tab by remember { mutableIntStateOf(0) }
    var day by remember { mutableIntStateOf(0) }
    var prefs by remember {
        mutableStateOf(
            Prefs(
                language = storage.getString("language", "English") ?: "English",
                theme = storage.getString("theme", "Fresh mint") ?: "Fresh mint",
                view = storage.getString("view", "Day agenda") ?: "Day agenda",
                tracking = storage.getBoolean("tracking", true),
                workStart = storage.getInt("workStart", 480),
                sleepStart = storage.getInt("sleepStart", 1380),
                sleepHours = storage.getInt("sleepHours", 8),
                weekendWork = storage.getBoolean("weekendWork", false),
                phoneLayout = storage.getBoolean("phoneLayout", false),
            ),
        )
    }
    val isTablet = (screenWidthDp >= 600) && !prefs.phoneLayout
    var seed by remember { mutableIntStateOf(0) }
    val done = remember { mutableStateListOf<String>().apply { addAll(storage.getStringSet("done", emptySet()) ?: emptySet()) } }

    LaunchedEffect(prefs, done.toList()) {
        storage.edit()
            .putString("language", prefs.language)
            .putString("theme", prefs.theme)
            .putString("view", prefs.view)
            .putBoolean("tracking", prefs.tracking)
            .putInt("workStart", prefs.workStart)
            .putInt("sleepStart", prefs.sleepStart)
            .putInt("sleepHours", prefs.sleepHours)
            .putBoolean("weekendWork", prefs.weekendWork)
            .putBoolean("phoneLayout", prefs.phoneLayout)
            .putStringSet("done", done.toSet())
            .apply()
    }

    val week = remember(prefs, seed) { plan(prefs, seed) }
    val accent = palettes[prefs.theme] ?: palettes.getValue("Fresh mint")

    MaterialTheme(colorScheme = lightColorScheme(primary = accent, secondary = Color(0xFFFFB454), background = Color(0xFFF5F8FC), surface = Color.White)) {
        Row(Modifier.fillMaxSize()) {
            if (isTablet) {
                NavigationRail(
                    containerColor = Color(0xFFF5F8FC),
                    header = {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.padding(vertical = 16.dp).size(28.dp),
                        )
                    }
                ) {
                    Spacer(Modifier.weight(1f))
                    NavigationRailItem(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        icon = { Icon(Icons.Default.Home, null) },
                        label = { Text(tr(prefs.language, "Home"), fontSize = 11.sp) }
                    )
                    NavigationRailItem(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        icon = { Icon(Icons.Default.DateRange, null) },
                        label = { Text(tr(prefs.language, "My week"), fontSize = 11.sp) }
                    )
                    NavigationRailItem(
                        selected = tab == 2,
                        onClick = { tab = 2 },
                        icon = { Icon(Icons.Default.RestaurantMenu, null) },
                        label = { Text(tr(prefs.language, "Meals"), fontSize = 11.sp) }
                    )
                    NavigationRailItem(
                        selected = tab == 3,
                        onClick = { tab = 3 },
                        icon = { Icon(Icons.Default.Settings, null) },
                        label = { Text(tr(prefs.language, "Make it yours"), fontSize = 11.sp) }
                    )
                    Spacer(Modifier.weight(1f))
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = Color(0xFFF5F8FC),
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(tr(prefs.language, "Weekly Life Planner"), fontWeight = FontWeight.Bold)
                                Text(tr(prefs.language, "A little balance, every day ✨"), fontSize = 12.sp, color = Color.Gray)
                            }
                        },
                        actions = {
                            if (!isTablet) {
                                IconButton(onClick = { tab = 3 }) { Icon(Icons.Default.Settings, null) }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isTablet) {
                        NavigationBar {
                            NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text(tr(prefs.language, "Home")) })
                            NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.DateRange, null) }, label = { Text(tr(prefs.language, "My week")) })
                            NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.RestaurantMenu, null) }, label = { Text(tr(prefs.language, "Meals")) })
                        }
                    }
                }
            ) { pad ->
                when (tab) {
                    0 -> HomeScreen(
                        pad = pad,
                        isTablet = isTablet,
                        accent = accent,
                        prefs = prefs,
                        done = done,
                        week = week,
                        onGenerateNew = { seed++; day = 0; tab = 1 }
                    ) { day = it; tab = 1 }

                    1 -> WeekScreen(
                        pad = pad,
                        isTablet = isTablet,
                        screenWidthDp = screenWidthDp,
                        accent = accent,
                        prefs = prefs,
                        day = day,
                        onDayChange = { day = it },
                        week = week,
                        done = done
                    )

                    2 -> MealsScreen(
                        pad = pad,
                        isTablet = isTablet,
                        accent = accent,
                        prefs = prefs,
                        seed = seed,
                        onRefreshSeed = { seed++ },
                        context = context
                    )

                    else -> SettingsScreen(
                        pad = pad,
                        isTablet = isTablet,
                        prefs = prefs,
                        onPrefsChange = { prefs = it }
                    ) { done.clear(); seed++; day = 0 }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    pad: PaddingValues,
    isTablet: Boolean,
    accent: Color,
    prefs: Prefs,
    done: List<String>,
    week: List<List<ActivityBlock>>,
    onGenerateNew: () -> Unit,
    onSelectDay: (Int) -> Unit
) {
    if (isTablet) {
        Row(
            modifier = Modifier.padding(pad).fillMaxSize().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = .12f)), shape = RoundedCornerShape(28.dp)) {
                    Column(Modifier.padding(22.dp)) {
                        Text(tr(prefs.language, "YOUR WEEK, YOUR WAY"), fontSize = 11.sp, color = accent, fontWeight = FontWeight.Bold)
                        Text(tr(prefs.language, "Make room for what matters."), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text(tr(prefs.language, "Plan a balanced week with space to work, rest and grow."), color = Color.DarkGray)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onGenerateNew, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Icon(Icons.Default.AutoAwesome, null)
                            Spacer(Modifier.width(8.dp))
                            Text(tr(prefs.language, "Generate a fresh week"))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    StatCard(tr(prefs.language, "💼 Work"), if (prefs.weekendWork) "56h" else "40h", Modifier.weight(1f).height(88.dp), accent)
                    StatCard(tr(prefs.language, "🌙 Sleep"), "${prefs.sleepHours * 7}h", Modifier.weight(1f).height(88.dp), accent)
                    StatCard(if (prefs.language == "Tiếng Việt") "☑️ Đã xong" else "☑️ Done", done.size.toString(), Modifier.weight(1f).height(88.dp), accent)
                }
            }

            Column(
                modifier = Modifier.weight(1.2f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(tr(prefs.language, "Coming up this week"), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(days.indices.toList()) { i ->
                        Card(onClick = { onSelectDay(i) }, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(44.dp).background(accent.copy(alpha = .12f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                    Text(listOf("🌱", "☀️", "🌼", "🌿", "✨", "🌈", "💗")[i], fontSize = 22.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(tr(prefs.language, days[i]), fontWeight = FontWeight.SemiBold)
                                    val activityPreview = week[i]
                                        .asSequence()
                                        .filter { (_, start, _, _, _) -> start in (420..1379) }
                                        .take(2)
                                        .joinToString(" · ") { (_, _, _, name, _) -> tr(prefs.language, name) }
                                    Text(activityPreview, fontSize = 12.sp, color = Color.Gray)
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = accent)
                            }
                        }
                    }
                }
            }
        }
    } else {
        LazyColumn(Modifier.padding(pad).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = .12f)), shape = RoundedCornerShape(28.dp)) {
                    Column(Modifier.padding(22.dp)) {
                        Text(tr(prefs.language, "YOUR WEEK, YOUR WAY"), fontSize = 11.sp, color = accent, fontWeight = FontWeight.Bold)
                        Text(tr(prefs.language, "Make room for what matters."), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text(tr(prefs.language, "Plan a balanced week with space to work, rest and grow."), color = Color.DarkGray)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onGenerateNew, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Icon(Icons.Default.AutoAwesome, null)
                            Spacer(Modifier.width(8.dp))
                            Text(tr(prefs.language, "Generate a fresh week"))
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    StatCard(tr(prefs.language, "💼 Work"), if (prefs.weekendWork) "56h" else "40h", Modifier.weight(1f).height(88.dp), accent)
                    StatCard(tr(prefs.language, "🌙 Sleep"), "${prefs.sleepHours * 7}h", Modifier.weight(1f).height(88.dp), accent)
                    StatCard(if (prefs.language == "Tiếng Việt") "☑️ Đã xong" else "☑️ Done", done.size.toString(), Modifier.weight(1f).height(88.dp), accent)
                }
            }
            item { Text(tr(prefs.language, "Coming up this week"), fontSize = 19.sp, fontWeight = FontWeight.Bold) }
            items(days.indices.toList()) { i ->
                Card(onClick = { onSelectDay(i) }, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).background(accent.copy(alpha = .12f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                            Text(listOf("🌱", "☀️", "🌼", "🌿", "✨", "🌈", "💗")[i], fontSize = 22.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tr(prefs.language, days[i]), fontWeight = FontWeight.SemiBold)
                            val activityPreview = week[i]
                                .asSequence()
                                .filter { (_, start, _, _, _) -> start in (420..1379) }
                                .take(2)
                                .joinToString(" · ") { (_, _, _, name, _) -> tr(prefs.language, name) }
                            Text(activityPreview, fontSize = 12.sp, color = Color.Gray)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekScreen(
    pad: PaddingValues,
    isTablet: Boolean,
    screenWidthDp: Int,
    accent: Color,
    prefs: Prefs,
    day: Int,
    onDayChange: (Int) -> Unit,
    week: List<List<ActivityBlock>>,
    done: MutableList<String>
) {
    Column(Modifier.padding(pad).fillMaxSize().padding(horizontal = 14.dp)) {
        if (prefs.view != "Week calendar") {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                days.forEachIndexed { i, _ ->
                    val shortDay = if (prefs.language == "Tiếng Việt") listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")[i] else listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")[i]
                    FilterChip(selected = day == i, onClick = { onDayChange(i) }, label = { Text(shortDay, fontSize = 12.sp, maxLines = 1, softWrap = false) })
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (prefs.view == "Week calendar") tr(prefs.language, "Week at a glance") else tr(prefs.language, days[day]),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("${week[day].count { it.name == "Work" } * 4} ${tr(prefs.language, "hours focused work")}", fontSize = 12.sp, color = Color.Gray)
            }
            if (prefs.tracking) {
                Text(
                    if (prefs.language == "Tiếng Việt") "${week[day].count { it.id in done }}/${week[day].size} hoàn thành" else "${week[day].count { it.id in done }}/${week[day].size} done",
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (prefs.view == "Week calendar") {
            val weekVerticalScroll = rememberScrollState()
            val dayColWidth = maxOf(112.dp, ((screenWidthDp - 64 - (if (isTablet) 80 else 0)) / 7).dp)

            Row(Modifier.fillMaxWidth().weight(1f)) {
                Column(Modifier.width(54.dp)) {
                    Text(tr(prefs.language, "Time"), Modifier.height(42.dp).padding(start = 4.dp, top = 8.dp), fontSize = 10.sp, color = Color.Gray)
                    Column(Modifier.fillMaxHeight().verticalScroll(weekVerticalScroll)) {
                        (0..23).forEach { h ->
                            Box(Modifier.height(58.dp).fillMaxWidth(), contentAlignment = Alignment.TopStart) {
                                Text("%02d:00".format(h), Modifier.padding(top = 5.dp, start = 2.dp), fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
                Column(Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
                    Row {
                        days.forEachIndexed { index, _ ->
                            val dayLabel = if (prefs.language == "Tiếng Việt") listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")[index] else listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")[index]
                            Text(dayLabel, Modifier.width(dayColWidth).height(42.dp).padding(6.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent)
                        }
                    }
                    Column(Modifier.fillMaxHeight().verticalScroll(weekVerticalScroll)) {
                        (0..23).forEach { h ->
                            Row(Modifier.height(58.dp), verticalAlignment = Alignment.Top) {
                                days.indices.forEach { i ->
                                    val event = week[i].firstOrNull { it.start / 60 == h }
                                    Column(
                                        Modifier.width(dayColWidth).fillMaxHeight().padding(end = 3.dp, bottom = 3.dp).background(Color(0xFFE9EDF4), RoundedCornerShape(6.dp)).padding(3.dp)
                                    ) {
                                        event?.let { currentEvent ->
                                            Text(tr(prefs.language, "${currentEvent.emoji} ${currentEvent.name}"), fontSize = 10.sp, color = accent, maxLines = 3)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (prefs.view == "Month calendar") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row {
                    val daysHeader = if (prefs.language == "Tiếng Việt") listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN") else listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    daysHeader.forEach { Text(it, Modifier.weight(1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent) }
                }
                (1..35).chunked(7).forEachIndexed { row, nums ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        nums.forEachIndexed { col, n ->
                            val idx = (row * 7 + col) % 7
                            Card(
                                onClick = { onDayChange(idx) },
                                modifier = Modifier.weight(1f).height(if (isTablet) 90.dp else 76.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = if (n == day + 1) accent.copy(alpha = .15f) else Color.White)
                            ) {
                                Column(Modifier.padding(5.dp)) {
                                    Text(if (n <= 31) n.toString() else "", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    if (n <= 31) Text(week[idx].firstOrNull { it.start in 420..1379 }?.emoji ?: "", fontSize = 15.sp)
                                    if (n <= 31 && prefs.tracking) Text("${week[idx].count { it.id in done }}✓", fontSize = 9.sp, color = accent)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (isTablet) {
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Card(
                        modifier = Modifier.width(220.dp).fillMaxHeight(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            days.forEachIndexed { i, d ->
                                val selected = day == i
                                Surface(
                                    onClick = { onDayChange(i) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) accent.copy(alpha = 0.15f) else Color.Transparent,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(tr(prefs.language, d), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) accent else Color.DarkGray)
                                        if (prefs.tracking) {
                                            Text("${week[i].count { it.id in done }}/${week[i].size}", fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(week[day]) { event ->
                            val checked = event.id in done
                            Card(shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = if (checked) accent.copy(alpha = .08f) else Color.White)) {
                                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (prefs.tracking) {
                                        Checkbox(
                                            checked = checked,
                                            onCheckedChange = { if (it) { if (event.id !in done) done.add(event.id) } else done.remove(event.id) },
                                            colors = CheckboxDefaults.colors(checkedColor = accent)
                                        )
                                    }
                                    Box(Modifier.size(40.dp).background(accent.copy(alpha = .10f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                                        Text(event.emoji, fontSize = 21.sp)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(tr(prefs.language, event.name), fontWeight = FontWeight.SemiBold, color = if (checked) Color.Gray else Color(0xFF233047))
                                        Text("${event.start.clock()} – ${event.end.clock()}", fontSize = 12.sp, color = Color.Gray)
                                    }
                                    if (checked) Icon(Icons.Default.CheckCircle, null, tint = accent)
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                    items(week[day]) { event ->
                        val checked = event.id in done
                        Card(shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = if (checked) accent.copy(alpha = .08f) else Color.White)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (prefs.tracking) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { if (it) { if (event.id !in done) done.add(event.id) } else done.remove(event.id) },
                                        colors = CheckboxDefaults.colors(checkedColor = accent)
                                    )
                                }
                                Box(Modifier.size(40.dp).background(accent.copy(alpha = .10f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                                    Text(event.emoji, fontSize = 21.sp)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(tr(prefs.language, event.name), fontWeight = FontWeight.SemiBold, color = if (checked) Color.Gray else Color(0xFF233047))
                                    Text("${event.start.clock()} – ${event.end.clock()}", fontSize = 12.sp, color = Color.Gray)
                                }
                                if (checked) Icon(Icons.Default.CheckCircle, null, tint = accent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MealsScreen(
    pad: PaddingValues,
    isTablet: Boolean,
    accent: Color,
    prefs: Prefs,
    seed: Int,
    onRefreshSeed: () -> Unit,
    context: Context
) {
    val meals = listOf(
        Triple("Breakfast", "🥖", listOf("Bánh mì trứng", "Phở bò", "Bún riêu", "Xôi gà", "Bánh cuốn", "Cháo thịt bằm", "Hủ tiếu")),
        Triple("Lunch", "🍚", listOf("Cơm gà xối mỡ", "Cá kho tộ + rau luộc", "Thịt kho trứng + canh", "Bún thịt nướng", "Cơm sườn nướng", "Đậu hũ sốt cà + canh", "Gà kho gừng")),
        Triple("Dinner", "🍲", listOf("Canh chua cá + cơm", "Bún bò Huế", "Gỏi cuốn + súp", "Miến gà", "Cá hấp gừng + rau", "Cháo sườn", "Bún chả")),
        Triple("Snack", "🍉", listOf("Sữa chua trái cây", "Bắp luộc", "Khoai lang hấp", "Thanh long", "Chuối + sữa", "Đậu nành", "Ổi chấm muối ớt"))
    )
    val picked = meals.mapIndexed { idx, m -> m.first to m.third[(seed * 3 + idx * 2 + 1) % m.third.size] }

    if (isTablet) {
        LazyColumn(Modifier.padding(pad).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Text(tr(prefs.language, "Vietnamese meal ideas 🍲"), fontSize = 24.sp, fontWeight = FontWeight.Bold); Text(tr(prefs.language, "Fresh suggestions for today. Tap refresh for another mix."), color = Color.Gray) }
            item { Button(onClick = onRefreshSeed, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text(tr(prefs.language, "Suggest another menu")) } }
            item { Text(tr(prefs.language, "Today's menu"), fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.height(280.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    gridItems(picked) { item ->
                        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = .09f))) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(meals.first { it.first == item.first }.second, fontSize = 28.sp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(tr(prefs.language, item.first), color = accent, fontWeight = FontWeight.Bold)
                                    Text(item.second, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                    TextButton(
                                        onClick = {
                                            val query = when (item.first) {
                                                "Breakfast" -> "bữa sáng"
                                                "Lunch" -> "bữa trưa"
                                                "Dinner" -> "bữa tối"
                                                else -> "món ăn nhẹ"
                                            }
                                            val encodedQuery = java.net.URLEncoder.encode(query, "UTF-8")
                                            val url = "https://cookidoo.international/search/vi?q=$encodedQuery"
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                            } catch (_: Exception) {
                                            }
                                        }
                                    ) {
                                        Text(tr(prefs.language, "Find recipes on Cookidoo ↗"), color = accent, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Text(tr(prefs.language, "Public recipe sources"), fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Cookidoo Việt Nam", fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://cookidoo.thermomix.vn/foundation/vi-VN/explore")))
                            } catch (_: Exception) { }
                        }) { Text(tr(prefs.language, "Find recipes on Cookidoo ↗"), color = accent) }
                        Text("Cookidoo – tìm kiếm công thức", fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://cookidoo.international/search/vi")))
                            } catch (_: Exception) { }
                        }) { Text(tr(prefs.language, "Find recipes on Cookidoo ↗"), color = accent) }
                        Text(tr(prefs.language, "Some recipes may require sign-in or a subscription."), fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
            item { Text(tr(prefs.language, "Suggestions are randomized from common Vietnamese dishes; choose according to your taste, allergies and dietary needs."), fontSize = 12.sp, color = Color.Gray) }
        }
    } else {
        LazyColumn(Modifier.padding(pad).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Text(tr(prefs.language, "Vietnamese meal ideas 🍲"), fontSize = 24.sp, fontWeight = FontWeight.Bold); Text(tr(prefs.language, "Fresh suggestions for today. Tap refresh for another mix."), color = Color.Gray) }
            item { Button(onClick = onRefreshSeed, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text(tr(prefs.language, "Suggest another menu")) } }
            item { Text(tr(prefs.language, "Today's menu"), fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            items(picked) { item ->
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = .09f))) {
                    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(meals.first { it.first == item.first }.second, fontSize = 30.sp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tr(prefs.language, item.first), color = accent, fontWeight = FontWeight.Bold)
                            Text(item.second, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            TextButton(onClick = {
                                val query = when (item.first) { "Breakfast" -> "bữa sáng"; "Lunch" -> "bữa trưa"; "Dinner" -> "bữa tối"; else -> "món ăn nhẹ" }
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://cookidoo.international/search/vi?q=" + java.net.URLEncoder.encode(query, "UTF-8"))))
                                } catch (_: Exception) { }
                            }) {
                                Text(tr(prefs.language, "Find recipes on Cookidoo ↗"), color = accent)
                            }
                        }
                    }
                }
            }
            item { Text(tr(prefs.language, "Public recipe sources"), fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Cookidoo Việt Nam", fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://cookidoo.thermomix.vn/foundation/vi-VN/explore")))
                            } catch (_: Exception) { }
                        }) { Text(tr(prefs.language, "Find recipes on Cookidoo ↗"), color = accent) }
                        Text("Cookidoo – tìm kiếm công thức", fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://cookidoo.international/search/vi")))
                            } catch (_: Exception) { }
                        }) { Text(tr(prefs.language, "Find recipes on Cookidoo ↗"), color = accent) }
                        Text(tr(prefs.language, "Some recipes may require sign-in or a subscription."), fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
            item { Text(tr(prefs.language, "Suggestions are randomized from common Vietnamese dishes; choose according to your taste, allergies and dietary needs."), fontSize = 12.sp, color = Color.Gray) }
        }
    }
}

@Composable
private fun SettingsScreen(
    pad: PaddingValues,
    isTablet: Boolean,
    prefs: Prefs,
    onPrefsChange: (Prefs) -> Unit,
    onResetProgress: () -> Unit
) {
    if (isTablet) {
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Text(tr(prefs.language, "Make it yours ✨"), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(tr(prefs.language, "Tune the look and feel of your planner."), color = Color.Gray)

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(tr(prefs.language, "Color theme"), fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            palettes.forEach { (name, color) ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = prefs.theme == name, onClick = { onPrefsChange(prefs.copy(theme = name)) })
                                    Box(Modifier.size(24.dp).background(color, RoundedCornerShape(8.dp)))
                                    Text(tr(prefs.language, name), Modifier.weight(1f).padding(start = 10.dp))
                                    if (prefs.theme == name) Icon(Icons.Default.Check, null, tint = color)
                                }
                            }
                        }
                    }

                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(tr(prefs.language, "Schedule display"), fontWeight = FontWeight.Bold)
                            listOf("Day agenda", "Week calendar").forEach { v ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = prefs.view == v, onClick = { onPrefsChange(prefs.copy(view = v)) })
                                    Column {
                                        Text(tr(prefs.language, v), fontWeight = FontWeight.Medium)
                                        Text(tr(prefs.language, if (v == "Day agenda") "Simple list of activities" else "7-day time grid like Teams"), fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }

                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(tr(prefs.language, "Activity tracking"), fontWeight = FontWeight.Bold)
                            Text(tr(prefs.language, "Tick each activity when you finish it."), fontSize = 12.sp, color = Color.Gray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tr(prefs.language, "Show completion checkboxes"), Modifier.weight(1f))
                                Switch(checked = prefs.tracking, onCheckedChange = { onPrefsChange(prefs.copy(tracking = it)) })
                            }
                        }
                    }

                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(tr(prefs.language, "Menu layout"), fontWeight = FontWeight.Bold)
                            Text(tr(prefs.language, "Choose between sidebar and bottom menu."), fontSize = 12.sp, color = Color.Gray)
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(tr(prefs.language, "Use bottom menu (phone style)"), Modifier.weight(1f))
                                Switch(checked = prefs.phoneLayout, onCheckedChange = { onPrefsChange(prefs.copy(phoneLayout = it)) })
                            }
                        }
                    }
                }

                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(tr(prefs.language, "Language"), fontWeight = FontWeight.Bold)
                            SettingString(tr(prefs.language, "Language"), listOf("English", "Tiếng Việt"), prefs.language) { onPrefsChange(prefs.copy(language = it)) }
                        }
                    }

                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(tr(prefs.language, "Your routine"), fontWeight = FontWeight.Bold)
                            SettingSelect(tr(prefs.language, "Work starts"), listOf("07:00" to 420, "08:00" to 480, "09:00" to 540), prefs.workStart, prefs.language) { onPrefsChange(prefs.copy(workStart = it)) }
                            SettingSelect(tr(prefs.language, "Sleep starts"), listOf("22:00" to 1320, "23:00" to 1380, "23:30" to 1410), prefs.sleepStart, prefs.language) { onPrefsChange(prefs.copy(sleepStart = it)) }
                            SettingSelect(tr(prefs.language, "Sleep duration"), listOf("7 hours" to 7, "8 hours" to 8, "9 hours" to 9), prefs.sleepHours, prefs.language) { onPrefsChange(prefs.copy(sleepHours = it)) }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tr(prefs.language, "Work on weekends"), Modifier.weight(1f))
                                Switch(checked = prefs.weekendWork, onCheckedChange = { onPrefsChange(prefs.copy(weekendWork = it)) })
                            }
                        }
                    }

                    Button(onClick = onResetProgress, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Default.Refresh, null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr(prefs.language, "Reset progress & refresh plan"))
                    }
                }
            }
        }
    } else {
        LazyColumn(Modifier.padding(pad).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            item { Text(tr(prefs.language, "Make it yours ✨"), fontSize = 24.sp, fontWeight = FontWeight.Bold); Text(tr(prefs.language, "Tune the look and feel of your planner."), color = Color.Gray) }
            item {
                Card(shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(tr(prefs.language, "Color theme"), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        palettes.forEach { (name, color) ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = prefs.theme == name, onClick = { onPrefsChange(prefs.copy(theme = name)) })
                                Box(Modifier.size(24.dp).background(color, RoundedCornerShape(8.dp)))
                                Text(tr(prefs.language, name), Modifier.weight(1f).padding(start = 10.dp))
                                if (prefs.theme == name) Icon(Icons.Default.Check, null, tint = color)
                            }
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(tr(prefs.language, "Schedule display"), fontWeight = FontWeight.Bold)
                        listOf("Day agenda", "Week calendar").forEach { v ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = prefs.view == v, onClick = { onPrefsChange(prefs.copy(view = v)) })
                                Column {
                                    Text(tr(prefs.language, v), fontWeight = FontWeight.Medium)
                                    Text(tr(prefs.language, if (v == "Day agenda") "Simple list of activities" else "7-day time grid like Teams"), fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(tr(prefs.language, "Activity tracking"), fontWeight = FontWeight.Bold)
                        Text(tr(prefs.language, "Tick each activity when you finish it."), fontSize = 12.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(prefs.language, "Show completion checkboxes"), Modifier.weight(1f))
                            Switch(checked = prefs.tracking, onCheckedChange = { onPrefsChange(prefs.copy(tracking = it)) })
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(tr(prefs.language, "Menu layout"), fontWeight = FontWeight.Bold)
                        Text(tr(prefs.language, "Choose between sidebar and bottom menu."), fontSize = 12.sp, color = Color.Gray)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(prefs.language, "Use bottom menu (phone style)"), Modifier.weight(1f))
                            Switch(checked = prefs.phoneLayout, onCheckedChange = { onPrefsChange(prefs.copy(phoneLayout = it)) })
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr(prefs.language, "Language"), fontWeight = FontWeight.Bold)
                        SettingString(tr(prefs.language, "Language"), listOf("English", "Tiếng Việt"), prefs.language) { onPrefsChange(prefs.copy(language = it)) }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr(prefs.language, "Your routine"), fontWeight = FontWeight.Bold)
                        SettingSelect(tr(prefs.language, "Work starts"), listOf("07:00" to 420, "08:00" to 480, "09:00" to 540), prefs.workStart, prefs.language) { onPrefsChange(prefs.copy(workStart = it)) }
                        SettingSelect(tr(prefs.language, "Sleep starts"), listOf("22:00" to 1320, "23:00" to 1380, "23:30" to 1410), prefs.sleepStart, prefs.language) { onPrefsChange(prefs.copy(sleepStart = it)) }
                        SettingSelect(tr(prefs.language, "Sleep duration"), listOf("7 hours" to 7, "8 hours" to 8, "9 hours" to 9), prefs.sleepHours, prefs.language) { onPrefsChange(prefs.copy(sleepHours = it)) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(prefs.language, "Work on weekends"), Modifier.weight(1f))
                            Switch(checked = prefs.weekendWork, onCheckedChange = { onPrefsChange(prefs.copy(weekendWork = it)) })
                        }
                    }
                }
            }
            item {
                Button(onClick = onResetProgress, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Icon(Icons.Default.Refresh, null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr(prefs.language, "Reset progress & refresh plan"))
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier, accent: Color) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 10.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 11.sp, maxLines = 1, softWrap = false)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
        }
    }
}

@Composable
private fun SettingSelect(
    title: String,
    options: List<Pair<String, Int>>,
    current: Int,
    language: String = "English",
    onSelect: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(value = false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f))
        Box {
            TextButton(onClick = { expanded = true }) {
                Text(tr(language, options.firstOrNull { it.second == current }?.first ?: current.toString()))
                Icon(Icons.Default.ArrowDropDown, null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (label, value) ->
                    DropdownMenuItem(text = { Text(tr(language, label)) }, onClick = { onSelect(value); expanded = false })
                }
            }
        }
    }
}

@Composable
private fun SettingString(
    title: String,
    options: List<String>,
    current: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(value = false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f))
        Box {
            TextButton(onClick = { expanded = true }) {
                Text(current)
                Icon(Icons.Default.ArrowDropDown, null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { value ->
                    DropdownMenuItem(text = { Text(value) }, onClick = { onSelect(value); expanded = false })
                }
            }
        }
    }
}
