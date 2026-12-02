package com.example.exmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.exmate.ui.theme.ExMateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExMateTheme(dynamicColor = false) {
                ExMateApp()
            }
        }
    }
}

private enum class Screen {
    VenueList,
    Login,
    UserSignUp,
    OwnerSignUp,
    VenueDetail,
    Booking,
    OwnerHome,
    OwnerVenueForm
}

private enum class AccountType(val label: String) {
    User("사용자"),
    Owner("구장 운영자")
}

private enum class HomeTab(val label: String) {
    Venues("구장"),
    Sparring("스파링"),
    Reservations("예약")
}

private enum class OwnerTab(val label: String) {
    Venues("내 구장"),
    Schedule("시간"),
    Requests("요청")
}

private data class Sport(
    val name: String,
    val levels: List<String>,
    val sparring: Boolean = false
)

private data class Venue(
    val name: String,
    val sports: List<String>,
    val location: String,
    val price: String,
    val rating: String,
    val photoLabel: String,
    val times: List<String>,
    val notice: String,
    val distance: String
)

private data class Reservation(
    val venue: String,
    val sport: String,
    val time: String,
    val status: String
)

private val sports = listOf(
    Sport("축구", listOf("입문", "초급", "중급", "상급")),
    Sport("테니스", listOf("입문", "NTRP 2.0", "NTRP 3.0", "NTRP 4.0+")),
    Sport("배드민턴", listOf("D조", "C조", "B조", "A조")),
    Sport("배구", listOf("입문", "동호회", "선출", "엘리트")),
    Sport("탁구", listOf("입문", "6부", "5부", "4부 이상")),
    Sport("야구", listOf("루키", "사회인 4부", "사회인 3부", "선출")),
    Sport("소프트볼", listOf("입문", "초급", "중급", "상급")),
    Sport("티볼", listOf("입문", "초급", "중급")),
    Sport("복싱", listOf("입문", "스파링 초급", "중급", "상급"), sparring = true),
    Sport("주짓수", listOf("화이트", "블루", "퍼플", "브라운+"), sparring = true),
    Sport("레슬링", listOf("입문", "초급", "중급", "선출"), sparring = true)
)

private val sampleVenues = listOf(
    Venue(
        name = "강남 멀티 스포츠돔",
        sports = listOf("축구", "배구", "배드민턴"),
        location = "서울 강남구 테헤란로 21",
        price = "60,000원 / 1시간",
        rating = "4.8",
        photoLabel = "실내 인조잔디 · 조명 · 샤워실",
        times = listOf("오늘 18:00", "오늘 20:00", "내일 09:00"),
        notice = "팀 경기, 동호회 대관, 단체 예약 가능",
        distance = "1.8km"
    ),
    Venue(
        name = "서초 라켓클럽",
        sports = listOf("테니스", "탁구", "배드민턴"),
        location = "서울 서초구 반포대로 8",
        price = "28,000원 / 1시간",
        rating = "4.6",
        photoLabel = "하드코트 3면 · 라켓 대여",
        times = listOf("오늘 19:00", "내일 07:00", "내일 21:00"),
        notice = "단식, 복식, 레슨 코트 예약 가능",
        distance = "2.4km"
    ),
    Venue(
        name = "마포 베이스필드",
        sports = listOf("야구", "소프트볼", "티볼"),
        location = "서울 마포구 월드컵북로 240",
        price = "120,000원 / 2시간",
        rating = "4.7",
        photoLabel = "타격 케이지 · 기록실 · 주차",
        times = listOf("토 10:00", "토 14:00", "일 16:00"),
        notice = "리그 경기와 가족 티볼 이벤트 운영",
        distance = "6.1km"
    ),
    Venue(
        name = "성수 컴뱃짐",
        sports = listOf("복싱", "주짓수", "레슬링"),
        location = "서울 성동구 아차산로 11",
        price = "15,000원 / 스파링 세션",
        rating = "4.9",
        photoLabel = "매트존 · 링 · 보호장비",
        times = listOf("오늘 21:00", "내일 12:00", "금 20:00"),
        notice = "체급, 실력, 주손 기준 스파링 매칭",
        distance = "4.0km"
    )
)

