package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Primary Mystical Palette Tokens (Elegant Dark Edition)
val CosmicBg = Color(0xFF0F0D13) // Rich plum black background canvas
val CosmicDeepNavy = Color(0xFF2B2930) // Dark violet-charcoal underlay shadow
val CosmicCardBg = Color(0xFF1C1B1F) // Deep premium obsidian surface panel
val CelestialGold = Color(0xFFD0BCFF) // Elegant pastel lavender accent highlight
val CyberGold = Color(0xFFF9D423) // High contrast vector star highlights
val CyberCyan = Color(0xFF00C9FF) // Beautiful digital cyan energy highlights
val CyberPink = Color(0xFFE6E1E5) // Pristine light elegant bone-white text
val CyberMagenta = Color(0xFF381E72) // Beautiful deep royal purple density shade
val SoftGoldText = Color(0xFFCAC4D0) // Muted lavender-grey body text
val DimConstellation = Color(0x3B49454F) // Subdued structural grid and constellation color

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun TarotApp(viewModel: MainViewModel) {
    val currentScreenState by viewModel.screen.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    // 1. Astro Twinkling Space Background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicBg)
            .drawBehind {
                // Twinkling field canvas simulation using system clocks
                val systemTime = System.currentTimeMillis()
                val seedPoints = listOf(
                    Offset(0.1f, 0.15f) to 1.0f, Offset(0.85f, 0.12f) to 1.5f, Offset(0.35f, 0.38f) to 0.8f,
                    Offset(0.75f, 0.45f) to 1.2f, Offset(0.18f, 0.65f) to 1.4f, Offset(0.68f, 0.72f) to 1.1f,
                    Offset(0.42f, 0.88f) to 1.3f, Offset(0.9f, 0.9f) to 0.9f, Offset(0.08f, 0.48f) to 1.6f,
                    Offset(0.55f, 0.22f) to 1.0f, Offset(0.28f, 0.82f) to 0.7f, Offset(0.82f, 0.61f) to 1.2f
                )
                seedPoints.forEach { (position, freq) ->
                    val x = position.x * size.width
                    val y = position.y * size.height
                    val phase = (systemTime * 0.0015 * freq).toFloat()
                    val starAlpha = (kotlin.math.sin(phase) + 1f) / 2f * 0.7f + 0.3f
                    val starRadius = (kotlin.math.sin(phase) + 1.2f) * 1.5f
                    // Draw digital star glow
                    drawCircle(
                        color = Color(0xFF8C7BF6),
                        radius = starRadius * 3f,
                        center = Offset(x, y),
                        alpha = starAlpha * 0.4f
                    )
                    drawCircle(
                        color = Color.White,
                        radius = starRadius * 1f,
                        center = Offset(x, y),
                        alpha = starAlpha
                    )
                }

                // Abstract gold constellation grid lines under the layers
                drawLine(
                    color = DimConstellation,
                    start = Offset(0f, size.height * 0.25f),
                    end = Offset(size.width, size.height * 0.45f),
                    strokeWidth = 1.2f
                )
                drawLine(
                    color = DimConstellation,
                    start = Offset(size.width * 0.35f, 0f),
                    end = Offset(size.width * 0.65f, size.height),
                    strokeWidth = 1.0f
                )
            }
    ) {
        // 2. Trans-Page Card-Flip slide transition pipeline
        AnimatedContent(
            targetState = currentScreenState,
            transitionSpec = {
                // Card transitions flip & slide dynamically
                val factor = when {
                    targetState is ScreenState.Selection -> -1
                    targetState is ScreenState.History -> -1
                    else -> 1
                }
                (slideInHorizontally { width -> factor * width } + fadeIn() + scaleIn(initialScale = 0.92f))
                    .togetherWith(slideOutHorizontally { width -> -factor * width } + fadeOut() + scaleOut(targetScale = 0.92f))
            },
            modifier = Modifier.fillMaxSize(),
            label = "card_switching_page_scene"
        ) { screen ->
            when (screen) {
                is ScreenState.Selection -> SelectionScreen(viewModel)
                is ScreenState.DrawCards -> DrawCardsScreen(viewModel, screen.sign, screen.type)
                is ScreenState.ViewReading -> ReadingResultScreen(viewModel, screen.sign, screen.type, screen.cards, screen.content, isAnalyzing, screen.id)
                is ScreenState.History -> HistoryCabinetScreen(viewModel)
            }
        }
    }
}

