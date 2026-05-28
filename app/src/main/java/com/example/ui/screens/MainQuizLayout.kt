package com.example.ui.screens

import android.text.format.DateFormat
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.QuizState
import com.example.ui.QuizViewModel
import java.util.*

enum class ActiveTab(val label: String, val icon: ImageVector) {
    QUIZZES("Quizzes", Icons.Default.MenuBook),
    ADD_CUSTOM("Add Custom", Icons.Default.AddCircle),
    STATS("Stats & Scores", Icons.Default.BarChart),
    PROFILE("Profile", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainQuizLayout(
    viewModel: QuizViewModel,
    modifier: Modifier = Modifier
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
    val attempts by viewModel.attempts.collectAsStateWithLifecycle()
    val profileOrNull by viewModel.profile.collectAsStateWithLifecycle()
    val quizState by viewModel.currentQuizState.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(ActiveTab.QUIZZES) }
    
    // Dialog / Selection States
    var selectedCategoryForDetail by remember { mutableStateOf<Category?>(null) }
    val profile = profileOrNull ?: UserProfile(name = "Shia seeker")

    // Outer layout with edge-to-edge scaffolding
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Shia Quiz",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Text(
                                text = "Level Up Your Islamic Knowledge",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MilitaryTech,
                                contentDescription = "XP",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${profile.xp} XP",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            // Respect System Navigation bars insets and avoid cutoffs
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("main_navigation_bar"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                ActiveTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = activeTab == tab && quizState is QuizState.Idle,
                        onClick = {
                            viewModel.resetQuiz()
                            activeTab = tab
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Main navigation controller or active quiz full overlay
            if (quizState !is QuizState.Idle) {
                ActiveQuizView(
                    quizState = quizState,
                    viewModel = viewModel,
                    onBackToHome = {
                        viewModel.resetQuiz()
                        activeTab = ActiveTab.QUIZZES
                    }
                )
            } else {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "tab_transition"
                ) { targetTab ->
                    when (targetTab) {
                        ActiveTab.QUIZZES -> QuizzesScreen(
                            categories = categories,
                            questions = allQuestions,
                            viewModel = viewModel,
                            onCategoryClick = { selectedCategoryForDetail = it }
                        )
                        ActiveTab.ADD_CUSTOM -> AddCustomScreen(
                            categories = categories,
                            viewModel = viewModel
                        )
                        ActiveTab.STATS -> StatsScreen(
                            attempts = attempts,
                            viewModel = viewModel
                        )
                        ActiveTab.PROFILE -> ProfileScreen(
                            profile = profile,
                            attempts = attempts,
                            viewModel = viewModel
                        )
                    }
                }
            }

            // Category Details Drawer / Dialog
            selectedCategoryForDetail?.let { category ->
                CategoryDetailsDialog(
                    category = category,
                    questions = allQuestions.filter { it.categoryId == category.id },
                    onDismiss = { selectedCategoryForDetail = null },
                    onStartQuiz = {
                        selectedCategoryForDetail = null
                        viewModel.startQuiz(category)
                    },
                    onDeleteCategory = {
                        viewModel.deleteCategory(category.id)
                        selectedCategoryForDetail = null
                    }
                )
            }
        }
    }
}

// Map preloaded standard icon string names with dynamic Vector Icons
@Composable
fun getCategoryIcon(iconName: String): ImageVector {
    return when (iconName) {
        "menu_book" -> Icons.Default.MenuBook
        "mosque" -> Icons.Default.AutoAwesome
        "history_edu" -> Icons.Default.Create
        "gavel" -> Icons.Default.Gavel
        else -> Icons.Default.FolderOpen
    }
}