private fun sportColor(sport: String): Color = when (sport) {
    "축구" -> Color(0xFF00A85A)
    "테니스", "배드민턴", "탁구" -> Color(0xFF2563EB)
    "야구", "소프트볼", "티볼" -> Color(0xFFEF4444)
    "복싱", "주짓수", "레슬링" -> Color(0xFF7C3AED)
    "배구" -> Color(0xFFF59E0B)
    else -> Color(0xFF0F766E)
}

private fun sportIcon(sport: String): ImageVector = when (sport) {
    "축구", "배구" -> Icons.Filled.SportsSoccer
    "테니스", "배드민턴", "탁구" -> Icons.Filled.SportsTennis
    "야구", "소프트볼", "티볼" -> Icons.Filled.SportsBaseball
    "복싱", "주짓수", "레슬링" -> Icons.Filled.FitnessCenter
    else -> Icons.Filled.Storefront
}

@Composable
private fun ExMateApp() {
    var screen by remember { mutableStateOf(Screen.VenueList) }
    val backStack = remember { mutableStateListOf<Screen>() }
    var accountType by remember { mutableStateOf(AccountType.User) }
    var loggedIn by remember { mutableStateOf(false) }
    var selectedVenue by remember { mutableStateOf(sampleVenues.first()) }
    val reservations = remember {
        mutableStateListOf(
            Reservation("서초 라켓클럽", "테니스", "내일 07:00", "확정"),
            Reservation("성수 컴뱃짐", "복싱", "금 20:00", "승인 대기")
        )
    }

    fun go(next: Screen) {
        backStack.add(screen)
        screen = next
    }

    fun replace(next: Screen) {
        backStack.clear()
        screen = next
    }

    fun back() {
        if (backStack.isNotEmpty()) {
            screen = backStack.removeAt(backStack.lastIndex)
        }
    }

    BackHandler(enabled = backStack.isNotEmpty()) {
        back()
    }

    Scaffold { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (screen) {
                Screen.VenueList -> VenueListScreen(
                    loggedIn = loggedIn,
                    reservations = reservations,
                    onLogin = { go(Screen.Login) },
                    onLogout = {
                        loggedIn = false
                        accountType = AccountType.User
                    },
                    onVenueClick = {
                        selectedVenue = it
                        go(Screen.VenueDetail)
                    }
                )

                Screen.Login -> LoginScreen(
                    accountType = accountType,
                    onAccountTypeChange = { accountType = it },
                    onBack = { back() },
                    onLogin = {
                        loggedIn = true
                        replace(if (accountType == AccountType.Owner) Screen.OwnerHome else Screen.VenueList)
                    },
                    onUserSignUp = { go(Screen.UserSignUp) },
                    onOwnerSignUp = { go(Screen.OwnerSignUp) }
                )

                Screen.UserSignUp -> UserSignUpScreen(
                    onBack = { back() },
                    onComplete = {
                        loggedIn = true
                        accountType = AccountType.User
                        replace(Screen.VenueList)
                    }
                )

                Screen.OwnerSignUp -> OwnerSignUpScreen(
                    onBack = { back() },
                    onComplete = {
                        loggedIn = true
                        accountType = AccountType.Owner
                        replace(Screen.OwnerHome)
                    }
                )

                Screen.VenueDetail -> VenueDetailScreen(
                    venue = selectedVenue,
                    loggedIn = loggedIn,
                    onBack = { back() },
                    onBook = {
                        if (loggedIn) go(Screen.Booking) else go(Screen.Login)
                    }
                )

                Screen.Booking -> BookingScreen(
                    venue = selectedVenue,
                    onBack = { back() },
                    onComplete = { sport, time ->
                        reservations.add(Reservation(selectedVenue.name, sport, time, "승인 대기"))
                        replace(Screen.VenueList)
                    }
                )

                Screen.OwnerHome -> OwnerHomeScreen(
                    onAddVenue = { go(Screen.OwnerVenueForm) },
                    onLogout = {
                        loggedIn = false
                        accountType = AccountType.User
                        replace(Screen.VenueList)
                    }
                )

                Screen.OwnerVenueForm -> OwnerVenueFormScreen(
                    onBack = { back() },
                    onComplete = { back() }
                )
            }
        }
    }
}

