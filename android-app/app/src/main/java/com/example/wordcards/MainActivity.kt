package com.example.wordcards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.wordcards.api.AudioManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WordCardsTheme {
                val viewModel: MainViewModel = viewModel()
                WordCardsApp(viewModel)
            }
        }
    }
}

@Composable
fun WordCardsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF6C63FF),
            secondary = Color(0xFF03DAC6),
            background = Color(0xFF121212),
            surface = Color(0xFF1E1E1E),
            onPrimary = Color.White,
            onSecondary = Color.Black,
            onBackground = Color.White,
            onSurface = Color.White
        ),
        content = content
    )
}

@Composable
fun WordCardsApp(viewModel: MainViewModel = viewModel()) {
    if (!viewModel.isAuthenticated) {
        AuthScreen(viewModel)
    } else {
        MainAppScreen(viewModel)
    }
}

@Composable
fun AuthScreen(viewModel: MainViewModel) {
    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1A2E), Color(0xFF16213E))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "WordCards",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6C63FF)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isLogin) "Вхід" else "Реєстрація",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(32.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !viewModel.isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Пароль") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    enabled = !viewModel.isLoading
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (isLogin) {
                            viewModel.login(email, password,
                                onSuccess = { errorMessage = "" },
                                onError = { errorMessage = it }
                            )
                        } else {
                            viewModel.register(email, password,
                                onSuccess = { errorMessage = "" },
                                onError = { errorMessage = it }
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !viewModel.isLoading
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = if (isLogin) "Увійти" else "Зареєструватися",
                            fontSize = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = {
                        isLogin = !isLogin
                        errorMessage = ""
                    },
                    enabled = !viewModel.isLoading
                ) {
                    Text(
                        text = if (isLogin) "Немає акаунту? Зареєструйтесь" else "Вже є акаунт? Увійдіть",
                        color = Color(0xFF6C63FF)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: MainViewModel) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (viewModel.currentScreen) {
                            "categories" -> "Розділи"
                            "learned" -> "Вивчені слова"
                            "settings" -> "Налаштування"
                            else -> "WordCards"
                        }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E1E1E)
                ),
                actions = {
                    if (viewModel.currentScreen == "categories") {
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.Add, "Додати розділ")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF1E1E1E)) {
                NavigationBarItem(
                    selected = viewModel.currentScreen == "categories",
                    onClick = {
                        viewModel.currentScreen = "categories"
                        viewModel.loadCategories()
                    },
                    icon = { Icon(Icons.Default.List, "Розділи") },
                    label = { Text("Розділи") }
                )
                NavigationBarItem(
                    selected = viewModel.currentScreen == "learned",
                    onClick = {
                        viewModel.currentScreen = "learned"
                        viewModel.loadLearnedWords()
                    },
                    icon = { Icon(Icons.Default.CheckCircle, "Вивчені") },
                    label = { Text("Вивчені") }
                )
                NavigationBarItem(
                    selected = viewModel.currentScreen == "settings",
                    onClick = { viewModel.currentScreen = "settings" },
                    icon = { Icon(Icons.Default.Settings, "Налаштування") },
                    label = { Text("Налаштування") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (viewModel.currentScreen) {
                "categories" -> CategoriesScreen(viewModel)
                "learned" -> ImprovedLearnedWordsScreen(viewModel)
                "settings" -> SettingsScreen(viewModel)
                "words" -> WordsScreen(viewModel)
            }
        }
    }

    if (showAddDialog) {
        AddCategoryDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name ->
                viewModel.addCategory(name)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun CategoriesScreen(viewModel: MainViewModel) {
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadCategories()
    }

    if (viewModel.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF121212))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(viewModel.categories, key = { it.id }) { category ->
                CategoryCardWithActions(
                    category = category,
                    onClick = {
                        viewModel.currentCategory = category
                        viewModel.loadWords(category.id)
                        viewModel.currentScreen = "words"
                    },
                    onEdit = { editingCategory = category },
                    onDelete = { deletingCategory = category }
                )
            }
        }
    }

    editingCategory?.let { category ->
        EditCategoryDialog(
            category = category,
            onDismiss = { editingCategory = null },
            onSave = { newName ->
                viewModel.updateCategory(category.id, newName)
                editingCategory = null
            }
        )
    }

    deletingCategory?.let { category ->
        DeleteConfirmationDialog(
            title = "Видалити розділ?",
            message = "Ви впевнені, що хочете видалити розділ \"${category.name}\"? Всі слова в ньому будуть видалені.",
            onDismiss = { deletingCategory = null },
            onConfirm = {
                viewModel.deleteCategory(category.id)
                deletingCategory = null
            }
        )
    }
}