// DRAW custom procedural high-fidelity profile avatars using Canvas
@Composable
fun DrawProfileAvatar(avatarSeed: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(100.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.width / 2

        when (avatarSeed) {
            "avatar_1" -> { // Emerald Crescent
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF1B8A73), Color(0xFF07382E)),
                        center = center,
                        radius = radius
                    )
                )
                // Draw decorative crescent
                drawCircle(
                    color = Color(0xFFE5A93B),
                    radius = radius * 0.45f,
                    center = Offset(center.x - 5.dp.toPx(), center.y - 3.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFF07382E),
                    radius = radius * 0.45f,
                    center = Offset(center.x - 12.dp.toPx(), center.y - 5.dp.toPx())
                )
            }
            "avatar_2" -> { // Golden Gate
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(Color(0xFFE0B644), Color(0xFF906D10), Color(0xFFE0B644)),
                        center = center
                    )
                )
                // Innermost star/square
                drawCircle(
                    color = Color(0xFF0B241E),
                    radius = radius * 0.5f,
                    center = center
                )
                // Draw concentric design lines
                drawCircle(
                    color = Color(0xFFF9D168),
                    radius = radius * 0.4f,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            "avatar_3" -> { // Starry Sky
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF14465B), Color(0xFF0A1821)),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                )
                // Draw little dots for stars
                drawCircle(Color.White, radius = 2.dp.toPx(), center = Offset(center.x - radius * 0.4f, center.y - radius * 0.5f))
                drawCircle(Color.White, radius = 3.dp.toPx(), center = Offset(center.x + radius * 0.5f, center.y - radius * 0.2f))
                drawCircle(Color.White, radius = 1.5f.dp.toPx(), center = Offset(center.x - radius * 0.3f, center.y + radius * 0.4f))
                drawCircle(Color(0xFFFDE68A), radius = 4.dp.toPx(), center = Offset(center.x + radius * 0.1f, center.y + radius * 0.3f))
            }
            "avatar_4" -> { // Ruby Lantern
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFAC2835), Color(0xFF4C0810)),
                        center = center,
                        radius = radius
                    )
                )
                // Lantern center shape
                drawCircle(
                    color = Color(0xFFFA9C74),
                    radius = radius * 0.35f,
                    center = center
                )
                drawCircle(
                    color = Color(0xFF4C0810),
                    radius = radius * 0.25f,
                    center = center
                )
            }
            "avatar_5" -> { // Pure Pearl
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(Color(0xFFE0E7FF), Color(0xFF91A3E2), Color(0xFFE0E7FF)),
                        center = center
                    )
                )
                drawCircle(
                    color = Color(0xFFEEF2F6),
                    radius = radius * 0.55f,
                    center = center
                )
            }
            "avatar_6" -> { // Sufi Rose
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFDE6D90), Color(0xFF7A1C39)),
                        start = Offset(0f, size.height),
                        end = Offset(size.width, 0f)
                    )
                )
                // Rose geometric pattern line circles
                for (i in 1..3) {
                    drawCircle(
                        color = Color(0xFFFFCCDF),
                        radius = radius * (0.25f * i),
                        center = center,
                        style = Stroke(width = 1.5f.dp.toPx())
                    )
                }
            }
            else -> {
                drawCircle(color = Color.Gray)
            }
        }
    }
}