@Composable
private fun LoginScreen(
    accountType: AccountType,
    onAccountTypeChange: (AccountType) -> Unit,
    onBack: () -> Unit,
    onLogin: () -> Unit,
    onUserSignUp: () -> Unit,
    onOwnerSignUp: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FA))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            TextButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("뒤로")
            }
            Spacer(Modifier.height(18.dp))
            Text("로그인", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            Text(
                "예약, 승인 현황, 스파링 매칭을 계정에 저장합니다.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            SegmentRow(
                options = AccountType.entries.map { it.label },
                selected = accountType.label,
                onSelected = { label ->
                    onAccountTypeChange(AccountType.entries.first { it.label == label })
                }
            )
        }
        item {
            ElevatedPanel {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("아이디 또는 이메일") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("비밀번호") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = onLogin,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A85A))
                ) {
                    Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("로그인")
                }
            }
        }
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("아이디가 없다면?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onUserSignUp) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("사용자 회원가입")
                    }
                    TextButton(onClick = onOwnerSignUp) {
                        Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("운영자 회원가입")
                    }
                }
            }
        }
    }
}

@Composable
private fun UserSignUpScreen(onBack: () -> Unit, onComplete: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var selectedSport by remember { mutableStateOf("축구") }
    var selectedLevel by remember { mutableStateOf("입문") }
    var weightClass by remember { mutableStateOf("") }
    var stance by remember { mutableStateOf("오른손잡이") }
    val currentSport = sports.first { it.name == selectedSport }

    FormScaffold("사용자 회원가입", onBack, "가입 완료", onComplete) {
        OutlinedTextField(name, { name = it }, label = { Text("이름 또는 닉네임") }, modifier = Modifier.fillMaxWidth())
        SectionTitle("관심 종목")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end = 8.dp)) {
            items(sports) { sport ->
                FilterChip(
                    selected = selectedSport == sport.name,
                    onClick = {
                        selectedSport = sport.name
                        selectedLevel = sport.levels.first()
                    },
                    label = { Text(sport.name) }
                )
            }
        }
        SectionTitle("실력 등급")
        SegmentRow(currentSport.levels, selectedLevel) { selectedLevel = it }
        if (currentSport.sparring) {
            SectionTitle("스파링 프로필")
            OutlinedTextField(weightClass, { weightClass = it }, label = { Text("체급 예: 70kg, 라이트급") }, modifier = Modifier.fillMaxWidth())
            SegmentRow(listOf("오른손잡이", "왼손잡이", "양손"), stance) { stance = it }
        }
    }
}

@Composable
private fun OwnerSignUpScreen(onBack: () -> Unit, onComplete: () -> Unit) {
    var businessName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedSports by remember { mutableStateOf(setOf("축구")) }

    FormScaffold("구장 운영자 회원가입", onBack, "운영자 가입 완료", onComplete) {
        OutlinedTextField(businessName, { businessName = it }, label = { Text("상호명") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(location, { location = it }, label = { Text("대표 구장 위치") }, modifier = Modifier.fillMaxWidth())
        SectionTitle("운영 종목")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end = 8.dp)) {
            items(sports) { sport ->
                FilterChip(
                    selected = selectedSports.contains(sport.name),
                    onClick = {
                        selectedSports = if (selectedSports.contains(sport.name)) selectedSports - sport.name else selectedSports + sport.name
                    },
                    label = { Text(sport.name) }
                )
            }
        }
        InfoCard("운영 정보", "가입 후 구장 사진, 가격, 시간표, 승인 방식, 취소 규정을 등록할 수 있습니다.")
    }
}

