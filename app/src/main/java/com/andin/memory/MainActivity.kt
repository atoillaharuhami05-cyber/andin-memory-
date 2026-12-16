import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.BasicTextField
package com.andin.memory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AndinMemoryApp()
        }
    }
}

@Composable
fun AndinMemoryApp() {
    var story by remember { mutableStateOf("") }
    var memories by remember { mutableStateOf(listOf<String>()) }

    val cream = Color(0xFFFFF8EF)
    val brown = Color(0xFF795548)

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(cream)
                .padding(20.dp)
        ) {
            Text(
                text = "Andin Memory",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = brown
            )

            Text(
                text = "Simpan setiap kenangan berharga ❤️",
                color = brown,
                modifier = Modifier.padding(top = 6.dp, bottom = 24.dp)
            )

            OutlinedTextField(
                value = story,
                onValueChange = { story = it },
                label = { Text("Tuliskan kenanganmu...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = {
                    if (story.isNotBlank()) {
                        memories = memories + story
                        story = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = brown
                )
            ) {
                Text("Simpan Kenangan")
            }

            Text(
                text = "Kenangan Saya",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = brown,
                modifier = Modifier.padding(top = 28.dp, bottom = 12.dp)
            )

            LazyColumn {
                items(memories.size) { index ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = memories[index],
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun AndinApp(context: Context) {
    val notes = remember {
        mutableStateListOf<Note>().apply {
            addAll(loadNotes(context))
        }
    }

    val photos = remember {
        mutableStateListOf<String>().apply {
            addAll(loadPhotos(context))
        }
    }

    var page by remember { mutableStateOf("Home") }
    var showEditor by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<Note?>(null) }
    var selectedPhoto by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val path = copyPhoto(context, uri)
            if (path != null) {
                photos.add(0, path)
                savePhotos(context, photos)
                Toast.makeText(
                    context,
                    "Foto berhasil ditambahkan ♡",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Rose,
            background = Pale,
            surface = Color.White,
            onBackground = Ink,
            onSurface = Ink
        )
    ) {
        Scaffold(
            containerColor = Pale,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(18.dp)
                ) {
                    Text(
                        "ANDIN MEMORY ♡",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Rose
                    )
                    Text(
                        "Our Little Memory ♡",
                        fontSize = 13.sp,
                        color = Muted
                    )
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color.White
                ) {
                    val menus = listOf(
                        "Home",
                        "Memories",
                        "Gallery",
                        "Favorites",
                        "Alarm"
                    )

                    val icons = listOf(
                        Icons.Default.Home,
                        Icons.Default.MenuBook,
                        Icons.Default.PhotoLibrary,
                        Icons.Default.Favorite,
                        Icons.Default.Alarm
                    )

                    menus.forEachIndexed { index, menu ->
                        NavigationBarItem(
                            selected = page == menu,
                            onClick = { page = menu },
                            icon = {
                                Icon(
                                    icons[index],
                                    contentDescription = menu
                                )
                            },
                            label = {
                                Text(menu, fontSize = 10.sp)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Rose,
                                indicatorColor = Pale,
                                selectedTextColor = Rose
                            )
                        )
                    }
                }
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (page) {
                    "Home" -> {
                        HomeScreen(
                            photos = photos,
                            notes = notes,
                            onGallery = { page = "Gallery" },
                            onMemories = { page = "Memories" },
                            onAddPhoto = {
                                photoPicker.launch("image/*")
                            }
                        )
                    }

                    "Memories" -> {
                        MemoriesScreen(
                            notes = notes,
                            onAdd = {
                                editingNote = null
                                showEditor = true
                            },
                            onEdit = { note ->
                                editingNote = note
                                showEditor = true
                            }
                        )
                    }

                    "Gallery" -> {
                        GalleryScreen(
                            photos = photos,
                            onAdd = {
                                photoPicker.launch("image/*")
                            },
                            onSelect = {
                                selectedPhoto = it
                            },
                            onDelete = { path ->
                                photos.remove(path)
                                File(path).delete()
                                savePhotos(context, photos)
                            }
                        )
                    }

                    "Favorites" -> {
                        MemoriesScreen(
                            notes = notes.filter { it.favorite },
                            onAdd = {
                                page = "Memories"
                                editingNote = null
                                showEditor = true
                            },
                            onEdit = { note ->
                                editingNote = note
                                showEditor = true
                            }
                        )
                    }

                    "Alarm" -> {
                        AlarmScreen()
                    }
                }
            }
        }
    }

    if (showEditor) {
        NoteEditor(
            existing = editingNote,
            onDismiss = {
                showEditor = false
            },
            onSave = { title, category, detail ->
                val old = editingNote

                val newNote = Note(
                    id = old?.id ?: System.currentTimeMillis(),
                    title = title,
                    category = category,
                    detail = detail,
                    updated = dateNow(),
                    favorite = old?.favorite ?: false
                )

                if (old != null) {
                    val index = notes.indexOfFirst {
                        it.id == old.id
                    }
                    if (index >= 0) notes[index] = newNote
                } else {
                    notes.add(0, newNote)
                }

                saveNotes(context, notes)
                showEditor = false
            }
        )
    }

    selectedPhoto?.let { path ->
        PhotoViewer(
            path = path,
            onDismiss = {
                selectedPhoto = null
            }
        )
    }
}

@Composable
fun HomeScreen(
    photos: List<String>,
    notes: List<Note>,
    onGallery: () -> Unit,
    onMemories: () -> Unit,
    onAddPhoto: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text(
            "Welcome to our little world ♡",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "A little place for our precious memories.",
            color = Muted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .background(
                    Color(0xFFFFDCE8),
                    RoundedCornerShape(22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("♡", fontSize = 38.sp, color = Rose)
                Text(
                    "ANDIN MEMORY",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
                Text(
                    "Our Little Memory ♡",
                    color = Muted
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Our Polaroid Memories ♡",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Ink
            )

            TextButton(onClick = onGallery) {
                Text("See all", color = Rose)
            }
        }

        if (photos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp)
                    .background(
                        Color.White,
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📷", fontSize = 30.sp)
                    Text(
                        "Belum ada foto kenangan",
                        color = Muted
                    )
                    TextButton(onClick = onAddPhoto) {
                        Text("+ Tambahkan foto", color = Rose)
                    }
                }
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(photos.take(10)) { path ->
                    PhotoCard(path)
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            "Little Memories ♡",
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = Ink
        )

        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(18.dp))
                .clickable(onClick = onMemories)
                .padding(18.dp)
        ) {
            Column {
                Text(
                    "${notes.size} Memories Saved ♡",
                    fontWeight = FontWeight.Bold,
                    color = Rose
                )
                Text(
                    "Every little moment is worth remembering.",
                    fontSize = 12.sp,
                    color = Muted
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onAddPhoto,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Rose
            ),
            shape = RoundedCornerShape(15.dp)
        ) {
            Icon(Icons.Default.AddPhotoAlternate, null)
            Spacer(Modifier.width(8.dp))
            Text("Add Our Photos ♡")
        }
    }
}

@Composable
fun PhotoCard(path: String) {
    val bitmap = remember(path) {
        BitmapFactory.decodeFile(path)?.asImageBitmap()
    }

    Column(
        modifier = Modifier
            .width(145.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Memory photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(Modifier.height(7.dp))

        Text(
            "Our Memory ♡",
            fontSize = 12.sp,
            color = Ink,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun MemoriesScreen(
    notes: List<Note>,
    onAdd: () -> Unit,
    onEdit: (Note) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Our Memories ♡",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )

            FilledIconButton(
                onClick = onAdd,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Rose
                )
            ) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }

        Spacer(Modifier.height(15.dp))

        if (notes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("♡", fontSize = 45.sp, color = Rose)
                    Text("Belum ada kenangan.", color = Muted)
                    TextButton(onClick = onAdd) {
                        Text("Buat kenangan pertama", color = Rose)
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notes, key = { it.id }) { note ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEdit(note) },
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(17.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween
                            ) {
                                Text(
                                    note.category,
                                    color = Rose,
                                    fontSize = 12.sp
                                )
                                if (note.favorite) {
                                    Icon(
                                        Icons.Default.Favorite,
                                        null,
                                        tint = Rose
                                    )
                                }
                            }

                            Spacer(Modifier.height(7.dp))

                            Text(
                                note.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = Ink
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                note.detail,
                                color = Muted,
                                fontSize = 13.sp,
                                maxLines = 3
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Updated: ${note.updated}",
                                fontSize = 10.sp,
                                color = Muted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteEditor(
    existing: Note?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember(existing) {
        mutableStateOf(existing?.title ?: "")
    }

    var category by remember(existing) {
        mutableStateOf(existing?.category ?: categories[0])
    }

    var detail by remember(existing) {
        mutableStateOf(existing?.detail ?: "")
    }

    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                if (existing == null)
                    "New Memory ♡"
                else
                    "Edit Memory ♡",
                color = Rose,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul kenangan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Box {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori") },
                        trailingIcon = {
                            IconButton(
                                onClick = { expanded = true }
                            ) {
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    null
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = true }
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {
                            expanded = false
                        }
                    ) {
                        categories.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    category = item
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = detail,
                    onValueChange = { detail = it },
                    label = { Text("Ceritakan kenanganmu...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(title, category, detail)
                }
            ) {
                Text("SAVE ♡", color = Rose)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Muted)
            }
        }
    )
}

@Composable
fun GalleryScreen(
    photos: List<String>,
    onAdd: () -> Unit,
    onSelect: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Our Gallery ♡",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )

            Button(
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Rose
                )
            ) {
                Icon(Icons.Default.AddPhotoAlternate, null)
                Spacer(Modifier.width(5.dp))
                Text("Add")
            }
        }

        Spacer(Modifier.height(15.dp))

        if (photos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.PhotoLibrary,
                        null,
                        tint = Rose,
                        modifier = Modifier.size(55.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Your gallery is still empty ♡", color = Muted)
                    TextButton(onClick = onAdd) {
                        Text("Choose photos", color = Rose)
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(photos) { path ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val bitmap = remember(path) {
                                BitmapFactory.decodeFile(path)
                                    ?.asImageBitmap()
                            }

                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = "Gallery photo",
                                    modifier = Modifier
                                        .size(85.dp)
                                        .clickable {
                                            onSelect(path)
                                        },
                                    contentScale = ContentScale.Crop
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "Our Little Memory ♡",
                                    fontWeight = FontWeight.Bold,
                                    color = Ink
                                )
                                Text(
                                    "Tap photo to view",
                                    color = Muted,
                                    fontSize = 11.sp
                                )
                            }

                            IconButton(
                                onClick = { onDelete(path) }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    null,
                                    tint = Rose
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhotoViewer(
    path: String,
    onDismiss: () -> Unit
) {
    val bitmap = remember(path) {
        BitmapFactory.decodeFile(path)?.asImageBitmap()
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color.White,
                    RoundedCornerShape(20.dp)
                )
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Our Memory ♡",
                    color = Rose,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, null)
                }
            }

            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Selected memory",
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 450.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(Modifier.height(10.dp))

            TextButton(onClick = onDismiss) {
                Text("Close ♡", color = Rose)
            }
        }
    }
}

@Composable
fun AlarmScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            "Memory Reminder ♡",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )

        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Alarm,
                    null,
                    tint = Rose,
                    modifier = Modifier.size(55.dp)
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "A little reminder for you ♡",
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Fitur pengaturan alarm akan kita aktifkan " +
                    "pada tahap berikutnya.",
                    color = Muted,
                    fontSize = 13.sp
                )
            }
        }
    }
}

