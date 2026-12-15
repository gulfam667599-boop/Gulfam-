package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.SiratCopy
import com.example.data.local.AuthenticIslamicCatalog
import com.example.data.model.HijriDateInfo
import com.example.data.model.PrayerTimeEntry
import com.example.ui.components.IslamicGeometricPattern
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald900
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Gold300
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import java.util.Calendar

data class HomeFeatureCard(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val isAccent: Boolean = false
)

@Composable
fun HomeScreen(
    copy: SiratCopy,
    language: AppLanguage,
    cityName: String,
    nextPrayer: PrayerTimeEntry?,
    hijriDate: HijriDateInfo,
    isSignedIn: Boolean,
    userDisplayName: String?,
    onOpenLanguageSelector: () -> Unit,
    onNavigate: (String) -> Unit
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }

    val dayIndex = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val dailyVerse = remember(dayIndex) {
        AuthenticIslamicCatalog.dailyVerses[dayIndex % AuthenticIslamicCatalog.dailyVerses.size]
    }

    val spotlightAiCard = remember(copy) {
        HomeFeatureCard(
            route = "ai_guide",
            title = copy.cardAiGuide,
            subtitle = "Ask Quran, Hadith & Fiqh questions directly",
            icon = Icons.Filled.AutoAwesome,
            isAccent = true
        )
    }

    val cards = remember(copy, hijriDate) {
        listOf(
            HomeFeatureCard("quran_list", copy.cardQuran, "114 Surahs · Audio", Icons.Filled.MenuBook),
            HomeFeatureCard("hadith", copy.cardHadith, "Bukhari, Muslim & more", Icons.Outlined.LibraryBooks),
            HomeFeatureCard("duas", copy.cardDuas, "Morning & Evening", Icons.Filled.VolunteerActivism),
            HomeFeatureCard("prayer_times", copy.cardPrayer, "Accurate Salah Schedule", Icons.Filled.AccessTime),
            HomeFeatureCard("hijri_calendar", copy.cardHijri, "${hijriDate.monthNameEnglish} ${hijriDate.year} AH", Icons.Filled.CalendarMonth),
            HomeFeatureCard("qibla", copy.cardQibla, "Live Kaaba Bearing", Icons.Filled.Explore),
            HomeFeatureCard("tasbeeh", copy.cardTasbeeh, "Dhikr Counter", Icons.Filled.TouchApp),
            HomeFeatureCard("zakat", copy.cardZakat, "Nisab & 2.5% Guide", Icons.Filled.AccountBalance),
            HomeFeatureCard("education", copy.cardEducation, "Wudu, Salah & Halal", Icons.Filled.School),
            HomeFeatureCard("hajj_umrah", copy.cardHajj, "Pilgrimage Guide", Icons.Filled.FlightTakeoff),
            HomeFeatureCard("shopping", copy.cardShopping, "Authorized Stores", Icons.Filled.ShoppingBag),
            HomeFeatureCard("videos", copy.cardVideos, "Verified Lectures", Icons.Filled.PlayCircle),
            HomeFeatureCard("nearby_mosques", copy.cardMosques, "Open Maps Nearby", Icons.Filled.Mosque)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // World-Class Hero Sanctuary Banner
            item(span = { GridItemSpan(columns) }) {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    border = BorderStroke(1.5.dp, Gold400.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.height(236.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_sanctuary_1797341463067),
                            contentDescription = "SIRAT Sanctuary Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Emerald950.copy(alpha = 0.58f),
                                            Emerald900.copy(alpha = 0.34f),
                                            Emerald950.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        IslamicGeometricPattern(
                            modifier = Modifier.fillMaxSize(),
                            lineColor = Gold300.copy(alpha = 0.12f)
                        )
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = copy.appTitle,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (isSignedIn && !userDisplayName.isNullOrBlank()) {
                                            "Assalamu alaykum, $userDisplayName"
                                        } else {
                                            copy.appSubtitle
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFE6FAF1)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.18f),
                                    border = BorderStroke(1.2.dp, Gold300.copy(alpha = 0.85f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onOpenLanguageSelector)
                                        .testTag("home_language_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Language,
                                            contentDescription = copy.changeLanguage,
                                            tint = Gold300,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = language.nativeName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${hijriDate.day} ${hijriDate.monthNameEnglish} ${hijriDate.year} AH",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Gold300
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "$cityName · ${hijriDate.gregorianFormatted}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFF3FAF7),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (nextPrayer != null) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = Gold500.copy(alpha = 0.28f),
                                        border = BorderStroke(1.2.dp, Gold300),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable { onNavigate("prayer_times") }
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = copy.nextPrayerLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Gold300
                                            )
                                            Text(
                                                text = "${nextPrayer.name} · ${nextPrayer.timeFormatted}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Ayah & Reminder Card
            item(span = { GridItemSpan(columns) }) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = copy.dailyAyahTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = dailyVerse.third,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = dailyVerse.first,
                            fontFamily = ArabicFontFamily,
                            fontSize = 26.sp,
                            lineHeight = 44.sp,
                            textAlign = TextAlign.End,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dailyVerse.second,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Spotlight Card: AI Islamic Guide
            item(span = { GridItemSpan(columns) }) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Emerald900),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    border = BorderStroke(1.5.dp, Gold400.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onNavigate(spotlightAiCard.route) }
                        .testTag("home_card_${spotlightAiCard.route}")
                ) {
                    Box {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Emerald950, Emerald900, Emerald800)
                                    )
                                )
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.2.dp, Gold300),
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = spotlightAiCard.icon,
                                        contentDescription = spotlightAiCard.title,
                                        tint = Gold300,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = spotlightAiCard.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = spotlightAiCard.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE6FAF1)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Gold300
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open AI Guide",
                                    tint = Emerald950,
                                    modifier = Modifier.padding(10.dp).size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Remaining 13 Islamic Services Grid
            itemsIndexed(cards, key = { _, item -> item.route }) { index, card ->
                AnimatedVisibility(
                    visible = revealed,
                    enter = fadeIn(tween(220, delayMillis = (index * 20).coerceAtMost(220))) +
                        slideInVertically(tween(240, delayMillis = (index * 20).coerceAtMost(220))) { it / 6 }
                ) {
                    FeatureGridCard(
                        card = card,
                        onClick = { onNavigate(card.route) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureGridCard(
    card: HomeFeatureCard,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(144.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("home_card_${card.route}")
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = card.icon,
                        contentDescription = card.title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = card.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