@Composable
private fun VenueListScreen(
    loggedIn: Boolean,
    reservations: List<Reservation>,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
    onVenueClick: (Venue) -> Unit
) {
    var tab by remember { mutableStateOf(HomeTab.Venues) }
    var selectedSport by remember { mutableStateOf("전체") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FA))
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(14.dp))
            AppHeader(
                loggedIn = loggedIn,
                onLogin = onLogin,
                onLogout = onLogout
            )
            SearchPanel()
            SegmentRow(HomeTab.entries.map { it.label }, tab.label) { label ->
                tab = HomeTab.entries.first { it.label == label }
            }
        }
        when (tab) {
            HomeTab.Venues -> {
                item {
                    SportPicker(selectedSport = selectedSport, onSelect = { selectedSport = it })
                }
                item {
                    AvailableNowRow(selectedSport = selectedSport)
                }
                val filtered = sampleVenues.filter { selectedSport == "전체" || it.sports.contains(selectedSport) }
                items(filtered) { venue ->
                    VenueCard(venue = venue, onClick = { onVenueClick(venue) })
                }
            }

            HomeTab.Sparring -> item {
                SparringPanel(loggedIn = loggedIn, onLogin = onLogin)
            }

            HomeTab.Reservations -> {
                if (loggedIn) {
                    items(reservations) { reservation -> ReservationCard(reservation) }
                } else {
                    item {
                        LoginRequiredPanel(onLogin)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AvailableNowRow(selectedSport: String) {
    val venues = sampleVenues.filter { selectedSport == "전체" || it.sports.contains(selectedSport) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Schedule, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
            Text("빠른 예약", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(end = 8.dp)) {
            items(venues.flatMap { venue -> venue.times.take(2).map { venue to it } }) { (venue, time) ->
                QuickTimeCard(venue = venue, time = time)
            }
        }
    }
}

@Composable
private fun QuickTimeCard(venue: Venue, time: String) {
    val accent = sportColor(venue.sports.first())
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        modifier = Modifier.widthIn(min = 168.dp)
    ) {
        Column(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.10f), Color.White)))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
                Text(time, fontWeight = FontWeight.Black, color = accent)
            }
            Text(venue.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(venue.price, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AppHeader(loggedIn: Boolean, onLogin: () -> Unit, onLogout: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF00A85A), Color(0xFF2DD4BF)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.SportsSoccer, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
                Text("ExMate", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            }
            Text("가까운 구장과 매칭을 빠르게 찾기", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = if (loggedIn) onLogout else onLogin) {
            Icon(
                if (loggedIn) Icons.Filled.Logout else Icons.Filled.Login,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.size(6.dp))
            Text(if (loggedIn) "로그아웃" else "로그인")
        }
    }
}

@Composable
private fun SearchPanel() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(Color(0xFF111827), Color(0xFF065F46), Color(0xFF00A85A))))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text("서울 강남구", color = Color.White, fontWeight = FontWeight.Bold)
                Text("오늘 예약 가능한 구장", color = Color(0xFFD1FAE5))
            }
            Pill("위치 변경", background = Color.White.copy(alpha = 0.18f), contentColor = Color.White)
        }
    }
}

@Composable
private fun SportPicker(selectedSport: String, onSelect: (String) -> Unit) {
    val names = listOf("전체") + sports.map { it.name }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("종목", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end = 8.dp)) {
            items(names) { name ->
                val selected = selectedSport == name
                val color = if (name == "전체") Color(0xFF111827) else sportColor(name)
                Card(
                    onClick = { onSelect(name) },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) color else Color.White
                    ),
                    border = BorderStroke(1.dp, if (selected) color else Color(0xFFE5E7EB))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            if (name == "전체") Icons.Filled.Search else sportIcon(name),
                            contentDescription = null,
                            tint = if (selected) Color.White else color,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            name,
                            color = if (selected) Color.White else Color(0xFF111827),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SportChipRow(
    selectedSports: Set<String>,
    onToggle: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end = 8.dp)) {
        items(sports) { sport ->
            val selected = selectedSports.contains(sport.name)
            val color = sportColor(sport.name)
            FilterChip(
                selected = selected,
                onClick = { onToggle(sport.name) },
                label = { Text(sport.name) },
                leadingIcon = {
                    Icon(
                        sportIcon(sport.name),
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun VenueDetailScreen(venue: Venue, loggedIn: Boolean, onBack: () -> Unit, onBook: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FA))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TextButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("뒤로")
            }
            VenueHero(venue)
        }
        item {
            ElevatedPanel {
                SectionTitle("예약 가능 시간")
                venue.times.forEach { time -> TimeRow(time, "예약 가능", Icons.Filled.Schedule) }
            }
        }
        item {
            InfoCard("구장 안내", venue.notice)
            Button(
                onClick = onBook,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = sportColor(venue.sports.first()))
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(if (loggedIn) "예약하기" else "로그인하고 예약하기")
            }
        }
    }
}

