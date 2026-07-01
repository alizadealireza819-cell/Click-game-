package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.viewmodel.ClickIndicator
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.Achievement
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class NavigationTabItem(
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClickerGameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val isFa = gameState.selectedLanguage == "fa"
    fun t(en: String, fa: String): String = if (isFa) fa else en

    val floatingTexts by viewModel.floatingTexts.collectAsStateWithLifecycle()
    val offlineEarnings by viewModel.offlineEarnings.collectAsStateWithLifecycle()
    
    // Power-up states
    val quantumActive by viewModel.quantumOverchargeActive.collectAsStateWithLifecycle()
    val quantumTime by viewModel.quantumOverchargeTimeRemaining.collectAsStateWithLifecycle()
    val quantumCooldown by viewModel.quantumOverchargeCooldownRemaining.collectAsStateWithLifecycle()

    val autoPulseActive by viewModel.autoPulseActive.collectAsStateWithLifecycle()
    val autoPulseTime by viewModel.autoPulseTimeRemaining.collectAsStateWithLifecycle()
    val autoPulseCooldown by viewModel.autoPulseCooldownRemaining.collectAsStateWithLifecycle()

    val chronosActive by viewModel.overdriveActive.collectAsStateWithLifecycle()
    val chronosTime by viewModel.overdriveTimeRemaining.collectAsStateWithLifecycle()
    val chronosCooldown by viewModel.overdriveCooldownRemaining.collectAsStateWithLifecycle()

    val fluxCooldown by viewModel.fluxCooldownRemaining.collectAsStateWithLifecycle()

    // Achievement Toast popup
    val achievementToast by viewModel.achievementToast.collectAsStateWithLifecycle()

    var showStatsDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) } // 0: Core, 1: Upgrades, 2: Power-Ups, 3: Achievements
    var achievementSubTab by remember { mutableStateOf(0) } // 0: Badges, 1: Leaderboard
    var showNameEditDialog by remember { mutableStateOf(false) }
    var tempNameText by remember { mutableStateOf("") }

    // local particle system
    val sparks = remember { mutableStateListOf<SciFiSpark>() }

    // Tick sparks at 60fps
    LaunchedEffect(sparks.size) {
        if (sparks.isNotEmpty()) {
            while (sparks.isNotEmpty()) {
                withFrameMillis { _ ->
                    val iterator = sparks.iterator()
                    while (iterator.hasNext()) {
                        val s = iterator.next()
                        s.life--
                        if (s.life <= 0) {
                            iterator.remove()
                        } else {
                            s.x += s.vx
                            s.y += s.vy
                            s.vy += 0.2f // subatomic gravity!
                        }
                    }
                }
            }
        }
    }

    // Dynamic Theme colors based on selectedThemeIndex
    val currentThemeIndex = gameState.selectedThemeIndex
    val currentTheme = com.example.ui.theme.GameThemes.presets.getOrElse(currentThemeIndex) {
        com.example.ui.theme.GameThemes.presets[0]
    }
    val themeBg = currentTheme.bg
    val themeText = currentTheme.text
    val themeLabel = currentTheme.label
    val themeScore = currentTheme.score
    val themePrimary = currentTheme.primary
    val themeCard = currentTheme.card
    val themeCardBorder = currentTheme.cardBorder
    val themeBadgeBg = currentTheme.badgeBg
    val themeActiveBg = currentTheme.activeBg
    val themeLightGlow = currentTheme.lightGlow
    val isDark = currentTheme.isDark

    // Pulsing background animation for active boosts
    val isAnyBoostActive = quantumActive || autoPulseActive || chronosActive
    val infiniteTransition = rememberInfiniteTransition(label = "boostPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeBg)
    ) {
        // Active visual background glow for active boosts
        if (isAnyBoostActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(pulseAlpha)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                if (quantumActive) Color(0xFFD0BCFF)
                                else if (autoPulseActive) Color(0xFF2E7D32)
                                else Color(0xFFFF9100),
                                Color.Transparent
                            ),
                            radius = 1200f
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Title, Theme toggle, Stats & Reset
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = t("QUANTUM CORE", "هسته کوانتومی"),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        color = themeScore,
                        shadow = Shadow(
                            color = themeLightGlow.copy(alpha = 0.6f),
                            blurRadius = 8f
                        )
                    )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Language Switcher Button
                    IconButton(
                        onClick = { viewModel.toggleLanguage() },
                        modifier = Modifier.testTag("language_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Toggle Language",
                            tint = themePrimary
                        )
                    }

                    // Theme Switcher Button
                    IconButton(
                        onClick = {
                            if (isDark) {
                                viewModel.selectTheme(6) // Select Sol Invictus (Light)
                            } else {
                                viewModel.selectTheme(0) // Select Dark Nebula (Dark)
                            }
                        },
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.Brightness7 else Icons.Default.Brightness4,
                            contentDescription = "Toggle Theme",
                            tint = themePrimary
                        )
                    }

                    IconButton(
                        onClick = { showStatsDialog = true },
                        modifier = Modifier.testTag("stats_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Show Stats",
                            tint = themePrimary
                        )
                    }

                    IconButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag("reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Game",
                            tint = Color.Red.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // High-fidelity Stats Board
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(themeCard)
                    .border(1.dp, themeCardBorder, RoundedCornerShape(24.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = t("RESERVE ENERGY", "ذخیره انرژی"),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = themeLabel,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = viewModel.formatEnergy(gameState.energy),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = themeScore,
                        fontSize = 50.sp,
                        letterSpacing = (-1.5).sp,
                        shadow = Shadow(
                            color = themeLightGlow.copy(alpha = 0.5f),
                            blurRadius = 12f
                        )
                    ),
                    modifier = Modifier.testTag("energy_counter")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(themeBadgeBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "production rate",
                            tint = themeScore,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${viewModel.formatEnergy(viewModel.calculateCurrentProductionRate(gameState))} ${t("/ sec", "/ ثانیه")}",
                            color = themeScore,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tab content box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                when (selectedTab) {
                    0 -> {
                        // CORE TAPPER TAB
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Main interactive tapper area
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                var isPressed by remember { mutableStateOf(false) }
                                val scaleValue by animateFloatAsState(
                                    targetValue = if (isPressed) 0.93f else 1.0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    ),
                                    label = "coreScale"
                                )

                                val density = LocalDensity.current
                                val coreSizePx = with(density) { 185.dp.toPx() }

                                // Ambient Radial Glow
                                Box(
                                    modifier = Modifier
                                        .size(240.dp)
                                        .scale(scaleValue)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(themeLightGlow.copy(alpha = 0.35f), Color.Transparent),
                                                radius = 400f
                                            )
                                        )
                                )

                                // Draw SciFi Spark Particles
                                androidx.compose.foundation.Canvas(
                                    modifier = Modifier.matchParentSize()
                                ) {
                                    val centerX = size.width / 2f
                                    val centerY = size.height / 2f
                                    sparks.forEach { spark ->
                                        val pct = spark.life.toFloat() / spark.maxLife.toFloat()
                                        if (pct > 0f) {
                                            drawCircle(
                                                color = spark.color,
                                                radius = spark.size * pct,
                                                center = Offset(centerX + spark.x, centerY + spark.y),
                                                alpha = pct
                                            )
                                        }
                                    }
                                }

                                // Tapper Core
                                Box(
                                    modifier = Modifier
                                        .size(185.dp)
                                        .scale(scaleValue)
                                        .clip(RoundedCornerShape(48.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(themePrimary, themeScore)
                                            )
                                        )
                                        .border(
                                            4.dp,
                                            themeCardBorder,
                                            RoundedCornerShape(48.dp)
                                        )
                                        .pointerInput(Unit) {
                                            detectTapGestures(
                                                onPress = { offset ->
                                                    isPressed = true
                                                    viewModel.clickCore(offset.x, offset.y)
                                                    
                                                    // Generate 15 retro sci-fi spark particles radiating from tap offset!
                                                    val sparkColors = listOf(themePrimary, themeLightGlow, themeScore, Color.White)
                                                    val localCenterX = coreSizePx / 2f
                                                    val localCenterY = coreSizePx / 2f
                                                    val relX = offset.x - localCenterX
                                                    val relY = offset.y - localCenterY
                                                    
                                                    repeat(15) {
                                                        val angle = (0..360).random() * (Math.PI / 180.0)
                                                        val speed = (3..12).random().toFloat()
                                                        sparks.add(
                                                            SciFiSpark(
                                                                x = relX,
                                                                y = relY,
                                                                vx = (kotlin.math.cos(angle) * speed).toFloat(),
                                                                vy = (kotlin.math.sin(angle) * speed).toFloat(),
                                                                color = sparkColors.random(),
                                                                size = (4..12).random().toFloat(),
                                                                maxLife = (15..35).random(),
                                                                life = (15..35).random()
                                                            )
                                                        )
                                                    }
                                                    tryAwaitRelease()
                                                    isPressed = false
                                                }
                                            )
                                        }
                                        .testTag("energy_core"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_energy_core),
                                        contentDescription = "Energy Core",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .alpha(0.5f)
                                    )

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Bolt,
                                            contentDescription = "Tap",
                                            tint = Color.White,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Text(
                                            text = "HARVEST ENERGY",
                                            color = Color.White,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            letterSpacing = 1.2.sp
                                        )
                                    }
                                }

                                // Active Multipliers floating badge
                                val currentMult = if (quantumActive && chronosActive) "10.0x"
                                                 else if (quantumActive) "5.0x"
                                                 else if (chronosActive) "2.0x"
                                                 else "1.0x"
                                Box(
                                    modifier = Modifier
                                        .offset(x = 80.dp, y = (-70).dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(themeCard)
                                        .border(1.dp, themeLightGlow, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "x$currentMult",
                                        color = themePrimary,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                }

                                // Active Booster indicators
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (quantumActive) {
                                        ActivePowerUpPill(name = t("Quantum Overcharge (5x)", "شارژ فوق‌العاده کوانتومی (۵ برابر)"), time = quantumTime, maxTime = 15f, color = Color(0xFFD0BCFF))
                                    }
                                    if (autoPulseActive) {
                                        ActivePowerUpPill(name = t("Auto-Pulse Turbine (10 clicks/s)", "توربین پالس خودکار (۱۰ کلیک/ثانیه)"), time = autoPulseTime, maxTime = 15f, color = Color(0xFF2E7D32))
                                    }
                                    if (chronosActive) {
                                        ActivePowerUpPill(name = t("Chronos Warp (2x global yield)", "شتاب‌دهنده زمان (۲ برابر بازدهی)"), time = chronosTime, maxTime = 20f, color = Color(0xFFFF9100))
                                    }
                                }

                                // Floating text indicators
                                floatingTexts.forEach { indicator ->
                                    key(indicator.id) {
                                        FloatingIndicator(indicator = indicator, color = themePrimary)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // 20 Themes Row
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = "COSMIC COLORWAYS (20 THEMES)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = themeLabel,
                                        letterSpacing = 1.2.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                androidx.compose.foundation.lazy.LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(end = 16.dp)
                                ) {
                                    items(com.example.ui.theme.GameThemes.presets) { themePreset ->
                                        val isSelected = themePreset.id == currentThemeIndex
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(themePreset.bg)
                                                .border(
                                                    width = if (isSelected) 3.dp else 1.dp,
                                                    color = if (isSelected) themePrimary else themePreset.cardBorder,
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .clickable { viewModel.selectTheme(themePreset.id) }
                                                .padding(2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                // Mini dots of primary & score colors
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(themePreset.primary))
                                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(themePreset.score))
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = themePreset.name.take(4),
                                                    fontSize = 7.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = themePreset.text,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        // UPGRADES TAB
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp)
                        ) {
                            Text(
                                text = t("UPGRADES & AUTOMATION", "ارتقاها و خودکارسازی"),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = themeLabel,
                                    letterSpacing = 1.2.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                item {
                                    UpgradeCard(
                                        name = t("Quantum Laser", "لیزر کوانتومی"),
                                        description = t("Increases direct energy harvested per click", "افزایش انرژی برداشت‌شده در هر کلیک"),
                                        level = gameState.clickPowerLevel,
                                        cost = viewModel.getClickUpgradeCost(gameState),
                                        benefitText = t("+1 Energy / click", "+۱ انرژی / کلیک"),
                                        icon = Icons.Default.Bolt,
                                        tint = themePrimary,
                                        userEnergy = gameState.energy,
                                        onUpgrade = { viewModel.upgradeClickPower() },
                                        themeCard = themeCard,
                                        themeCardBorder = themeCardBorder,
                                        themeText = themeText,
                                        themeLabel = themeLabel,
                                        themeScore = themeScore,
                                        themeBadgeBg = themeBadgeBg,
                                        themePrimary = themePrimary,
                                        modifier = Modifier.testTag("upgrade_click")
                                    )
                                }

                                item {
                                    UpgradeCard(
                                        name = t("Auto-Drone", "پهپاد خودکار"),
                                        description = t("Autonomous drones harvesting ambient energy", "پهپادهای خودگردان برای جمع‌آوری انرژی محیطی"),
                                        level = gameState.droneLevel,
                                        cost = viewModel.getDroneUpgradeCost(gameState),
                                        benefitText = t("+0.5 Energy / sec", "+۰.۵ انرژی / ثانیه"),
                                        icon = Icons.Default.PrecisionManufacturing,
                                        tint = Color(0xFF2E7D32),
                                        userEnergy = gameState.energy,
                                        onUpgrade = { viewModel.upgradeDrone() },
                                        themeCard = themeCard,
                                        themeCardBorder = themeCardBorder,
                                        themeText = themeText,
                                        themeLabel = themeLabel,
                                        themeScore = themeScore,
                                        themeBadgeBg = themeBadgeBg,
                                        themePrimary = themePrimary,
                                        modifier = Modifier.testTag("upgrade_drone")
                                    )
                                }

                                item {
                                    UpgradeCard(
                                        name = t("Quantum Reactor", "راکتور کوانتومی"),
                                        description = t("Subatomic fusion core that accelerates harvest", "هسته همجوشی زیراتمی برای شتاب‌دهی برداشت"),
                                        level = gameState.reactorLevel,
                                        cost = viewModel.getReactorUpgradeCost(gameState),
                                        benefitText = t("+4.0 Energy / sec", "+۴.۰ انرژی / ثانیه"),
                                        icon = Icons.Default.Settings,
                                        tint = themeScore,
                                        userEnergy = gameState.energy,
                                        onUpgrade = { viewModel.upgradeReactor() },
                                        themeCard = themeCard,
                                        themeCardBorder = themeCardBorder,
                                        themeText = themeText,
                                        themeLabel = themeLabel,
                                        themeScore = themeScore,
                                        themeBadgeBg = themeBadgeBg,
                                        themePrimary = themePrimary,
                                        modifier = Modifier.testTag("upgrade_reactor")
                                    )
                                }

                                item {
                                    UpgradeCard(
                                        name = t("Fusion Generator", "ژنراتور همجوشی"),
                                        description = t("Giant stellar core generator producing massive yield", "ژنراتور غول‌پیکر هسته ستاره‌ای با بازدهی عظیم"),
                                        level = gameState.fusionLevel,
                                        cost = viewModel.getFusionUpgradeCost(gameState),
                                        benefitText = t("+35.0 Energy / sec", "+۳۵.۰ انرژی / ثانیه"),
                                        icon = Icons.Default.LocalFireDepartment,
                                        tint = Color(0xFFFF9100),
                                        userEnergy = gameState.energy,
                                        onUpgrade = { viewModel.upgradeFusion() },
                                        themeCard = themeCard,
                                        themeCardBorder = themeCardBorder,
                                        themeText = themeText,
                                        themeLabel = themeLabel,
                                        themeScore = themeScore,
                                        themeBadgeBg = themeBadgeBg,
                                        themePrimary = themePrimary,
                                        modifier = Modifier.testTag("upgrade_fusion")
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        // POWER-UPS TAB
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp)
                        ) {
                            Text(
                                text = t("SPECIAL POWER-UPS (TEMPORARY EFFECT)", "افزاینده‌های ویژه (اثر موقت)"),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = themeLabel,
                                    letterSpacing = 1.2.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                item {
                                    PurchasablePowerUpCard(
                                        name = t("Quantum Overcharge", "شارژ فوق‌العاده کوانتومی"),
                                        effect = t("Massively boosts click value by 5.0x for 15s", "افزایش فوق‌العاده ارزش کلیک به میزان ۵ برابر به مدت ۱۵ ثانیه"),
                                        cost = 200.0,
                                        cooldown = quantumCooldown,
                                        isActive = quantumActive,
                                        timeRemaining = quantumTime,
                                        icon = Icons.Default.Bolt,
                                        color = Color(0xFF9E91E2),
                                        userEnergy = gameState.energy,
                                        onActivate = { viewModel.activateQuantumOvercharge() },
                                        themeCard = themeCard,
                                        themeCardBorder = themeCardBorder,
                                        themeText = themeText,
                                        themeLabel = themeLabel,
                                        themeScore = themeScore,
                                        themePrimary = themePrimary,
                                        themeActiveBg = themeActiveBg
                                    )
                                }

                                item {
                                    PurchasablePowerUpCard(
                                        name = t("Auto-Pulse Turbine", "توربین پالس خودکار"),
                                        effect = t("Automates click action at 10 clicks/s for 15s", "اتوماسیون عمل کلیک با سرعت ۱۰ کلیک در ثانیه به مدت ۱۵ ثانیه"),
                                        cost = 400.0,
                                        cooldown = autoPulseCooldown,
                                        isActive = autoPulseActive,
                                        timeRemaining = autoPulseTime,
                                        icon = Icons.Default.PrecisionManufacturing,
                                        color = Color(0xFF2E7D32),
                                        userEnergy = gameState.energy,
                                        onActivate = { viewModel.activateAutoPulse() },
                                        themeCard = themeCard,
                                        themeCardBorder = themeCardBorder,
                                        themeText = themeText,
                                        themeLabel = themeLabel,
                                        themeScore = themeScore,
                                        themePrimary = themePrimary,
                                        themeActiveBg = themeActiveBg
                                    )
                                }

                                item {
                                    PurchasablePowerUpCard(
                                        name = t("Chronos Warp", "شتاب‌دهنده زمان"),
                                        effect = t("Doubles all production and click gains for 20s", "دوبرابر کردن تمام درآمدهای کلیک و تولید خودکار به مدت ۲۰ ثانیه"),
                                        cost = 800.0,
                                        cooldown = chronosCooldown,
                                        isActive = chronosActive,
                                        timeRemaining = chronosTime,
                                        icon = Icons.Default.Rocket,
                                        color = Color(0xFFFF9100),
                                        userEnergy = gameState.energy,
                                        onActivate = { viewModel.activateOverdrive() },
                                        themeCard = themeCard,
                                        themeCardBorder = themeCardBorder,
                                        themeText = themeText,
                                        themeLabel = themeLabel,
                                        themeScore = themeScore,
                                        themePrimary = themePrimary,
                                        themeActiveBg = themeActiveBg
                                    )
                                }

                                item {
                                    PurchasablePowerUpCard(
                                        name = t("Subatomic Supernova", "ابرنواختر زیراتمی"),
                                        effect = t("Instantly harvest 45 seconds of energy", "برداشت فوری معادل ۴۵ ثانیه تولید خودکار انرژی"),
                                        cost = 150.0,
                                        cooldown = fluxCooldown,
                                        isActive = false,
                                        timeRemaining = 0f,
                                        icon = Icons.Default.Token,
                                        color = Color(0xFF00B0FF),
                                        userEnergy = gameState.energy,
                                        onActivate = { viewModel.activateInstantFlux() },
                                        themeCard = themeCard,
                                        themeCardBorder = themeCardBorder,
                                        themeText = themeText,
                                        themeLabel = themeLabel,
                                        themeScore = themeScore,
                                        themePrimary = themePrimary,
                                        themeActiveBg = themeActiveBg
                                    )
                                }
                            }
                        }
                    }
                    3 -> {
                        // DAILY MISSIONS TAB
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp)
                        ) {
                            Text(
                                text = t("DAILY MISSIONS", "ماموریت‌های روزانه"),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = themeLabel,
                                    letterSpacing = 1.2.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            
                            // 24 Hour Countdown Timer
                            var timeLeftMs by remember { mutableStateOf(0L) }
                            LaunchedEffect(gameState.dailyMissionsTimestamp) {
                                while (true) {
                                    val nextResetTime = gameState.dailyMissionsTimestamp + 24 * 60 * 60 * 1000L
                                    timeLeftMs = maxOf(0L, nextResetTime - System.currentTimeMillis())
                                    delay(1000)
                                }
                            }
                            val hours = timeLeftMs / (1000 * 60 * 60)
                            val minutes = (timeLeftMs / (1000 * 60)) % 60
                            val seconds = (timeLeftMs / 1000) % 60
                            val countdownStr = String.format(java.util.Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(themeActiveBg.copy(alpha = 0.3f))
                                    .border(1.dp, themePrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = t("Next Cycle Reset in:", "بازنشانی بعدی در:"),
                                    color = themeText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = countdownStr,
                                    color = themeScore,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                items(viewModel.dailyMissionsList) { mission ->
                                    val progress = viewModel.getDailyMissionProgress(mission.id, gameState)
                                    val claimedMissions = gameState.claimedMissions.split(",").filter { it.isNotEmpty() }.toSet()
                                    val isClaimed = claimedMissions.contains(mission.id)
                                    val isCompleted = progress >= mission.requirementVal
                                    
                                    val title = if (isFa) mission.titleFa else mission.titleEn
                                    val desc = if (isFa) mission.descFa else mission.descEn
                                    val reward = if (isFa) mission.rewardFa else mission.rewardEn
                                    
                                    // Custom Card
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(if (isCompleted && !isClaimed) themePrimary.copy(alpha = 0.08f) else themeCard)
                                            .border(
                                                1.dp,
                                                if (isClaimed) themeCardBorder
                                                else if (isCompleted) Color(0xFFFFD700).copy(alpha = 0.6f)
                                                else themeCardBorder.copy(alpha = 0.4f),
                                                RoundedCornerShape(20.dp)
                                            )
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = title,
                                                fontWeight = FontWeight.Bold,
                                                color = themeText,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = desc,
                                                color = themeLabel,
                                                fontSize = 11.sp,
                                                lineHeight = 13.sp
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            
                                            // Progress Bar
                                            val progressPercent = (progress / mission.requirementVal).coerceIn(0.0, 1.0).toFloat()
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                LinearProgressIndicator(
                                                    progress = { progressPercent },
                                                    color = themePrimary,
                                                    trackColor = themeCardBorder,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                )
                                                Text(
                                                    text = "${progress.toInt()} / ${mission.requirementVal.toInt()}",
                                                    color = themeScore,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = t("REWARD: $reward", "جایزه: $reward"),
                                                color = Color(0xFF2E7D32),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                        
                                        Spacer(modifier = Modifier.width(8.dp))
                                        
                                        when {
                                            isClaimed -> {
                                                Text(
                                                    text = t("CLAIMED", "دریافت شده"),
                                                    color = Color.Gray,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(horizontal = 8.dp)
                                                )
                                            }
                                            isCompleted -> {
                                                Button(
                                                    onClick = { viewModel.claimDailyMission(mission.id) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.height(40.dp)
                                                ) {
                                                    Text(
                                                        text = t("CLAIM", "دریافت"),
                                                        color = Color.Black,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                            else -> {
                                                Text(
                                                    text = t("IN PROGRESS", "در حال انجام"),
                                                    color = Color.Gray,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(horizontal = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    4 -> {
                        // ACHIEVEMENTS AND LEADERBOARD TAB
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp)
                        ) {
                            // Sub-navigation bar: Achievements vs Global Leaderboard
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(themeActiveBg.copy(alpha = 0.5f))
                                    .border(1.dp, themeCardBorder, RoundedCornerShape(14.dp))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (achievementSubTab == 0) themePrimary else Color.Transparent)
                                        .clickable { achievementSubTab = 0 }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "RESEARCH BADGES",
                                        color = if (achievementSubTab == 0) Color.White else themeText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (achievementSubTab == 1) themePrimary else Color.Transparent)
                                        .clickable { achievementSubTab = 1 }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "LEADERBOARD",
                                        color = if (achievementSubTab == 1) Color.White else themeText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (achievementSubTab == 0) {
                                Text(
                                    text = "COSMIC RESEARCH TROPHIES",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = themeLabel,
                                        letterSpacing = 1.2.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                val unlockedSet = gameState.unlockedAchievements.split(",").filter { it.isNotEmpty() }.toSet()
                                val claimedSet = gameState.claimedAchievements.split(",").filter { it.isNotEmpty() }.toSet()

                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(bottom = 16.dp)
                                ) {
                                    items(viewModel.allAchievements) { ach ->
                                        val isUnlocked = unlockedSet.contains(ach.id)
                                        val isClaimed = claimedSet.contains(ach.id)

                                        AchievementCard(
                                            achievement = ach,
                                            isUnlocked = isUnlocked,
                                            isClaimed = isClaimed,
                                            onClaim = { viewModel.claimAchievement(ach.id) },
                                            themeCard = themeCard,
                                            themeCardBorder = themeCardBorder,
                                            themeText = themeText,
                                            themeLabel = themeLabel,
                                            themeScore = themeScore,
                                            themePrimary = themePrimary
                                        )
                                    }
                                }
                            } else {
                                val playerName = if (gameState.playerName.isBlank()) "Operator" else gameState.playerName
                                val playerScore = gameState.totalEnergyEarned
                                val leaderboard = listOf(
                                    Pair("Operator Zero", 5000000.0),
                                    Pair("Dr. Nova", 1500000.0),
                                    Pair("Captain Quark", 750000.0),
                                    Pair("Nebula Runner", 250000.0),
                                    Pair(playerName, playerScore),
                                    Pair("Sol_Voyager", 50000.0),
                                    Pair("Tachyon_Tapper", 15000.0),
                                    Pair("Pulse_Core", 5000.0),
                                    Pair("Sub_Atomic_Novice", 1000.0),
                                    Pair("Static_Vanguard", 250.0)
                                ).sortedByDescending { it.second }

                                Column(modifier = Modifier.fillMaxSize()) {
                                    // Player Name Banner
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(themeCard)
                                            .border(1.dp, themeCardBorder, RoundedCornerShape(16.dp))
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "YOUR ID",
                                                style = MaterialTheme.typography.labelSmall.copy(color = themeLabel)
                                            )
                                            Text(
                                                text = playerName,
                                                style = MaterialTheme.typography.titleMedium.copy(color = themeText, fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                tempNameText = playerName
                                                showNameEditDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = themePrimary),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit ID", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("EDIT ID", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Leaderboard Table Headers
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("RANK & OPERATOR", style = MaterialTheme.typography.labelSmall.copy(color = themeLabel, fontWeight = FontWeight.Bold))
                                        Text("TOTAL EARNED", style = MaterialTheme.typography.labelSmall.copy(color = themeLabel, fontWeight = FontWeight.Bold))
                                    }

                                    // Scrollable list
                                    LazyColumn(
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(bottom = 16.dp)
                                    ) {
                                        itemsIndexed(leaderboard) { index, item ->
                                            val isCurrentUser = item.first == playerName
                                            val rank = index + 1
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(if (isCurrentUser) themeActiveBg else themeCard)
                                                    .border(
                                                        width = if (isCurrentUser) 2.dp else 1.dp,
                                                        color = if (isCurrentUser) themePrimary else themeCardBorder,
                                                        shape = RoundedCornerShape(14.dp)
                                                    )
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    // Rank display
                                                    Box(
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                when (rank) {
                                                                    1 -> Color(0xFFFFD700) // Gold
                                                                    2 -> Color(0xFFC0C0C0) // Silver
                                                                    3 -> Color(0xFFCD7F32) // Bronze
                                                                    else -> themeBadgeBg
                                                                }
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = rank.toString(),
                                                            color = if (rank <= 3) Color.Black else themeText,
                                                            fontWeight = FontWeight.Black,
                                                            fontSize = 12.sp
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Text(
                                                        text = item.first,
                                                        color = themeText,
                                                        fontWeight = if (isCurrentUser) FontWeight.Black else FontWeight.Bold,
                                                        fontSize = 14.sp
                                                    )
                                                }
                                                Text(
                                                    text = viewModel.formatEnergy(item.second) + " E",
                                                    color = themeScore,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 14.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Capsule Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(themeCard)
                    .border(1.dp, themeCardBorder, RoundedCornerShape(24.dp))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tabs = if (isFa) {
                    listOf(
                        NavigationTabItem("هسته", Icons.Default.Bolt, "tab_core"),
                        NavigationTabItem("ارتقاها", Icons.Default.Settings, "tab_upgrades"),
                        NavigationTabItem("افزاینده‌ها", Icons.Default.Token, "tab_powerups"),
                        NavigationTabItem("ماموریت‌ها", Icons.Default.Star, "tab_missions"),
                        NavigationTabItem("افتخارات", Icons.Default.EmojiEvents, "tab_achievements")
                    )
                } else {
                    listOf(
                        NavigationTabItem("Core", Icons.Default.Bolt, "tab_core"),
                        NavigationTabItem("Upgrades", Icons.Default.Settings, "tab_upgrades"),
                        NavigationTabItem("Power-ups", Icons.Default.Token, "tab_powerups"),
                        NavigationTabItem("Missions", Icons.Default.Star, "tab_missions"),
                        NavigationTabItem("Trophies", Icons.Default.EmojiEvents, "tab_achievements")
                    )
                }

                tabs.forEachIndexed { index, tab ->
                    val isSelected = selectedTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) themePrimary else Color.Transparent)
                            .clickable { selectedTab = index }
                            .padding(vertical = 10.dp)
                            .testTag(tab.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (isSelected) Color.White else themeLabel,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tab.label,
                                color = if (isSelected) Color.White else themeText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Newly Unlocked Achievement Floating Banner (Toast-like)
        AnimatedVisibility(
            visible = achievementToast != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp)
        ) {
            achievementToast?.let { ach ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = themeCard),
                    border = BorderStroke(2.dp, Color(0xFFFFD700)), // Gold Border
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clickable { viewModel.dismissAchievementToast() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFD700).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Trophy",
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACHIEVEMENT UNLOCKED!",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFFF9100),
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = ach.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = themeText
                            )
                            Text(
                                text = ach.description,
                                fontSize = 11.sp,
                                color = themeLabel
                            )
                        }
                    }
                }
            }
        }

        // Offline progress earnings dialog
        if (offlineEarnings != null) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissOfflineEarnings() },
                containerColor = themeCard,
                title = {
                    Text(
                        text = "OFFLINE HARVEST",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        letterSpacing = 1.sp
                    )
                },
                text = {
                    Text(
                        text = "Welcome back, Operator!\n\nWhile you were offline, your autonomous networks produced:\n\n${viewModel.formatEnergy(offlineEarnings!!)} Energy",
                        color = themeText,
                        style = MaterialTheme.typography.bodyLarge
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.dismissOfflineEarnings() },
                        colors = ButtonDefaults.buttonColors(containerColor = themePrimary)
                    ) {
                        Text("Claim Harvest", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                modifier = Modifier.border(1.dp, themeCardBorder, RoundedCornerShape(28.dp))
            )
        }

        // Stats Dashboard modal dialog
        if (showStatsDialog) {
            AlertDialog(
                onDismissRequest = { showStatsDialog = false },
                containerColor = themeCard,
                title = {
                    Text(
                        text = "RESEARCH CAPTAIN'S LOG",
                        fontWeight = FontWeight.ExtraBold,
                        color = themeScore,
                        letterSpacing = 1.5.sp
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatRow("Total Clicks", "${gameState.totalClicks}", themeLabel, themeText)
                        StatRow("Total Energy Earned", viewModel.formatEnergy(gameState.totalEnergyEarned), themeLabel, themeText)
                        StatRow("Drone Automation level", "Lvl ${gameState.droneLevel}", themeLabel, themeText)
                        StatRow("Reactor Core level", "Lvl ${gameState.reactorLevel}", themeLabel, themeText)
                        StatRow("Fusion Simulator level", "Lvl ${gameState.fusionLevel}", themeLabel, themeText)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showStatsDialog = false }) {
                        Text("Dismiss Log", color = themePrimary)
                    }
                },
                modifier = Modifier.border(1.dp, themeCardBorder, RoundedCornerShape(28.dp))
            )
        }

        // Reset verification dialog
        if (showResetConfirm) {
            AlertDialog(
                onDismissRequest = { showResetConfirm = false },
                containerColor = themeCard,
                title = {
                    Text(
                        text = "CORE MELTDOWN RESET?",
                        fontWeight = FontWeight.Bold,
                        color = Color.Red,
                        letterSpacing = 1.sp
                    )
                },
                text = {
                    Text(
                        text = "Are you absolutely sure you want to trigger a complete core reset? This will wipe out all harvested energy, purchased automation upgrades, and research trophies. This is irreversible.",
                        color = themeText
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.resetGame()
                            showResetConfirm = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Reset Game", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirm = false }) {
                        Text("Cancel", color = themeLabel)
                    }
                },
                modifier = Modifier.border(1.dp, themeCardBorder, RoundedCornerShape(28.dp))
            )
        }

        // Edit Name Dialog
        if (showNameEditDialog) {
            AlertDialog(
                onDismissRequest = { showNameEditDialog = false },
                title = { Text("RE-ASSIGN OPERATOR ID", color = themeText, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Identify yourself on the subatomic grid:", color = themeLabel, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = tempNameText,
                            onValueChange = { if (it.length <= 16) tempNameText = it },
                            singleLine = true,
                            placeholder = { Text("Operator Name") },
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = themeText,
                                unfocusedTextColor = themeText,
                                focusedContainerColor = themeCard,
                                unfocusedContainerColor = themeCard,
                                cursorColor = themePrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (tempNameText.isNotBlank()) {
                                viewModel.updatePlayerName(tempNameText.trim())
                            }
                            showNameEditDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = themePrimary)
                    ) {
                        Text("SAVE ID", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showNameEditDialog = false }) {
                        Text("CANCEL", color = themeText)
                    }
                },
                containerColor = themeCard,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.border(1.dp, themeCardBorder, RoundedCornerShape(20.dp))
            )
        }
    }
}

class SciFiSpark(
    var x: Float,
    var y: Float,
    val vx: Float,
    var vy: Float,
    val color: Color,
    val size: Float,
    val maxLife: Int,
    var life: Int
)

@Composable
fun ActivePowerUpPill(
    name: String,
    time: Float,
    maxTime: Float,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.4f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = name,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "${String.format("%.1f", time)}s",
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun UpgradeCard(
    name: String,
    description: String,
    level: Int,
    cost: Double,
    benefitText: String,
    icon: ImageVector,
    tint: Color,
    userEnergy: Double,
    onUpgrade: () -> Unit,
    themeCard: Color,
    themeCardBorder: Color,
    themeText: Color,
    themeLabel: Color,
    themeScore: Color,
    themeBadgeBg: Color,
    themePrimary: Color,
    modifier: Modifier = Modifier
) {
    val canAfford = userEnergy >= cost

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(themeCard)
            .border(
                1.dp,
                if (canAfford) themePrimary.copy(alpha = 0.4f) else themeCardBorder,
                RoundedCornerShape(20.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = name,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name,
                        fontWeight = FontWeight.Bold,
                        color = themeText,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Lvl $level",
                        color = themeScore,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(themeBadgeBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = description,
                    color = themeLabel,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    modifier = Modifier.padding(vertical = 1.dp)
                )

                Text(
                    text = benefitText,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = onUpgrade,
            enabled = canAfford,
            colors = ButtonDefaults.buttonColors(
                containerColor = themePrimary,
                disabledContainerColor = themeCardBorder
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(40.dp)
        ) {
            Text(
                text = formatCost(cost),
                color = if (canAfford) Color.White else Color.Gray,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun PurchasablePowerUpCard(
    name: String,
    effect: String,
    cost: Double,
    cooldown: Float,
    isActive: Boolean,
    timeRemaining: Float,
    icon: ImageVector,
    color: Color,
    userEnergy: Double,
    onActivate: () -> Unit,
    themeCard: Color,
    themeCardBorder: Color,
    themeText: Color,
    themeLabel: Color,
    themeScore: Color,
    themePrimary: Color,
    themeActiveBg: Color
) {
    val canAfford = userEnergy >= cost
    val canTrigger = cooldown <= 0f && !isActive && canAfford

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (isActive) themeActiveBg else themeCard)
            .border(
                1.dp,
                if (isActive) color else if (canAfford) color.copy(alpha = 0.4f) else themeCardBorder,
                RoundedCornerShape(20.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = name,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    color = themeText,
                    fontSize = 14.sp
                )

                Text(
                    text = effect,
                    color = themeLabel,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    modifier = Modifier.padding(vertical = 1.dp)
                )

                if (isActive) {
                    Text(
                        text = "ACTIVE: ${String.format("%.1f", timeRemaining)}s",
                        color = color,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                } else if (cooldown > 0f) {
                    Text(
                        text = "COOLDOWN: ${cooldown.toInt()}s",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                } else if (!canAfford) {
                    Text(
                        text = "Requires ${formatCost(cost)} energy",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                } else {
                    Text(
                        text = "READY TO ACTIVATE",
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = onActivate,
            enabled = canTrigger,
            colors = ButtonDefaults.buttonColors(
                containerColor = color,
                disabledContainerColor = themeCardBorder
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(40.dp)
        ) {
            Text(
                text = if (cooldown > 0f) "${cooldown.toInt()}s" else formatCost(cost),
                color = if (canTrigger) Color.White else Color.Gray,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun AchievementCard(
    achievement: Achievement,
    isUnlocked: Boolean,
    isClaimed: Boolean,
    onClaim: () -> Unit,
    themeCard: Color,
    themeCardBorder: Color,
    themeText: Color,
    themeLabel: Color,
    themeScore: Color,
    themePrimary: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (isUnlocked && !isClaimed) themePrimary.copy(alpha = 0.08f) else themeCard)
            .border(
                1.dp,
                if (isClaimed) themeCardBorder 
                else if (isUnlocked) Color(0xFFFFD700).copy(alpha = 0.6f) 
                else themeCardBorder.copy(alpha = 0.4f),
                RoundedCornerShape(20.dp)
            )
            .padding(12.dp)
            .alpha(if (isUnlocked) 1.0f else 0.55f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isClaimed) Color.Gray.copy(alpha = 0.15f)
                        else if (isUnlocked) Color(0xFFFFD700).copy(alpha = 0.15f)
                        else Color.Gray.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                    contentDescription = achievement.title,
                    tint = if (isClaimed) Color.Gray else if (isUnlocked) Color(0xFFFFD700) else Color.Gray,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = achievement.title,
                    fontWeight = FontWeight.Bold,
                    color = themeText,
                    fontSize = 14.sp
                )

                Text(
                    text = achievement.description,
                    color = themeLabel,
                    fontSize = 11.sp,
                    lineHeight = 13.sp
                )

                Text(
                    text = achievement.requirementText,
                    color = themeScore.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp
                )

                Text(
                    text = "REWARD: +${formatCost(achievement.rewardEnergy)} ⚡",
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        when {
            isClaimed -> {
                Text(
                    text = "CLAIMED",
                    color = Color.Gray,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            isUnlocked -> {
                Button(
                    onClick = onClaim,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Text(
                        text = "CLAIM",
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
            }
            else -> {
                Text(
                    text = "LOCKED",
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@Composable
fun FloatingIndicator(indicator: ClickIndicator, color: Color) {
    var offsetY by remember { mutableStateOf(0f) }
    var alpha by remember { mutableStateOf(1f) }

    LaunchedEffect(Unit) {
        launch {
            animate(
                initialValue = 0f,
                targetValue = -120f,
                animationSpec = tween(durationMillis = 800, easing = EaseOutQuad)
            ) { value, _ ->
                offsetY = value
            }
        }
        launch {
            animate(
                initialValue = 1f,
                targetValue = 0f,
                animationSpec = tween(durationMillis = 800, easing = EaseOutQuad)
            ) { value, _ ->
                alpha = value
            }
        }
    }

    Text(
        text = indicator.text,
        color = color,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            shadow = Shadow(
                color = color.copy(alpha = 0.5f),
                offset = Offset(2f, 4f),
                blurRadius = 6f
            )
        ),
        modifier = Modifier
            .offset(
                x = with(LocalDensity.current) { indicator.xOffset.toDp() },
                y = with(LocalDensity.current) { (indicator.yOffset + offsetY).toDp() }
            )
            .alpha(alpha)
    )
}

@Composable
fun StatRow(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = labelColor, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, color = valueColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatCost(value: Double): String {
    return when {
        value >= 1_000_000_000 -> String.format("%.1fB", value / 1_000_000_000)
        value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000)
        value >= 1_000 -> String.format("%.1fK", value / 1_000)
        else -> String.format("%.0f", value)
    }
}
