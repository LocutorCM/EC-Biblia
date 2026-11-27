package com.ecaudio.ecbiblia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF101914)
private val Panel = Color(0xFF1A2821)
private val Green = Color(0xFFB8D8A5)
private val Gold = Color(0xFFE5C58B)
private val Muted = Color(0xFFA9B8AE)

private data class BibleBook(val name: String, val testament: String, val chapters: Int)
private val books = listOf(
    BibleBook("Génesis","Antiguo Testamento",50), BibleBook("Éxodo","Antiguo Testamento",40),
    BibleBook("Levítico","Antiguo Testamento",27), BibleBook("Números","Antiguo Testamento",36),
    BibleBook("Deuteronomio","Antiguo Testamento",34), BibleBook("Josué","Antiguo Testamento",24),
    BibleBook("Jueces","Antiguo Testamento",21), BibleBook("Rut","Antiguo Testamento",4),
    BibleBook("1 Samuel","Antiguo Testamento",31), BibleBook("2 Samuel","Antiguo Testamento",24),
    BibleBook("1 Reyes","Antiguo Testamento",22), BibleBook("2 Reyes","Antiguo Testamento",25),
    BibleBook("1 Crónicas","Antiguo Testamento",29), BibleBook("2 Crónicas","Antiguo Testamento",36),
    BibleBook("Esdras","Antiguo Testamento",10), BibleBook("Nehemías","Antiguo Testamento",13),
    BibleBook("Ester","Antiguo Testamento",10), BibleBook("Job","Antiguo Testamento",42),
    BibleBook("Salmos","Antiguo Testamento",150), BibleBook("Proverbios","Antiguo Testamento",31),
    BibleBook("Eclesiastés","Antiguo Testamento",12), BibleBook("Cantares","Antiguo Testamento",8),
    BibleBook("Isaías","Antiguo Testamento",66), BibleBook("Jeremías","Antiguo Testamento",52),
    BibleBook("Lamentaciones","Antiguo Testamento",5), BibleBook("Ezequiel","Antiguo Testamento",48),
    BibleBook("Daniel","Antiguo Testamento",12), BibleBook("Oseas","Antiguo Testamento",14),
    BibleBook("Joel","Antiguo Testamento",3), BibleBook("Amós","Antiguo Testamento",9),
    BibleBook("Abdías","Antiguo Testamento",1), BibleBook("Jonás","Antiguo Testamento",4),
    BibleBook("Miqueas","Antiguo Testamento",7), BibleBook("Nahúm","Antiguo Testamento",3),
    BibleBook("Habacuc","Antiguo Testamento",3), BibleBook("Sofonías","Antiguo Testamento",3),
    BibleBook("Hageo","Antiguo Testamento",2), BibleBook("Zacarías","Antiguo Testamento",14),
    BibleBook("Malaquías","Antiguo Testamento",4),
    BibleBook("Mateo","Nuevo Testamento",28), BibleBook("Marcos","Nuevo Testamento",16),
    BibleBook("Lucas","Nuevo Testamento",24), BibleBook("Juan","Nuevo Testamento",21),
    BibleBook("Hechos","Nuevo Testamento",28), BibleBook("Romanos","Nuevo Testamento",16),
    BibleBook("1 Corintios","Nuevo Testamento",16), BibleBook("2 Corintios","Nuevo Testamento",13),
    BibleBook("Gálatas","Nuevo Testamento",6), BibleBook("Efesios","Nuevo Testamento",6),
    BibleBook("Filipenses","Nuevo Testamento",4), BibleBook("Colosenses","Nuevo Testamento",4),
    BibleBook("1 Tesalonicenses","Nuevo Testamento",5), BibleBook("2 Tesalonicenses","Nuevo Testamento",3),
    BibleBook("1 Timoteo","Nuevo Testamento",6), BibleBook("2 Timoteo","Nuevo Testamento",4),
    BibleBook("Tito","Nuevo Testamento",3), BibleBook("Filemón","Nuevo Testamento",1),
    BibleBook("Hebreos","Nuevo Testamento",13), BibleBook("Santiago","Nuevo Testamento",5),
    BibleBook("1 Pedro","Nuevo Testamento",5), BibleBook("2 Pedro","Nuevo Testamento",3),
    BibleBook("1 Juan","Nuevo Testamento",5), BibleBook("2 Juan","Nuevo Testamento",1),
    BibleBook("3 Juan","Nuevo Testamento",1), BibleBook("Judas","Nuevo Testamento",1),
    BibleBook("Apocalipsis","Nuevo Testamento",22)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("ec_biblia", MODE_PRIVATE)
        setContent {
            var version by remember { mutableStateOf(prefs.getString("version", "RVR1960") ?: "RVR1960") }
            var selectedBook by remember { mutableStateOf<BibleBook?>(null) }
            var selectedChapter by remember { mutableIntStateOf(1) }
            var tab by remember { mutableStateOf("Inicio") }
            var query by remember { mutableStateOf("") }
            var favorites by remember { mutableStateOf(prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet()) }
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Green, secondary = Gold, background = Ink, surface = Panel,
                onPrimary = Ink, onSecondary = Ink, onBackground = Color(0xFFF1F4EF),
                onSurface = Color(0xFFF1F4EF)
            )) {
                Surface(Modifier.fillMaxSize(), color = Ink) {
                    if (selectedBook != null) {
                        ReaderScreen(
                            book = selectedBook!!, chapter = selectedChapter, version = version,
                            onBack = { selectedBook = null },
                            onChapter = { selectedChapter = it },
                            isFavorite = favorites.contains("${selectedBook!!.name} ${selectedChapter}"),
                            onFavorite = {
                                val key = "${selectedBook!!.name} ${selectedChapter}"
                                favorites = if (favorites.contains(key)) favorites - key else favorites + key
                                prefs.edit().putStringSet("favorites", favorites).apply()
                            }
                        )
                    } else {
                        HomeScreen(
                            tab = tab, onTab = { tab = it }, query = query, onQuery = { query = it },
                            version = version, onVersion = {
                                version = it
                                prefs.edit().putString("version", it).apply()
                            },
                            favorites = favorites,
                            onOpen = { book, chapter -> selectedBook = book; selectedChapter = chapter }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    tab: String, onTab: (String) -> Unit, query: String, onQuery: (String) -> Unit,
    version: String, onVersion: (String) -> Unit, favorites: Set<String>,
    onOpen: (BibleBook, Int) -> Unit
) {
    val filtered = remember(query) {
        if (query.isBlank()) books else books.filter { it.name.contains(query.trim(), true) || it.testament.contains(query.trim(), true) }
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("EC BIBLIA", color = Green, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text("Tu momento con la Palabra", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            }
            Surface(color = Panel, shape = RoundedCornerShape(50.dp)) {
                Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("RVR1960", "NVI").forEach { item ->
                        Surface(
                            color = if (version == item) Green else Color.Transparent,
                            shape = RoundedCornerShape(40.dp),
                            modifier = Modifier.clickable { onVersion(item) }
                        ) {
                            Text(item, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                color = if (version == item) Ink else Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        if (tab == "Inicio") {
            Column(Modifier.weight(1f).padding(horizontal = 20.dp)) {
                Surface(color = Panel, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("BIENVENIDO", color = Gold, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Text("“Lámpara es a mis pies tu palabra, y lumbrera a mi camino.”",
                            color = Color.White, fontSize = 20.sp, lineHeight = 29.sp, fontWeight = FontWeight.Medium)
                        Text("SALMOS 119:105", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 14.dp))
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("Explora la Biblia", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Text("66 libros · 2 testamentos", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
                OutlinedTextField(
                    value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Buscar libro o referencia…", color = Muted) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Green) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { onQuery("") }) { Icon(Icons.Default.Close, null) } },
                    singleLine = true, shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Green, unfocusedBorderColor = Color(0xFF405047),
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        cursorColor = Green
                    )
                )
                Spacer(Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                    val old = filtered.filter { it.testament == "Antiguo Testamento" }
                    val new = filtered.filter { it.testament == "Nuevo Testamento" }
                    if (old.isNotEmpty()) {
                        item { SectionLabel("ANTIGUO TESTAMENTO", "39 libros") }
                        items(old) { book -> BookRow(book) { onOpen(book, 1) } }
                    }
                    if (new.isNotEmpty()) {
                        item { SectionLabel("NUEVO TESTAMENTO", "27 libros") }
                        items(new) { book -> BookRow(book) { onOpen(book, 1) } }
                    }
                    if (filtered.isEmpty()) item { Text("No encontramos ese libro. Prueba con otro nombre.", color = Muted, modifier = Modifier.padding(16.dp)) }
                }
            }
        } else if (tab == "Favoritos") {
            Column(Modifier.weight(1f).padding(horizontal = 20.dp)) {
                Text("Tus favoritos", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Pasajes guardados para volver a ellos", color = Muted, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
                if (favorites.isEmpty()) Text("Aún no tienes capítulos guardados. Abre un capítulo y toca el marcador ☆.", color = Muted)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(favorites.toList().sorted()) { item ->
                        val bookName = item.substringBeforeLast(" ")
                        val chapter = item.substringAfterLast(" ").toIntOrNull() ?: 1
                        val book = books.firstOrNull { it.name == bookName }
                        if (book != null) BookRow(book, "Capítulo $chapter") { onOpen(book, chapter) }
                    }
                }
            }
        } else {
            Column(Modifier.weight(1f).padding(20.dp)) {
                Text("Buscar un pasaje", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Escribe el nombre de un libro arriba para encontrarlo rápidamente.", color = Muted, modifier = Modifier.padding(top = 8.dp))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Ej. Juan, Romanos, Salmos…") }, singleLine = true)
                filtered.take(8).forEach { book -> BookRow(book) { onOpen(book, 1) } }
            }
        }
        NavigationBar(containerColor = Panel, contentColor = Green) {
            listOf("Inicio" to Icons.Default.Home, "Buscar" to Icons.Default.Search, "Favoritos" to Icons.Default.Bookmark).forEach { (label, icon) ->
                NavigationBarItem(selected = tab == label, onClick = { onTab(label) },
                    icon = { Icon(icon, contentDescription = label) }, label = { Text(label) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Ink, indicatorColor = Green,
                        selectedTextColor = Green, unselectedTextColor = Muted, unselectedIconColor = Muted))
            }
        }
    }
}

@Composable
private fun SectionLabel(title: String, count: String) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Spacer(Modifier.weight(1f))
        Text(count, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun BookRow(book: BibleBook, subtitle: String? = null, onClick: () -> Unit) {
    Surface(color = Panel, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(horizontal = 15.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(0xFF2B4034), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(38.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(book.name.take(1).uppercase(), color = Green, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(book.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(subtitle ?: "${book.chapters} capítulos", color = Muted, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
    }
}

@Composable
private fun ReaderScreen(
    book: BibleBook, chapter: Int, version: String, onBack: () -> Unit,
    onChapter: (Int) -> Unit, isFavorite: Boolean, onFavorite: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text(book.name, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("$version · Capítulo $chapter", color = Muted, fontSize = 12.sp)
            }
            IconButton(onClick = onFavorite) {
                Icon(if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    "Guardar favorito", tint = if (isFavorite) Gold else Green)
            }
        }
        HorizontalDivider(color = Color(0xFF34443A))
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("CAPÍTULO", color = Muted, fontSize = 11.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { if (chapter > 1) onChapter(chapter - 1) }, enabled = chapter > 1) {
                Icon(Icons.Default.ChevronLeft, "Anterior", tint = Green)
            }
            Surface(color = Panel, shape = RoundedCornerShape(12.dp)) {
                Text("$chapter / ${book.chapters}", color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp), fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = { if (chapter < book.chapters) onChapter(chapter + 1) }, enabled = chapter < book.chapters) {
                Icon(Icons.Default.ChevronRight, "Siguiente", tint = Green)
            }
        }
        Column(Modifier.weight(1f).padding(horizontal = 22.dp)) {
            Text(book.name.uppercase(), color = Gold, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Text("Capítulo $chapter", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp, bottom = 20.dp))
            Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Icon(Icons.Default.MenuBook, null, tint = Green, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Tu lectura está preparada", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "La estructura de lectura de $version ya está lista. Para mostrar el texto íntegro de esta traducción necesitamos conectar una fuente autorizada o incorporar el archivo de texto con licencia.",
                        color = Muted, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("LECTURA", color = Gold, fontSize = 10.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
            Text("Cuando se conecte el texto autorizado, aquí aparecerán los versículos con tamaño de letra ajustable, selección y marcadores.", color = Muted, fontSize = 13.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 8.dp))
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { if (chapter > 1) onChapter(chapter - 1) }, enabled = chapter > 1) { Text("Anterior") }
            Text("EC BIBLIA", color = Green, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Button(onClick = { if (chapter < book.chapters) onChapter(chapter + 1) }, enabled = chapter < book.chapters) { Text("Siguiente") }
        }
    }
}