@Composable
private fun BookingScreen(venue: Venue, onBack: () -> Unit, onComplete: (String, String) -> Unit) {
    var sport by remember { mutableStateOf(venue.sports.first()) }
    var time by remember { mutableStateOf(venue.times.first()) }
    var memo by remember { mutableStateOf("") }

    FormScaffold("예약 신청", onBack, "예약 요청 보내기", { onComplete(sport, time) }) {
        Text(venue.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        SegmentRow(venue.sports, sport) { sport = it }
        SectionTitle("시간 선택")
        SegmentRow(venue.times, time) { time = it }
        OutlinedTextField(
            value = memo,
            onValueChange = { memo = it },
            label = { Text("요청 사항 예: 장비 대여, 팀명, 인원") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun OwnerHomeScreen(onAddVenue: () -> Unit, onLogout: () -> Unit) {
    var tab by remember { mutableStateOf(OwnerTab.Venues) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FA))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("운영자 센터", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text("구장, 시간표, 예약 요청 관리", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onLogout) { Text("로그아웃") }
            }
            SegmentRow(OwnerTab.entries.map { it.label }, tab.label) { label ->
                tab = OwnerTab.entries.first { it.label == label }
            }
        }
        when (tab) {
            OwnerTab.Venues -> {
                item {
                    Button(onClick = onAddVenue, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("새 구장 등록")
                    }
                }
                items(sampleVenues.take(2)) { venue -> VenueCard(venue = venue, onClick = {}) }
            }

            OwnerTab.Schedule -> item { OwnerSchedulePanel() }
            OwnerTab.Requests -> item { ReservationRequestPanel() }
        }
    }
}

@Composable
private fun OwnerVenueFormScreen(onBack: () -> Unit, onComplete: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf("") }
    var times by remember { mutableStateOf("") }
    var selectedSports by remember { mutableStateOf(setOf("축구")) }

    FormScaffold("구장 등록", onBack, "저장", onComplete) {
        OutlinedTextField(name, { name = it }, label = { Text("구장명") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(location, { location = it }, label = { Text("위치") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(price, { price = it }, label = { Text("가격 예: 시간당 40,000원") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(photo, { photo = it }, label = { Text("사진 URL 또는 업로드 메모") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(times, { times = it }, label = { Text("예약 가능 시간 예: 월 18:00, 수 20:00") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        SectionTitle("제공 종목")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end = 8.dp)) {
            items(sports) { sport ->
                FilterChip(
                    selected = selectedSports.contains(sport.name),
                    onClick = {
                        selectedSports = if (selectedSports.contains(sport.name)) selectedSports - sport.name else selectedSports + sport.name
                    },
                    label = { Text(sport.name) }
                )
            }
        }
    }
}

@Composable
private fun VenueCard(venue: Venue, onClick: () -> Unit) {
    val accent = sportColor(venue.sports.first())
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.10f), Color.White, Color.White)))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VenueThumb(venue)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(venue.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                        Text(venue.distance, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    venue.sports.take(3).forEach { sport ->
                        MiniSportPill(sport)
                    }
                }
                Text(venue.location, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(venue.price, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(15.dp))
                    Text(" ${venue.rating} · ${venue.photoLabel}", color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun VenueHero(venue: Venue) {
    val accent = sportColor(venue.sports.first())
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF111827), accent, Color(0xFF2DD4BF)))),
            contentAlignment = Alignment.BottomStart
        ) {
            Column(Modifier.padding(18.dp)) {
                Icon(sportIcon(venue.sports.first()), contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                Spacer(Modifier.height(8.dp))
                Text(venue.photoLabel, color = Color.White, fontWeight = FontWeight.Bold)
                Text(venue.name, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            venue.sports.forEach { MiniSportPill(it) }
        }
        Text(venue.location)
        Text(venue.price, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun VenueThumb(venue: Venue) {
    val color = sportColor(venue.sports.first())
    Box(
        modifier = Modifier
            .size(88.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.72f)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(sportIcon(venue.sports.first()), contentDescription = null, tint = Color.White, modifier = Modifier.size(27.dp))
            Text(venue.sports.first(), color = Color.White, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun MiniSportPill(sport: String) {
    val color = sportColor(sport)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(sportIcon(sport), contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
        Text(sport, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SparringPanel(loggedIn: Boolean, onLogin: () -> Unit) {
    ElevatedPanel {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(22.dp))
            SectionTitle("스파링 매칭")
        }
        Text("체급, 실력, 주손, 룰, 보호장비 기준으로 상대와 장소를 함께 찾습니다.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        PreferenceRow("추천", "성수 컴뱃짐 · 오늘 21:00")
        PreferenceRow("조건", "복싱 중급 · 70kg · 오른손잡이")
        if (!loggedIn) {
            Button(
                onClick = onLogin,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
            ) {
                Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("로그인하고 매칭 보기")
            }
        }
    }
}

@Composable
private fun OwnerSchedulePanel() {
    ElevatedPanel {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Schedule, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(22.dp))
            SectionTitle("운영 시간")
        }
        TimeRow("월·수·금 18:00-23:00", "반복 오픈", Icons.Filled.Schedule)
        TimeRow("토 10:00-18:00", "팀 경기 우선", Icons.Filled.SportsSoccer)
        TimeRow("일 14:00-20:00", "대관 가능", Icons.Filled.Storefront)
    }
}

@Composable
private fun ReservationRequestPanel() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ReservationCard(Reservation("강남 멀티 스포츠돔", "축구", "오늘 20:00", "승인 필요"))
        ReservationCard(Reservation("성수 컴뱃짐", "복싱", "금 20:00", "체급 확인 필요"))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = {}, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.size(6.dp))
                Text("승인")
            }
            OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.size(6.dp))
                Text("거절")
            }
        }
    }
}

@Composable
private fun LoginRequiredPanel(onLogin: () -> Unit) {
    ElevatedPanel {
        Text("예약 내역은 로그인 후 확인할 수 있습니다.", fontWeight = FontWeight.Bold)
        Button(onClick = onLogin, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("로그인")
        }
    }
}

@Composable
private fun ReservationCard(reservation: Reservation) {
    OutlinedCard(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(reservation.venue, fontWeight = FontWeight.Bold)
            Text("${reservation.sport} · ${reservation.time}")
            Text(reservation.status, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TimeRow(time: String, status: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF0FDF4))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF00A85A), modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(8.dp))
        Text(time, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(status, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PreferenceRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FormScaffold(
    title: String,
    onBack: () -> Unit,
    primaryText: String,
    onPrimary: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FA))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TextButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("뒤로")
            }
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        }
        item {
            ElevatedPanel(content = content)
        }
        item {
            Button(onClick = onPrimary, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(primaryText)
            }
        }
    }
}

@Composable
private fun ElevatedPanel(content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun InfoCard(title: String, body: String) {
    OutlinedCard(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Pill(
    text: String,
    background: Color = Color(0xFFE8F5EF),
    contentColor: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = contentColor, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SegmentRow(options: List<String>, selected: String, onSelected: (String) -> Unit) {
    if (options.size > 3) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(options) { option ->
                SegmentChip(
                    text = option,
                    selected = option == selected,
                    modifier = Modifier.widthIn(min = 92.dp),
                    onClick = { onSelected(option) }
                )
            }
        }
        return
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFE6E8EB))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            SegmentChip(
                text = option,
                selected = option == selected,
                modifier = Modifier.weight(1f),
                onClick = { onSelected(option) }
            )
        }
    }
}

@Composable
private fun SegmentChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) Color.White else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExMatePreview() {
    ExMateTheme(dynamicColor = false) {
        ExMateApp()
    }
}