@Composable
fun WordsScreen(viewModel: MainViewModel) {
    var showAddWordDialog by remember { mutableStateOf(false) }
    var editingWord by remember { mutableStateOf<Word?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val categoryId = viewModel.currentCategory?.id ?: return

    val notLearnedWords = viewModel.words.filter { !it.isLearned }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                viewModel.currentScreen = "categories"
                viewModel.loadCategories()
            }) {
                Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White)
            }

            Text(
                text = viewModel.currentCategory?.name ?: "",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            IconButton(onClick = { showAddWordDialog = true }) {
                Icon(Icons.Default.Add, "Додати слово", tint = Color(0xFF6C63FF))
            }
        }

        if (notLearnedWords.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(120.dp),
                        tint = Color(0xFF4CAF50).copy(alpha = 0.3f)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Всі слова вивчені! 🎉",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Додайте нові слова або перегляньте вивчені в розділі 'Вивчені'",
                        fontSize = 14.sp,
                        color = Color.Gray.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(notLearnedWords, key = { it.id }) { word ->
                    WordCard(
                        word = word,
                        onToggleLearned = { viewModel.toggleLearnedStatus(word) },
                        onEdit = { editingWord = word },
                        onDelete = { viewModel.deleteWord(word.id) }
                    )
                }
            }
        }
    }

    if (showAddWordDialog) {
        AddWordDialog(
            isLoading = isLoading,
            onDismiss = {
                showAddWordDialog = false
                isLoading = false
            },
            onAdd = { wordInput ->
                isLoading = true
                scope.launch {
                    viewModel.addWord(categoryId, wordInput)
                    isLoading = false
                    showAddWordDialog = false
                }
            }
        )
    }

    if (editingWord != null) {
        EditWordDialog(
            word = editingWord!!,
            onDismiss = { editingWord = null },
            onSave = { translation, transcription, imageUrl ->
                viewModel.updateWordData(editingWord!!.id, translation, transcription, imageUrl)
                editingWord = null
            }
        )
    }
}

@Composable
fun WordCard(
    word: Word,
    onToggleLearned: (Word) -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    var showImage by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (word.isLearned) Color(0xFF2A4A2A) else Color(0xFF1E1E1E)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = word.word,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        if (word.audioUrl.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { AudioManager.playAudio(context, word.audioUrl) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Прослухати",
                                    tint = Color(0xFF6C63FF),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = word.transcription,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = word.translation,
                        fontSize = 18.sp,
                        color = Color(0xFF03DAC6)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    IconButton(onClick = { onToggleLearned(word) }) {
                        Icon(
                            imageVector = if (word.isLearned) Icons.Default.CheckCircle else Icons.Default.StarBorder,
                            contentDescription = "Вивчено",
                            tint = if (word.isLearned) Color(0xFF4CAF50) else Color.Gray
                        )
                    }

                    if (onEdit != null || onDelete != null) {
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Меню",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                if (onEdit != null) {
                                    DropdownMenuItem(
                                        text = { Text("Редагувати") },
                                        onClick = {
                                            showMenu = false
                                            onEdit()
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.Edit, "Редагувати")
                                        }
                                    )
                                }
                                if (onDelete != null) {
                                    DropdownMenuItem(
                                        text = { Text("Видалити", color = Color.Red) },
                                        onClick = {
                                            showMenu = false
                                            showDeleteDialog = true
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.Delete, "Видалити", tint = Color.Red)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (word.imageUrl.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = { showImage = !showImage }) {
                    Icon(
                        imageVector = if (showImage) Icons.Default.KeyboardArrowUp else Icons.Default.Image,
                        contentDescription = "Зображення",
                        tint = Color(0xFF6C63FF)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (showImage) "Сховати зображення" else "Показати зображення",
                        color = Color(0xFF6C63FF)
                    )
                }

                if (showImage) {
                    Spacer(modifier = Modifier.height(8.dp))
                    AsyncImage(
                        model = word.imageUrl,
                        contentDescription = word.word,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = word.progress / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFF6C63FF),
                trackColor = Color(0xFF2A2A2A)
            )
        }
    }

    if (showDeleteDialog && onDelete != null) {
        DeleteConfirmationDialog(
            title = "Видалити слово?",
            message = "Ви впевнені, що хочете видалити \"${word.word}\"?",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                onDelete()
                showDeleteDialog = false
            }
        )
    }
}

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Користувач",
                    tint = Color(0xFF6C63FF),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Email",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = viewModel.currentUser?.email ?: "",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.logout() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.ExitToApp, "Вийти")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Вийти з акаунту")
        }
    }
}

@Composable
fun AddCategoryDialog(onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новий розділ") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Назва розділу") },
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotEmpty()) onAdd(name) },
                enabled = name.isNotEmpty()
            ) {
                Text("Додати")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Скасувати")
            }
        }
    )
}

@Composable
fun AddWordDialog(
    isLoading: Boolean = false,
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var word by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Нове слово") },
        text = {
            Column {
                OutlinedTextField(
                    value = word,
                    onValueChange = { word = it },
                    label = { Text("Слово англійською") },
                    singleLine = true,
                    enabled = !isLoading
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Переклад, транскрипція, аудіо та зображення будуть додані автоматично",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                if (isLoading) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(word) },
                enabled = word.isNotEmpty() && !isLoading
            ) {
                Text(if (isLoading) "Завантаження..." else "Додати")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Скасувати")
            }
        }
    )
}

@Composable
fun EditWordDialog(
    word: Word,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var translation by remember { mutableStateOf(word.translation) }
    var transcription by remember { mutableStateOf(word.transcription) }
    var imageUrl by remember { mutableStateOf(word.imageUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редагувати: ${word.word}") },
        text = {
            Column {
                OutlinedTextField(
                    value = translation,
                    onValueChange = { translation = it },
                    label = { Text("Переклад") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = transcription,
                    onValueChange = { transcription = it },
                    label = { Text("Транскрипція") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("URL зображення") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(translation, transcription, imageUrl) },
                enabled = translation.isNotEmpty()
            ) {
                Text("Зберегти")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Скасувати")
            }
        }
    )
}