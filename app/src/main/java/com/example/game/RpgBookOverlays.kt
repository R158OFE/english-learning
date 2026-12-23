package com.example.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.InteractiveTappableText
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.FarmBorder
import com.example.ui.theme.FarmCream
import com.example.ui.theme.FarmGrass
import com.example.ui.theme.PixelSun
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun RpgBooksellerDialogOverlay(
    npc: NpcDefinition,
    messages: List<NpcChatEntry>,
    isThinking: Boolean,
    error: String?,
    relationship: Int,
    coins: Int,
    isGeneratingBook: Boolean,
    bookGenStatus: String?,
    bookGenError: String?,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onTranslateText: suspend (String) -> String,
    onSendChat: (String) -> Unit,
    onBuyBook: (String) -> Unit,
    onClose: () -> Unit
) {
    // 0 = Talk, 1 = Buy Books (exactly 2 options per spec!)
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedGenre by remember { mutableStateOf(RpgConfig.BOOK_GENRES.first()) }
    var draft by remember { mutableStateOf("") }
    var insufficientMsg by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val translatedMap = remember { mutableStateMapOf<Int, String>() }
    val showTranslated = remember { mutableStateMapOf<Int, Boolean>() }
    val translatingIdx = remember { mutableStateMapOf<Int, Boolean>() }

    val canAfford = coins >= RpgConfig.BOOK_PRICE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FarmCream,
            border = BorderStroke(2.5.dp, FarmBorder),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.76f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${npc.name} · ${npc.profession} (❤ $relationship)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = FarmBorder
                        )
                        Text(
                            text = "Village Library · $coins Coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = TealPrimary
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = FarmBorder)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Exactly 2 English Options: Talk & Buy Books
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BooksellerTabPill(
                        text = "Talk",
                        icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        selected = selectedTab == 0,
                        modifier = Modifier.weight(1f).testTag("bookseller_tab_talk"),
                        onClick = { selectedTab = 0 }
                    )
                    BooksellerTabPill(
                        text = "Buy Books",
                        icon = { Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        selected = selectedTab == 1,
                        modifier = Modifier.weight(1f).testTag("bookseller_tab_buy"),
                        onClick = { selectedTab = 1 }
                    )
                }

                Spacer(Modifier.height(10.dp))

                if (selectedTab == 0) {
                    // TALK TAB
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(messages) { idx, m ->
                            val isShowingVi = showTranslated[idx] == true
                            val viCached = translatedMap[idx]
                            val isLoadingVi = translatingIdx[idx] == true

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (m.isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    color = if (m.isUser) FarmGrass else SurfaceWhite,
                                    border = BorderStroke(1.dp, if (m.isUser) FarmGrass else BorderSlate),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.widthIn(max = 310.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        if (!m.correctedEcho.isNullOrBlank()) {
                                            Text(
                                                text = "Natural phrasing: \"${m.correctedEcho}\"",
                                                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                                color = TealPrimary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                        }
                                        if (m.isUser) {
                                            Text(m.text, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                        } else {
                                            InteractiveTappableText(
                                                text = if (isShowingVi && !viCached.isNullOrBlank()) viCached else m.text,
                                                style = MaterialTheme.typography.bodySmall,
                                                onWordTap = { w, ctx -> onWordTap(w, ctx, "Library · ${npc.name}") }
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        if (isShowingVi) {
                                                            showTranslated[idx] = false
                                                        } else if (!viCached.isNullOrBlank()) {
                                                            showTranslated[idx] = true
                                                        } else if (!isLoadingVi) {
                                                            translatingIdx[idx] = true
                                                            scope.launch {
                                                                val vi = onTranslateText(m.text)
                                                                translatedMap[idx] = vi
                                                                showTranslated[idx] = true
                                                                translatingIdx[idx] = false
                                                            }
                                                        }
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    if (isLoadingVi) {
                                                        CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                                                    } else {
                                                        Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(13.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text(
                                                            text = if (isShowingVi) "Show English" else "Translate",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (isThinking) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = FarmGrass)
                                    Spacer(Modifier.width(8.dp))
                                    Text("${npc.name} is thinking...", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                        if (error != null) {
                            item { Text(error, color = ErrorRed, style = MaterialTheme.typography.labelSmall) }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text("Chat in English with ${npc.name}...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    val t = draft
                                    draft = ""
                                    onSendChat(t)
                                }
                            },
                            enabled = !isThinking,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = FarmGrass)
                        }
                    }
                } else {
                    // BUY BOOKS TAB
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                color = SurfaceWhite,
                                border = BorderStroke(1.5.dp, FarmBorder.copy(alpha = 0.25f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Order an Original English Book",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = FarmBorder
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Includes a custom Title, Table of Contents (5+ chapters), and Chapter 1 (~900 words) ready on your Bookshelf at home. Future chapters load on demand.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Surface(color = PixelSun, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "Fixed Price: ${RpgConfig.BOOK_PRICE} Coins / Book",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF451A03),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Choose a Genre:",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = FarmBorder
                            )
                            Spacer(Modifier.height(6.dp))
                            val rows = RpgConfig.BOOK_GENRES.chunked(2)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                rows.forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { genre ->
                                            val sel = genre == selectedGenre
                                            FilterChip(
                                                selected = sel,
                                                onClick = {
                                                    selectedGenre = genre
                                                    insufficientMsg = false
                                                },
                                                label = { Text(genre, maxLines = 1) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = FarmGrass,
                                                    selectedLabelColor = Color.White
                                                ),
                                                modifier = Modifier.weight(1f).height(44.dp)
                                            )
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        if (insufficientMsg || !canAfford) {
                            item {
                                Surface(
                                    color = ErrorRed.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, ErrorRed),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Not enough Coins (need ${RpgConfig.BOOK_PRICE} Coins, you have $coins Coins).",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = ErrorRed,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }

                        if (isGeneratingBook && !bookGenStatus.isNullOrBlank()) {
                            item {
                                Surface(
                                    color = TealSoft,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = TealPrimary)
                                        Spacer(Modifier.width(10.dp))
                                        Text(bookGenStatus, style = MaterialTheme.typography.bodySmall, color = TealPrimary)
                                    }
                                }
                            }
                        }

                        if (!bookGenError.isNullOrBlank()) {
                            item {
                                Text(bookGenError, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (!canAfford) {
                                insufficientMsg = true
                            } else {
                                insufficientMsg = false
                                onBuyBook(selectedGenre)
                            }
                        },
                        enabled = !isGeneratingBook,
                        colors = ButtonDefaults.buttonColors(containerColor = if (canAfford) FarmGrass else Color(0xFF94A3B8)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("bookseller_buy_confirm_button")
                    ) {
                        Text(
                            text = if (isGeneratingBook) "Writing your book..." else "Buy \"$selectedGenre\" (${RpgConfig.BOOK_PRICE} Coins)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BooksellerTabPill(
    text: String,
    icon: @Composable () -> Unit,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) FarmGrass else SurfaceWhite,
        border = BorderStroke(1.5.dp, FarmBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box { icon() }
            Spacer(Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else FarmBorder
            )
        }
    }
}

@Composable
fun RpgBookshelfOverlay(
    books: List<OwnedBook>,
    onOpenBook: (OwnedBook) -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FarmCream,
            border = BorderStroke(2.5.dp, FarmBorder),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.72f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = FarmBorder)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "MY BOOKSHELF (${books.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = FarmBorder
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close Bookshelf", tint = FarmBorder)
                    }
                }
                HorizontalDivider(color = FarmBorder.copy(alpha = 0.2f))
                Spacer(Modifier.height(10.dp))

                if (books.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                            Icon(
                                Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = TextSecondary.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Your bookshelf is empty.",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = FarmBorder
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Visit Arthur inside the Village Library to buy your first AI-written English book (${RpgConfig.BOOK_PRICE} Coins).",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(books, key = { it.id }) { book ->
                            val curCh = (book.currentChapterIndex + 1).coerceIn(1, book.chapters.size.coerceAtLeast(1))
                            val generatedCount = book.chapters.count { it.isGenerated }
                            Surface(
                                color = SurfaceWhite,
                                border = BorderStroke(1.5.dp, FarmBorder.copy(alpha = 0.25f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = book.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = FarmBorder
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Surface(color = TealSoft, shape = RoundedCornerShape(4.dp)) {
                                                Text(
                                                    text = book.genre,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = TealPrimary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(13.dp))
                                            Text(
                                                text = "Ch. $curCh/${book.chapters.size} · $generatedCount cached",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { onOpenBook(book) },
                                        colors = ButtonDefaults.buttonColors(containerColor = FarmGrass),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(42.dp)
                                    ) {
                                        Text("Read", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RpgBookReaderOverlay(
    book: OwnedBook,
    isLoadingChapter: Boolean,
    chapterError: String?,
    onSelectChapter: (Int) -> Unit,
    onTranslateParagraph: (chapterIndex: Int, paragraphIndex: Int, text: String) -> Unit,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onClose: () -> Unit
) {
    var showToc by remember { mutableStateOf(false) }
    val showViParagraphs = remember(book.id, book.currentChapterIndex) { mutableStateMapOf<Int, Boolean>() }

    val chIndex = book.currentChapterIndex.coerceIn(0, book.chapters.lastIndex.coerceAtLeast(0))
    val chapter = book.chapters.getOrNull(chIndex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF3E0))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top reader bar
            Surface(
                color = FarmCream,
                border = BorderStroke(1.dp, FarmBorder.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Bookshelf", tint = FarmBorder)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = FarmBorder,
                            maxLines = 1
                        )
                        Text(
                            text = "${book.genre} · Chapter ${chIndex + 1}/${book.chapters.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TealPrimary
                        )
                    }
                    IconButton(onClick = { showToc = !showToc }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.FormatListBulleted, contentDescription = "Table of Contents", tint = FarmBorder)
                    }
                }
            }

            if (showToc) {
                Surface(
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderSlate),
                    modifier = Modifier.fillMaxWidth().padding(10.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Table of Contents", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = FarmBorder)
                        Spacer(Modifier.height(6.dp))
                        book.chapters.forEachIndexed { i, ch ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showToc = false
                                        onSelectChapter(i)
                                    }
                                    .background(if (i == chIndex) TealSoft else Color.Transparent, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${ch.number}. ${ch.title}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (i == chIndex) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (i == chIndex) TealPrimary else TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (ch.isGenerated) "Saved" else "Tap to load",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (ch.isGenerated) FarmGrass else TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Chapter content
            if (isLoadingChapter) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = FarmGrass)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Writing Chapter ${chIndex + 1}...",
                            style = MaterialTheme.typography.titleSmall,
                            color = FarmBorder
                        )
                        Text(
                            text = "This chapter will be saved locally for offline reading.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            } else if (chapter != null) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text(
                            text = "Chapter ${chapter.number}: ${chapter.title}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = FarmBorder
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${chapter.wordCount} words · Tap any word to look up",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(color = FarmBorder.copy(alpha = 0.2f))
                    }

                    if (!chapterError.isNullOrBlank()) {
                        item {
                            Text(chapterError, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    if (chapter.paragraphs.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(chapter.summary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = { onSelectChapter(chIndex) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FarmGrass)
                                ) {
                                    Text("Generate Chapter ${chapter.number}", color = Color.White)
                                }
                            }
                        }
                    } else {
                        itemsIndexed(chapter.paragraphs) { pIdx, para ->
                            val viText = chapter.paragraphTranslations[pIdx]
                            val showingVi = showViParagraphs[pIdx] == true
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                InteractiveTappableText(
                                    text = para,
                                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp, color = TextPrimary),
                                    onWordTap = { w, ctx -> onWordTap(w, ctx, "Book · ${book.title}") }
                                )
                                Spacer(Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = {
                                        if (showingVi) {
                                            showViParagraphs[pIdx] = false
                                        } else {
                                            showViParagraphs[pIdx] = true
                                            if (viText.isNullOrBlank()) {
                                                onTranslateParagraph(chIndex, pIdx, para)
                                            }
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (showingVi) "Hide translation" else "Translate paragraph",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                                    )
                                }
                                if (showingVi) {
                                    Spacer(Modifier.height(6.dp))
                                    if (viText.isNullOrBlank()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Translating...", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        }
                                    } else {
                                        Text(
                                            text = viText,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontStyle = FontStyle.Italic,
                                                lineHeight = 20.sp
                                            ),
                                            color = TealPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom chapter navigation bar
            Surface(
                color = FarmCream,
                border = BorderStroke(1.dp, FarmBorder.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (chIndex > 0) onSelectChapter(chIndex - 1) },
                        enabled = chIndex > 0 && !isLoadingChapter,
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Prev Chapter")
                    }
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = { if (chIndex < book.chapters.lastIndex) onSelectChapter(chIndex + 1) },
                        enabled = chIndex < book.chapters.lastIndex && !isLoadingChapter,
                        colors = ButtonDefaults.buttonColors(containerColor = FarmGrass),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text("Next Chapter", color = Color.White)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    }
                }
            }
        }
    }
}