// ==================== SCREEN 1: CONSTELATION SELECTOR & SPREAD PARAMETERS ====================
@Composable
fun SelectionScreen(viewModel: MainViewModel) {
    var activeSign by remember { mutableStateOf<ZodiacSign?>(null) }
    var activeType by remember { mutableStateOf<ReadingType?>(null) }
    val scope = rememberCoroutineScope()

    var showTransitionAnim by remember { mutableStateOf(false) }
    var animSign by remember { mutableStateOf<ZodiacSign?>(null) }
    var animType by remember { mutableStateOf<ReadingType?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .statusBarsPadding()
            ) {
                // Title and Logo Area
                Column(modifier = Modifier.align(Alignment.CenterStart)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFFD0BCFF), Color(0xFF381E72))
                                    )
                                )
                                .border(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "G",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "GeekAITa",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            style = LocalTextStyle.current.copy(
                                shadow = Shadow(color = Color(0xFFD0BCFF).copy(alpha = 0.4f), blurRadius = 8f)
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "十二星座极客塔罗命理仪",
                        color = SoftGoldText.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                }

                // History Drawer Switch Button
                IconButton(
                    onClick = { viewModel.navigateTo(ScreenState.History) },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .background(CosmicCardBg, CircleShape)
                        .border(1.dp, SoftGoldText.copy(alpha = 0.3f), CircleShape)
                        .testTag("history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Cabinet readings history",
                        tint = CelestialGold
                    )
                }
            }
        },
        bottomBar = {
            if (activeSign != null && activeType != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 20.dp, start = 24.dp, end = 24.dp)
                ) {
                    Button(
                        onClick = {
                            animSign = activeSign
                            animType = activeType
                            showTransitionAnim = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("initiate_tarot_run")
                            .border(
                                1.5.dp,
                                Brush.linearGradient(listOf(CelestialGold, CyberMagenta)),
                                RoundedCornerShape(16.dp)
                            )
                            .background(
                                Brush.linearGradient(listOf(CosmicCardBg, CosmicBg)),
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "开启『${activeSign!!.nameCn} x ${activeType!!.cnTitle}』推演",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Compute",
                                tint = CelestialGold,
                                modifier = Modifier.scale(1.1f)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Zodiac Grid Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Zodiacs",
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "1. 选择你的星座生命体 (Target Zodiac)",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp) // Maintain dynamic height grid bounding box
                    .background(CosmicCardBg.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .border(0.8.dp, CelestialGold.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                    .padding(8.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ZodiacSign.entries) { sign ->
                        val isSelected = activeSign == sign
                        ZodiacGridCell(
                            sign = sign,
                            isSelected = isSelected,
                            onSelect = { activeSign = if (isSelected) null else sign }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Reading types Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ViewAgenda,
                    contentDescription = "Reading Paradigm",
                    tint = CyberPink,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "2. 载入推演模型范式 (Astrological Method)",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReadingType.entries.forEach { type ->
                    val isSelected = activeType == type
                    ReadingTypeRow(
                        type = type,
                        isSelected = isSelected,
                        onSelect = { activeType = if (isSelected) null else type }
                    )
                }
            }
        }
    }

    if (showTransitionAnim && animSign != null && animType != null) {
        CelestialBurstTransition(
            sign = animSign!!,
            type = animType!!,
            onAnimationComplete = {
                showTransitionAnim = false
                viewModel.startReading(animSign!!, animType!!)
            }
        )
    }
}

@Composable
fun ZodiacGridCell(
    sign: ZodiacSign,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val scaleAnim by animateFloatAsState(targetValue = if (isSelected) 1.05f else 1f)
    val colorAnim by animateColorAsState(targetValue = if (isSelected) CelestialGold.copy(alpha = 0.2f) else CosmicCardBg)
    val borderBrush = if (isSelected) {
        Brush.linearGradient(listOf(CelestialGold, CyberMagenta, CelestialGold))
    } else {
        Brush.linearGradient(listOf(Color(0xFF49454F).copy(alpha = 0.3f), Color(0xFF49454F).copy(alpha = 0.7f)))
    }

    Box(
        modifier = Modifier
            .scale(scaleAnim)
            .height(60.dp)
            .testTag("zodiac_${sign.id}")
            .clip(RoundedCornerShape(12.dp))
            .background(colorAnim)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onSelect() }
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = sign.symbolChar,
                color = if (isSelected) Color.White else CelestialGold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = sign.nameCn,
                color = if (isSelected) Color.White else CyberPink,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = sign.dateRange,
                color = Color.Gray,
                fontSize = 7.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ReadingTypeRow(
    type: ReadingType,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val scaleAnim by animateFloatAsState(targetValue = if (isSelected) 1.02f else 1f)
    val borderBrush = if (isSelected) {
        Brush.linearGradient(listOf(CelestialGold, CyberMagenta))
    } else {
        Brush.linearGradient(listOf(Color(0xFF49454F).copy(alpha = 0.3f), Color(0xFF49454F).copy(alpha = 0.6f)))
    }

    val iconVector = when (type.iconName) {
        "bolt" -> Icons.Default.Bolt
        "favorite" -> Icons.Default.Favorite
        "monetization_on" -> Icons.Default.MonetizationOn
        else -> Icons.Default.BugReport
    }
    val iconColor = when (type.iconName) {
        "bolt" -> CelestialGold
        "favorite" -> Color(0xFFEE0979)
        "monetization_on" -> CyberGold
        else -> CelestialGold
    }

    Box(
        modifier = Modifier
            .scale(scaleAnim)
            .fillMaxWidth()
            .testTag("reading_type_${type.name}")
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) CosmicDeepNavy else CosmicCardBg)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onSelect() }
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(iconColor.copy(alpha = 0.12f), CircleShape)
                    .border(0.8.dp, iconColor.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = type.title,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = type.cnTitle,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (type.drawCount == 3) CyberMagenta.copy(alpha = 0.2f) else CyberCyan.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (type.drawCount == 3) "三牌开解" else "单卡定气",
                            color = if (type.drawCount == 3) Color(0xFFC084FC) else CyberCyan,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = type.description,
                    color = Color.Gray,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

// ==================== SCREEN 2: CARD DEALING & DRAWING CYBER-DECK ====================
@Composable
fun DrawCardsScreen(
    viewModel: MainViewModel,
    sign: ZodiacSign,
    type: ReadingType
) {
    val reqCardsCount = type.drawCount
    var drawnCards by remember { mutableStateOf<List<TarotCard>>(emptyList()) }
    var isShuffling by remember { mutableStateOf(false) }
    var shuffleProgress by remember { mutableStateOf(0f) }
    var revealedIndex by remember { mutableStateOf(-1) }
    val scope = rememberCoroutineScope()

    // Shuffle animations simulation
    LaunchedEffect(Unit) {
        isShuffling = true
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(1500, easing = FastOutSlowInEasing)
        ) { valVal, _ ->
            shuffleProgress = valVal
        }
        isShuffling = false
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Row(
                modifier = Modifier
                    .fillPadding()
                    .statusBarsPadding()
                    .padding(vertical = 12.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(ScreenState.Selection) },
                    modifier = Modifier.background(CosmicCardBg, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Abort draw",
                        tint = CelestialGold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "抽签法阵: ${sign.nameCn}之核",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isShuffling) "正在同步星体量子矩阵..." else "虔诚点击卡背，唤寻天机羁绊",
                    color = if (isShuffling) CelestialGold else CelestialGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 10.dp)
                )
                Text(
                    text = "推演模式: ${type.cnTitle} • 需抽取 ${reqCardsCount} 张卡牌",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Cards Deck Layer (Center)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (isShuffling) {
                    // Shuffling fans
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        for (i in 0 until 8) {
                            val angleOffset = -40f + (10f * i) * shuffleProgress
                            val slideOffset = (-50 + (i * 12)).dp * (1f - shuffleProgress)
                            CardBackSkin(
                                modifier = Modifier
                                    .graphicsLayer {
                                        rotationZ = angleOffset
                                        translationX = slideOffset.toPx()
                                        scaleX = 0.82f
                                        scaleY = 0.82f
                                    }
                            )
                        }
                    }
                } else {
                    // Spread lay out of standard active deck. Tap cards to draw them!
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.testTag("cards_draw_area")
                        ) {
                            for (i in 0 until reqCardsCount) {
                                val isDrawn = drawnCards.size > i
                                val card = drawnCards.getOrNull(i)

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (reqCardsCount == 3) {
                                            when (i) {
                                                0 -> "「过 往」"
                                                1 -> "「当 下」"
                                                else -> "「未 来」"
                                            }
                                        } else "「启 示」",
                                        color = if (isDrawn) CelestialGold else Color.Gray,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )

                                    InteractiveCardFlip(
                                        card = card,
                                        isRevealed = isDrawn && card != null,
                                        onClick = {
                                            if (!isDrawn) {
                                                val remainingCount = drawnCards.size
                                                val drawnList = TarotDeck.drawRandom(1)
                                                if (drawnList.isNotEmpty()) {
                                                    drawnCards = drawnCards + drawnList[0]
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Draw Actions Footer
            Box(
                modifier = Modifier
                    .fillPadding()
                    .padding(bottom = 24.dp)
            ) {
                if (drawnCards.size == reqCardsCount) {
                    Button(
                        onClick = { viewModel.submitReading(sign, type, drawnCards) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_drawn_cards")
                            .border(
                                1.dp,
                                Brush.linearGradient(listOf(CelestialGold, CyberMagenta)),
                                RoundedCornerShape(12.dp)
                            )
                            .background(
                                Brush.linearGradient(listOf(CosmicCardBg, CosmicBg)),
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "天机大一统：向智能核心求法",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Compute",
                                tint = CyberGold
                            )
                        }
                    }
                } else {
                    Text(
                        text = "需完整抽取 ${reqCardsCount - drawnCards.size} 张卡片以对齐频率",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveCardFlip(
    card: TarotCard?,
    isRevealed: Boolean,
    onClick: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing)
    )

    Box(
        modifier = Modifier
            .width(105.dp)
            .height(170.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!isRevealed) onClick()
            }
    ) {
        if (rotation <= 90f) {
            // BACK SKIN CARD
            CardBackSkin(modifier = Modifier.fillMaxSize())
        } else {
            // FRONT SKIN CARD (with reverse 180 flip to support correct vertical direction)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) {
                if (card != null) {
                    CardFrontSkin(card = card)
                }
            }
        }
    }
}

@Composable
fun CardBackSkin(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(105.dp)
            .height(170.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1C1B1F), Color(0xFF2D2342), Color(0xFF1C1B1F))
                )
            )
            .border(1.dp, Color(0xFF49454F).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
    ) {
        // Dynamic dot lattice pattern simulating custom radial-dot grids
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stepX = 12.dp.toPx()
            val stepY = 12.dp.toPx()
            var currentX = 6.dp.toPx()
            while (currentX < size.width) {
                var currentY = 6.dp.toPx()
                while (currentY < size.height) {
                    drawCircle(
                        color = Color(0xFFD0BCFF),
                        radius = 0.8f.dp.toPx(),
                        center = Offset(currentX, currentY),
                        alpha = 0.15f
                    )
                    currentY += stepY
                }
                currentX += stepX
            }
        }

        // Concentrated celestial orb center mimicking the Moon orbit ring from Tailwind theme
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(56.dp)
                .background(Color(0xFFD0BCFF).copy(alpha = 0.08f), CircleShape)
                .border(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "☾",
                color = Color(0xFFD0BCFF),
                fontSize = 26.sp,
                textAlign = TextAlign.Center
            )
            // Pulse visual indicator at top corner of orb orbit
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(3.5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD0BCFF))
                        .align(Alignment.TopEnd)
                )
            }
        }
    }
}