// ---------------- QUIZZES SCREEN (HOME) ----------------
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuizzesScreen(
    categories: List<Category>,
    questions: List<Question>,
    viewModel: QuizViewModel,
    onCategoryClick: (Category) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Banner card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
            ) {
                Text(
                    text = "As-salamu Alaykum!",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Welcome to Shia Quiz. Deepen your understanding of Quranic Tafsir, the biography of the Holy Imams (A), Nahj al-Balagha, and daily Fiqh.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        lineHeight = 18.sp
                    )
                )
            }
        }

        // Section Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Course Categories",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${categories.size}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        if (categories.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "No Categories",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No Categories Found",
                        style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Text(
                        text = "Add custom courses in the 'Add Custom' tab!",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                    )
                }
            }
        } else {
            // Render Categories Grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                categories.forEach { category ->
                    val catQuestions = questions.filter { it.categoryId == category.id }
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCategoryClick(category) }
                            .testTag("category_card_${category.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = getCategoryIcon(category.iconName),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = category.description,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${catQuestions.size} active questions",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "View",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------- CATEGORY DETAILS DRAWERS / DIAOG ----------------
@Composable
fun CategoryDetailsDialog(
    category: Category,
    questions: List<Question>,
    onDismiss: () -> Unit,
    onStartQuiz: () -> Unit,
    onDeleteCategory: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onStartQuiz,
                modifier = Modifier.testTag("start_quiz_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Start Quiz", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = getCategoryIcon(category.iconName),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Divider()
                
                Text(
                    text = "Total Questions: ${questions.size}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )

                if (questions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "This category does not have any questions yet! Please add custom questions in the 'Add Custom' tab before playing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                } else {
                    Text(
                        text = "Take a dynamic 10-question randomized trivia test from this course category. Correct answers will level up your rank!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Delete custom category button (only enabled if custom category, but let's support deleting any category)
                OutlinedButton(
                    onClick = onDeleteCategory,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .testTag("delete_category_button")
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete Course Category")
                }
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

// ---------------- ACTIVE QUIZ PLAYER VIEW ----------------
@Composable
fun ActiveQuizView(
    quizState: QuizState,
    viewModel: QuizViewModel,
    onBackToHome: () -> Unit
) {
    when (quizState) {
        is QuizState.Idle -> {}
        is QuizState.Empty -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Questions Available",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "The course category '${quizState.category.name}' has no questions. Please add custom questions first.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = onBackToHome) {
                        Text("Back to Course List")
                    }
                }
            }
        }
        is QuizState.Active -> {
            val q = quizState.questions[quizState.currentIndex]
            val selectedOption = quizState.selectedAnswers[quizState.currentIndex]

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header progress
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackToHome) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Exit Quiz")
                    }
                    Text(
                        text = quizState.category.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Q: ${quizState.currentIndex + 1}/${quizState.questions.size}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Progress Bar
                LinearProgressIndicator(
                    progress = { (quizState.currentIndex + 1).toFloat() / quizState.questions.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer
                )

                // Question Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = q.questionText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 28.sp
                            )
                        )
                    }
                }

                Text(
                    text = "Select one answer:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Options list
                val options = listOf(
                    0 to q.optionA,
                    1 to q.optionB,
                    2 to q.optionC,
                    3 to q.optionD
                )

                options.forEach { (index, optionText) ->
                    val isSelected = selectedOption == index
                    val containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                    val borderColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    }

                    Surface(
                        onClick = { viewModel.selectAnswer(index) },
                        shape = RoundedCornerShape(16.dp),
                        color = containerColor,
                        border = BorderStroke(2.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_option_${index}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    val prefix = when(index) {
                                        0 -> "A"
                                        1 -> "B"
                                        2 -> "C"
                                        else -> "D"
                                    }
                                    Text(
                                        text = prefix,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.prevQuestion() },
                        enabled = quizState.currentIndex > 0,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Previous")
                    }

                    Button(
                        onClick = { viewModel.nextQuestion() },
                        enabled = selectedOption != null,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("quiz_next_button")
                    ) {
                        val isLast = quizState.currentIndex == quizState.questions.size - 1
                        Text(if (isLast) "Finish Quiz" else "Next Question")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (isLast) Icons.Default.CheckCircle else Icons.Default.ChevronRight,
                            contentDescription = null
                        )
                    }
                }
            }
        }
        is QuizState.Finished -> {
            val passed = quizState.percentage >= 60f
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Trophy card
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (passed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = if (passed) Icons.Default.EmojiEvents else Icons.Default.SentimentDissatisfied,
                            contentDescription = null,
                            tint = if (passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (passed) "Mabrook! Excellent!" else "Keep Learning",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (passed) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Course: ${quizState.category.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (passed) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Score block
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp)),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Correct", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = "${quizState.correctCount} / ${quizState.totalQuestions}",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            // Percentage block
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp)),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Percentage", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = "${quizState.percentage.toInt()}%",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "+${quizState.correctCount * 10} XP gained",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }

                // Educational Explanations List
                Text(
                    text = "Review & Learn",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 8.dp)
                )

                quizState.questions.forEachIndexed { index, question ->
                    val chosen = quizState.selectedAnswers[index]
                    val isCorrect = chosen == question.correctOption

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isCorrect) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                    contentDescription = null,
                                    tint = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Q${index + 1}: ${question.questionText}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    // User Choice vs Correct Choice
                                    val optionsText = listOf(question.optionA, question.optionB, question.optionC, question.optionD)
                                    Text(
                                        text = "Your Answer: ${chosen?.let { optionsText.getOrNull(it) } ?: "Skipped"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                    )
                                    if (!isCorrect) {
                                        Text(
                                            text = "Correct Answer: ${optionsText[question.correctOption]}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    // Explanation text
                                    if (question.explanation.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                text = "Knowledge: ${question.explanation}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onBackToHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("quiz_finish_back_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Return to Course Hub", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ---------------- ADD CUSTOM CONTENT TAB ----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCustomScreen(
    categories: List<Category>,
    viewModel: QuizViewModel
) {
    var activeSubTab by remember { mutableStateOf(0) } // 0 = Category, 1 = Question
    
    // Category entry state
    var categoryName by remember { mutableStateOf("") }
    var categoryDescription by remember { mutableStateOf("") }
    var categoryIcon by remember { mutableStateOf("menu_book") }

    // Question entry state
    var selectedCatForQuestion by remember { mutableStateOf<Category?>(null) }
    var questionText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctOptIndex by remember { mutableStateOf(0) }
    var explanationText by remember { mutableStateOf("") }

    val context = LocalContext.current
    var showCategorySuccess by remember { mutableStateOf(false) }
    var showQuestionSuccess by remember { mutableStateOf(false) }

    // Seeding category dropdown helper
    LaunchedEffect(categories) {
        if (selectedCatForQuestion == null && categories.isNotEmpty()) {
            selectedCatForQuestion = categories.first()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Content Creation Studio",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = "Create custom Shia courses or add questions directly into existing categories. Changes reflect in real-time.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Custom M3 Segmented Control / Tab rows
        TabRow(selectedTabIndex = activeSubTab, containerColor = Color.Transparent) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("Add New Course") }
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text("Add Custom Question") }
            )
        }

        if (activeSubTab == 0) {
            // CATEGORY CREATOR
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "New Course Category Details",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = categoryName,
                        onValueChange = { categoryName = it },
                        label = { Text("Course Name") },
                        placeholder = { Text("e.g. Duas & Supplications") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("category_name_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )

                    OutlinedTextField(
                        value = categoryDescription,
                        onValueChange = { categoryDescription = it },
                        label = { Text("Short Description") },
                        placeholder = { Text("Describe what users will learn in this course") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("category_desc_input"),
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                    )

                    Text(
                        text = "Select Course Icon:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Icon options grid
                    val iconOptions = listOf(
                        "menu_book" to "Book / Quran",
                        "mosque" to "Spiritual Star",
                        "history_edu" to "Pen / Scroll",
                        "gavel" to "Judicial Gavel"
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        iconOptions.forEach { (iconValue, label) ->
                            val isSel = categoryIcon == iconValue
                            Surface(
                                onClick = { categoryIcon = iconValue },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = BorderStroke(
                                    width = 2.dp,
                                    color = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Icon(
                                        imageVector = getCategoryIcon(iconValue),
                                        contentDescription = null,
                                        tint = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (showCategorySuccess) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Course category added successfully!", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 12.sp)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (categoryName.isNotBlank() && categoryDescription.isNotBlank()) {
                                viewModel.addCategory(categoryName, categoryDescription, categoryIcon)
                                categoryName = ""
                                categoryDescription = ""
                                showCategorySuccess = true
                            }
                        },
                        enabled = categoryName.isNotBlank() && categoryDescription.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_category_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Publish Course Category", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // QUESTION CREATOR
            if (categories.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f))
                ) {
                    Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Please create at least one course category before adding custom questions.",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Add Custom Question",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        // Category Dropdown/Selector
                        var expandedBy by remember { mutableStateOf(false) }
                        Text(
                            text = "Choose Destination Course:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { expandedBy = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("course_dropdown_trigger")
                            ) {
                                Text(selectedCatForQuestion?.name ?: "Select Course")
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(
                                expanded = expandedBy,
                                onDismissRequest = { expandedBy = false }
                            ) {
                                categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat.name) },
                                        onClick = {
                                            selectedCatForQuestion = cat
                                            expandedBy = false
                                        }
                                    )
                                }
                            }
                        }

                        // Text Field Question Text
                        OutlinedTextField(
                            value = questionText,
                            onValueChange = { questionText = it },
                            label = { Text("Question Text") },
                            placeholder = { Text("What would you like to ask?") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("question_text_input"),
                            maxLines = 3,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                        )

                        // 4 options Text Fields
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = optA,
                                onValueChange = { optA = it },
                                label = { Text("Option A") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("option_a_input"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = optB,
                                onValueChange = { optB = it },
                                label = { Text("Option B") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("option_b_input"),
                                singleLine = true
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = optC,
                                onValueChange = { optC = it },
                                label = { Text("Option C") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("option_c_input"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = optD,
                                onValueChange = { optD = it },
                                label = { Text("Option D") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("option_d_input"),
                                singleLine = true
                            )
                        }

                        // Select Correct Answer Radio Row
                        Text(
                            text = "Correct Answer Option:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(0 to "A", 1 to "B", 2 to "C", 3 to "D").forEach { (idx, l) ->
                                val isChosen = correctOptIndex == idx
                                FilterChip(
                                    selected = isChosen,
                                    onClick = { correctOptIndex = idx },
                                    label = { Text("Option $l") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Explanation
                        OutlinedTextField(
                            value = explanationText,
                            onValueChange = { explanationText = it },
                            label = { Text("Educational Explanation") },
                            placeholder = { Text("Why is this the correct answer? Provide sources.") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("explanation_input"),
                            maxLines = 3,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                        )

                        if (showQuestionSuccess) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Question added successfully to category!", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 12.sp)
                                }
                            }
                        }

                        Button(
                            onClick = {
                                selectedCatForQuestion?.let { cat ->
                                    if (questionText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && optC.isNotBlank() && optD.isNotBlank()) {
                                        viewModel.addQuestion(
                                            categoryId = cat.id,
                                            text = questionText,
                                            a = optA,
                                            b = optB,
                                            c = optC,
                                            d = optD,
                                            correct = correctOptIndex,
                                            explanation = explanationText
                                        )
                                        // Reset question entry state
                                        questionText = ""
                                        optA = ""
                                        optB = ""
                                        optC = ""
                                        optD = ""
                                        explanationText = ""
                                        showQuestionSuccess = true
                                    }
                                }
                            },
                            enabled = questionText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && optC.isNotBlank() && optD.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_question_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Publish Question", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ---------------- USER REAL-TIME STATS SCREEN ----------------
@Composable
fun StatsScreen(
    attempts: List<QuizAttempt>,
    viewModel: QuizViewModel
) {
    val totalQuizzes = attempts.size
    val averageScore = if (attempts.isEmpty()) 0f else attempts.map { it.percentage }.average().toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Performance Dashboard",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )

        // Summary Statistics Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Quiz,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Completed", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = "$totalQuizzes",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Timeline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Average Score", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = "${averageScore.toInt()}%",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (averageScore >= 60f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    )
                }
            }
        }

        // Custom drawn Score Trend Chart using Canvas to visualize scores in real-time
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Historical Score Trend (%)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (attempts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No history available. Complete a quiz to view real-time trends!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val lineColor = MaterialTheme.colorScheme.secondary
                    val nodeColor = MaterialTheme.colorScheme.primary
                    val nodeBgColor = MaterialTheme.colorScheme.background
                    // Draw customized trend chart inside Canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val widthScale = size.width / (if (attempts.size > 1) (attempts.size - 1) else 1).toFloat()
                        val heightLimit = size.height

                        // Draw Grid Horizontal Lines at 0%, 50%, 100%
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            start = Offset(0f, heightLimit / 2),
                            end = Offset(size.width, heightLimit / 2),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            start = Offset(0f, heightLimit),
                            end = Offset(size.width, heightLimit),
                            strokeWidth = 2.dp.toPx()
                        )

                        // Plot nodes
                        val points = attempts.reversed().mapIndexed { idx, attempt ->
                            val scoreFraction = attempt.percentage / 100f
                            val x = if (attempts.size > 1) idx * widthScale else size.width / 2f
                            val y = heightLimit - (scoreFraction * heightLimit)
                            Offset(x, y)
                        }

                        // Draw line connecting the plot nodes
                        for (i in 0 until points.size - 1) {
                            drawLine(
                                color = lineColor,
                                start = points[i],
                                end = points[i + 1],
                                strokeWidth = 3.dp.toPx()
                            )
                        }

                        // Draw circles for nodes
                        points.forEach { pt ->
                            drawCircle(
                                color = nodeColor,
                                radius = 4.dp.toPx(),
                                center = pt
                            )
                            drawCircle(
                                color = nodeBgColor,
                                radius = 2.dp.toPx(),
                                center = pt
                            )
                        }
                    }
                }
            }
        }

        // List of last quiz attempts
        Text(
            text = "Score History Logs",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(top = 8.dp)
        )

        if (attempts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "None recorded yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        } else {
            attempts.forEach { att ->
                val dateStr = DateFormat.format("dd MMM yyyy, hh:mm a", Date(att.timestamp)).toString()
                val scoreSuccess = att.percentage >= 60f

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = att.categoryName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${att.correctCount} / ${att.totalQuestions}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (scoreSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "${att.percentage.toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (scoreSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Clear statistics button
            OutlinedButton(
                onClick = { viewModel.clearScores() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .testTag("clear_history_button")
            ) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Clear Score History Logs")
            }
        }
    }
}

// ---------------- USER PROFILE SCREEN ----------------
@Composable
fun ProfileScreen(
    profile: UserProfile,
    attempts: List<QuizAttempt>,
    viewModel: QuizViewModel
) {
    var isEditingName by remember { mutableStateOf(false) }
    var editedName by remember { mutableStateOf(profile.name) }
    var selectedAvatar by remember { mutableStateOf(profile.avatarSeed) }

    val avatars = listOf(
        "avatar_1" to "Emerald Crescent",
        "avatar_2" to "Golden Sun",
        "avatar_3" to "Starry Night",
        "avatar_4" to "Red Lantern",
        "avatar_5" to "Pure Pearly",
        "avatar_6" to "Sufi Rose"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile Avatar Display and Rank Titles
        Box(contentAlignment = Alignment.BottomEnd) {
            DrawProfileAvatar(
                avatarSeed = selectedAvatar,
                modifier = Modifier
                    .size(110.dp)
                    .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .padding(4.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Text(
                text = profile.title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        // Edit Profile Username fields
        if (isEditingName) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = { Text("Your Spiritual Name") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("username_edit_input"),
                    singleLine = true
                )
                IconButton(
                    onClick = {
                        if (editedName.isNotBlank()) {
                            viewModel.updateProfile(editedName, selectedAvatar)
                            isEditingName = false
                        }
                    },
                    modifier = Modifier.testTag("username_save_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Save name",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                IconButton(
                    onClick = { isEditingName = true },
                    modifier = Modifier.testTag("username_edit_trigger_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit name",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Favorite Course tag
        Text(
            text = "Favorite Course: ${profile.favoriteCategory}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // Choose Interactive Avatar Panel
        Text(
            text = "Customize Profile Avatar",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.align(Alignment.Start)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(avatars) { (seed, name) ->
                val isSelected = selectedAvatar == seed
                Card(
                    modifier = Modifier
                        .clickable {
                            selectedAvatar = seed
                            viewModel.updateProfile(editedName, seed)
                        }
                        .testTag("avatar_option_${seed}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = 2.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                    )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        DrawProfileAvatar(avatarSeed = seed, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Level achievements and Milestones Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Rank Accomplishments",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Filter1, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Studious (Talib): Earn 80+ XP",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (profile.xp >= 80) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        fontWeight = if (profile.xp >= 80) FontWeight.Bold else FontWeight.Normal
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Filter2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Theologian (Alim): Earn 150+ XP",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (profile.xp >= 150) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        fontWeight = if (profile.xp >= 150) FontWeight.Bold else FontWeight.Normal
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Filter3, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Grand Scholar (Mujtahid): Earn 250+ XP",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (profile.xp >= 250) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        fontWeight = if (profile.xp >= 250) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