@Composable
fun CardFrontSkin(card: TarotCard) {
    val borderColor = if (card.isUpright) Color(0xFFD0BCFF) else Color(0xAA49454F)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1C1B1F), Color(0xFF2E2445), Color(0xFF1C1B1F))
                )
            )
            .border(1.2.dp, borderColor, RoundedCornerShape(16.dp))
    ) {
        // Dot lattice background for front as well
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stepX = 12.dp.toPx()
            val stepY = 12.dp.toPx()
            var currentX = 6.dp.toPx()
            while (currentX < size.width) {
                var currentY = 6.dp.toPx()
                while (currentY < size.height) {
                    drawCircle(
                        color = Color(0xFFD0BCFF),
                        radius = 0.8f.dp.toPx(),
                        center = Offset(currentX, currentY),
                        alpha = 0.1f
                    )
                    currentY += stepY
                }
                currentX += stepX
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Numerals ID
            Text(
                text = card.number,
                color = Color(0xFFD0BCFF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )

            // Vector abstract symbol based on cards
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color(0xFFD0BCFF).copy(alpha = 0.08f), CircleShape)
                    .border(0.5.dp, Color(0xFFD0BCFF).copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Return dynamic cyberpunk tarot abstract symbols
                val (symbol, color) = when (card.id % 6) {
                    0 -> "✵" to Color(0xFFD0BCFF)
                    1 -> "⎉" to Color(0xFFD0BCFF)
                    2 -> "⎅" to Color(0xFFEE0979)
                    3 -> "⚛" to Color(0xFF00C9FF)
                    4 -> "⧈" to Color(0xFFFFD700)
                    else -> "⍝" to Color(0xFF8E2DE2)
                }
                Text(
                    text = symbol,
                    color = color,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Card name & orientation indicator
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = card.nameCn,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = card.nameEn,
                    color = Color.Gray,
                    fontSize = 8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                // Orientation badge tag
                Box(
                    modifier = Modifier
                        .background(
                            color = if (card.isUpright) Color(0x22D0BCFF) else Color(0x11FFFFFF),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (card.isUpright) "正位" else "逆位",
                        color = if (card.isUpright) Color(0xFFD0BCFF) else Color.LightGray,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ==================== SCREEN 3: DEEP REVEAL READING ANALYSIS SCREEN ====================
@Composable
fun ReadingResultScreen(
    viewModel: MainViewModel,
    sign: ZodiacSign,
    type: ReadingType,
    cards: List<TarotCard>,
    content: String,
    isAnalyzing: Boolean,
    historyId: Int
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(vertical = 12.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (historyId > 0) {
                            viewModel.navigateTo(ScreenState.History)
                        } else {
                            viewModel.navigateTo(ScreenState.Selection)
                        }
                    },
                    modifier = Modifier.background(CosmicCardBg, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Return",
                        tint = CelestialGold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (historyId > 0) "命盘归档详情" else "智能分析神谕里",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillPadding()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = { viewModel.navigateTo(ScreenState.Selection) },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicCardBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, CelestialGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "完成并返回星座大厅 (Dismiss)",
                        color = CelestialGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Horizontal cards deck presentation
            Column(
                modifier = Modifier
                    .fillPadding()
                    .background(CosmicCardBg.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .border(0.8.dp, CelestialGold.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "抽中的卦象矩阵",
                    color = SoftGoldText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.wrapContentWidth()
                ) {
                    cards.forEachIndexed { i, card ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(82.dp)
                        ) {
                            Box(modifier = Modifier.size(width = 62.dp, height = 100.dp)) {
                                CardFrontSkin(card = card)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                    text = if (cards.size == 3) {
                                        when (i) {
                                            0 -> "往: "
                                            1 -> "今: "
                                            else -> "未: "
                                        }
                                    } else "" + card.nameCn,
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Text Stream Area Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CosmicCardBg)
                    .border(1.dp, CelestialGold.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                if (isAnalyzing && content == "占星算力正在编译，吉凶即将重隔...") {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = CelestialGold, strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "正在唤起大模型进行全栈算力推演...",
                            color = Color.LightGray,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "对齐星座与22张主星卡牌中",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            // Sub title header block
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0x33D0BCFF), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${sign.symbolChar} ${sign.nameCn} (${sign.element}) x ${type.cnTitle}",
                                        color = CelestialGold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "编译就绪",
                                        color = Color.Green,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Parse and render localized markdown
                        val parsedBlocks = parseMarkdownToParagraphs(content)
                        items(parsedBlocks) { block ->
                            MarkdownBlockItem(block = block)
                        }
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 4: LOCAL SAVED RECORDINGS CABINET ====================
@Composable
fun HistoryCabinetScreen(viewModel: MainViewModel) {
    val historyList by viewModel.historyList.collectAsState()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Row(
                modifier = Modifier
                    .fillPadding()
                    .statusBarsPadding()
                    .padding(vertical = 12.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.navigateTo(ScreenState.Selection) },
                        modifier = Modifier.background(CosmicCardBg, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Return home",
                            tint = CelestialGold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "推演天机柜 (Archive Drawer)",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (historyList.isNotEmpty()) {
                    TextButton(
                        onClick = { viewModel.clearAllHistory() },
                        colors = ButtonDefaults.textButtonColors(contentColor = CyberPink)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteForever,
                            contentDescription = "Purge cabinet",
                            tint = CyberPink,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "清空", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        if (historyList.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.AllInbox,
                    contentDescription = "Null cabinet",
                    tint = Color.Gray,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "推演柜正虚空无物",
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "选取星座进行预测，让天机凝炼于此",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(historyList) { history ->
                    HistoryCardRow(
                        history = history,
                        onOpen = { viewModel.loadFromHistory(history) },
                        onDelete = { viewModel.deleteHistory(history.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryCardRow(
    history: HistoryReading,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val sign = ZodiacSign.entries.firstOrNull { it.id == history.zodiacId } ?: ZodiacSign.ARIES
    val type = ReadingType.entries.firstOrNull { it.name == history.readingType } ?: ReadingType.DAILY_LUCK

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CosmicCardBg)
            .border(0.8.dp, CelestialGold.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
            .clickable { onOpen() }
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = sign.symbolChar,
                        color = Color(android.graphics.Color.parseColor(sign.colorHex)),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${sign.nameCn} • ${type.cnTitle}",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val dateString = java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.CHINA)
                    .format(java.util.Date(history.timestamp))
                Text(
                    text = "归档时间: $dateString",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }

            IconButton(
                onClick = { onDelete() },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete from drawer",
                    tint = Color.LightGray.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ==================== INLINE CUSTOM ROBUST MARKDOWN PROCESSOR ====================
data class MarkdownBlock(
    val type: BlockType,
    val text: String
)

enum class BlockType {
    HEADER,
    BULLET,
    NORMAL
}

fun parseMarkdownToParagraphs(content: String): List<MarkdownBlock> {
    val lines = content.split("\n")
    val listBlocks = mutableListOf<MarkdownBlock>()
    lines.forEach { line ->
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return@forEach

        when {
            trimmed.startsWith("### ") -> {
                listBlocks.add(MarkdownBlock(BlockType.HEADER, trimmed.removePrefix("### ").trim()))
            }
            trimmed.startsWith("* ") -> {
                listBlocks.add(MarkdownBlock(BlockType.BULLET, trimmed.removePrefix("* ").trim()))
            }
            trimmed.startsWith("- ") -> {
                listBlocks.add(MarkdownBlock(BlockType.BULLET, trimmed.removePrefix("- ").trim()))
            }
            else -> {
                listBlocks.add(MarkdownBlock(BlockType.NORMAL, trimmed))
            }
        }
    }
    return listBlocks
}

@Composable
fun MarkdownBlockItem(block: MarkdownBlock) {
    when (block.type) {
        BlockType.HEADER -> {
            Column(modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) {
                Text(
                    text = block.text,
                    color = CelestialGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    modifier = Modifier.fillPadding()
                )
                Divider(
                    color = CelestialGold.copy(alpha = 0.22f),
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        BlockType.BULLET -> {
            Row(
                modifier = Modifier
                    .fillPadding()
                    .padding(start = 6.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "◆",
                    color = CyberCyan,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 2.dp, end = 8.dp)
                )
                Text(
                    text = highlightBoldText(block.text),
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        BlockType.NORMAL -> {
            Text(
                text = highlightBoldText(block.text),
                color = Color.LightGray,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier
                    .fillPadding()
                    .padding(vertical = 2.dp)
            )
        }
    }
}

private fun highlightBoldText(raw: String): AnnotatedString {
    return buildAnnotatedString {
        var current = raw
        while (current.contains("**")) {
            val startIdx = current.indexOf("**")
            val endIdx = current.indexOf("**", startIdx + 2)
            if (endIdx != -1) {
                // Pre text
                append(current.substring(0, startIdx))
                // Bold text
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = Color.White)) {
                    append(current.substring(startIdx + 2, endIdx))
                }
                current = current.substring(endIdx + 2)
            } else {
                break
            }
        }
        append(current)
    }
}

// Safe padding wrapper to avoid layout compilation typos
fun Modifier.fillPadding() = this.fillMaxWidth()

@Composable
fun CelestialBurstTransition(
    sign: ZodiacSign,
    type: ReadingType,
    onAnimationComplete: () -> Unit
) {
    var phase by remember { mutableStateOf(0) } // 0 = Idle, 1 = Spinning, 2 = Exploding, 3 = Completed

    val cardRotationY = remember { Animatable(0f) }
    val cardRotationZ = remember { Animatable(0f) }
    val cardScale = remember { Animatable(0f) }
    val cardAlpha = remember { Animatable(1f) }

    val explosionProgress = remember { Animatable(0f) }
    val flashAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        phase = 1
        // Step 1: Birth of the Card
        launch {
            cardScale.animateTo(
                targetValue = 1.3f,
                animationSpec = tween(600, easing = FastOutSlowInEasing)
            )
        }
        // Step 2: High speed Y and Z Spin
        launch {
            cardRotationY.animateTo(
                targetValue = 1080f,
                animationSpec = tween(1200, easing = LinearEasing)
            )
        }
        launch {
            cardRotationZ.animateTo(
                targetValue = 720f,
                animationSpec = tween(1200, easing = LinearEasing)
            )
        }

        delay(1100) // Let it spin at high velocity, then blast before ending spin
        
        // Trigger Explosion Phase
        phase = 2
        
        launch {
            // Flash peak then fade out
            flashAlpha.animateTo(0.8f, tween(100, easing = LinearEasing))
            flashAlpha.animateTo(0.0f, tween(300, easing = LinearOutSlowInEasing))
        }

        launch {
            // Card dissolves/shrinks during explosion
            cardAlpha.animateTo(0f, tween(200, easing = LinearEasing))
            cardScale.animateTo(2.0f, tween(200, easing = LinearOutSlowInEasing))
        }

        // Particle and shockwave progress
        explosionProgress.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(800, easing = LinearOutSlowInEasing)
        )

        phase = 3
        onAnimationComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0D13).copy(alpha = 0.9f)) // Backdrop
            .clickable(enabled = false) {}, // Scrim/overlay touch consumer
        contentAlignment = Alignment.Center
    ) {
        if (phase == 1) {
            // Holographic Tarot Matrix Card representing zodiac energy
            Box(
                modifier = Modifier
                    .width(150.dp)
                    .height(240.dp)
                    .graphicsLayer {
                        rotationY = cardRotationY.value
                        rotationZ = cardRotationZ.value
                        scaleX = cardScale.value
                        scaleY = cardScale.value
                        alpha = cardAlpha.value
                        cameraDistance = 16f * density
                    }
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF381E72), Color(0xFF1C1B1F), Color(0xFF1C1B1F))
                        )
                    )
                    .border(1.5.dp, Color(0xFFD0BCFF), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Outer celestial borders
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        color = Color(0xFFD0BCFF),
                        topLeft = Offset(8.dp.toPx(), 8.dp.toPx()),
                        size = size.copy(
                            width = size.width - 16.dp.toPx(),
                            height = size.height - 16.dp.toPx()
                        ),
                        style = Stroke(width = 1.dp.toPx()),
                        alpha = 0.4f
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = sign.symbolChar,
                        color = Color(0xFFD0BCFF),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        style = LocalTextStyle.current.copy(
                            shadow = Shadow(color = Color(0xFFD0BCFF), blurRadius = 16f)
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "§ ${sign.nameCn} §",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "ALIGNMENT CORE",
                        color = SoftGoldText,
                        fontSize = 8.sp,
                        letterSpacing = 1.sp,
                        modifier = Modifier.alpha(0.6f)
                    )
                }
            }
        }

        // Under-card and expanding star bursts
        if (phase == 2) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerOffset = center
                val progress = explosionProgress.value

                // 1. Double shockwave rings
                drawCircle(
                    color = Color(0xFFD0BCFF),
                    radius = progress * 240.dp.toPx(),
                    center = centerOffset,
                    style = Stroke(width = (1f - progress) * 6.dp.toPx()),
                    alpha = (1f - progress)
                )

                drawCircle(
                    color = Color(0xFFEE0979),
                    radius = progress * 160.dp.toPx(),
                    center = centerOffset,
                    style = Stroke(width = (1f - progress) * 3.dp.toPx()),
                    alpha = (1f - progress) * 0.7f
                )

                // 2. Flying shard particles
                val count = 16
                for (i in 0 until count) {
                    val angle = (i * (360f / count)) * (Math.PI / 180f)
                    val dist = progress * (160.dp.toPx() + (i % 3) * 30.dp.toPx())
                    val particleX = centerOffset.x + (Math.cos(angle) * dist).toFloat()
                    val particleY = centerOffset.y + (Math.sin(angle) * dist).toFloat()
                    
                    // Outer star colors
                    val color = if (i % 2 == 0) Color(0xFFD0BCFF) else Color(0xAA00C9FF)
                    val starRadius = (1f - progress) * (4.dp.toPx() + (i % 2) * 3.dp.toPx())
                    
                    drawCircle(
                        color = color,
                        radius = starRadius,
                        center = Offset(particleX, particleY),
                        alpha = 1f - progress
                    )
                }
            }
        }

        // Critical Blast Screen Flash Cover
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = flashAlpha.value))
        )
    }
}
