
package com.example.studymate.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studymate.data.MaterialDao
import com.example.studymate.data.MaterialEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun MaterialsScreen(
    materialDao: MaterialDao
) {
    val purple = Color(0xFF6323A5)

    var searchText by remember { mutableStateOf("") }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showPhotoOptions by remember {
        mutableStateOf(false)
    }

    var cameraUri by rememberSaveable {
        mutableStateOf<Uri?>(null)
    }
    // Read saved materials from Room
    val materials by materialDao.getAllMaterials()
        .collectAsState(initial = emptyList())

    val filteredMaterials = materials.filter { material ->
        material.fileName.contains(
            searchText,
            ignoreCase = true
        )
    }

    // Save selected file into app storage and Room
    fun saveMaterial(uri: Uri) {

        scope.launch {
            try {

                val material = withContext(Dispatchers.IO) {

                    val cursor = context.contentResolver.query(
                        uri,
                        null,
                        null,
                        null,
                        null
                    )

                    var fileName = "Uploaded File"

                    cursor?.use {
                        if (it.moveToFirst()) {
                            val nameIndex =
                                it.getColumnIndex(OpenableColumns.DISPLAY_NAME)

                            if (nameIndex >= 0) {
                                fileName = it.getString(nameIndex)
                            }
                        }
                    }

                    val mimeType =
                        context.contentResolver.getType(uri) ?: "Unknown"

                    val folder = File(context.filesDir, "materials")
                    folder.mkdirs()

                    val safeName = File(fileName).name
                    val savedFile = File(
                        folder,
                        "${System.currentTimeMillis()}_$safeName"
                    )

                    context.contentResolver.openInputStream(uri).use { input ->
                        requireNotNull(input) {
                            "Unable to open selected file"
                        }

                        savedFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }

                    MaterialEntity(
                        fileName = fileName,
                        fileType = mimeType,
                        filePath = savedFile.absolutePath
                    )
                }

                materialDao.insertMaterial(material)

                Toast.makeText(
                    context,
                    "Material saved successfully!",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {

                Toast.makeText(
                    context,
                    "Upload failed: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Document picker
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            saveMaterial(uri)
        }
    }

    // Gallery photo picker
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            saveMaterial(uri)
        }
    }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->

        if (success) {
            cameraUri?.let { uri ->
                saveMaterial(uri)
            }
        } else {
            Toast.makeText(
                context,
                "Photo capture cancelled",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Open phone camera
    fun openCamera() {
        try {
            val cameraFolder = File(
                context.cacheDir,
                "camera"
            )

            cameraFolder.mkdirs()

            val photoFile = File.createTempFile(
                "StudyMate_",
                ".jpg",
                cameraFolder
            )

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )

            cameraUri = uri

            cameraLauncher.launch(uri)

        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Unable to open camera",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    // Camera and Gallery selection dialog
    if (showPhotoOptions) {
        AlertDialog(
            onDismissRequest = {
                showPhotoOptions = false
            },

            title = {
                Text("Select Photo Source")
            },

            text = {
                Column {
                    TextButton(
                        onClick = {
                            showPhotoOptions = false
                            openCamera()
                        }
                    ) {
                        Text(
                            "Take Photo",
                            color = purple
                        )
                    }

                    TextButton(
                        onClick = {
                            showPhotoOptions = false
                            photoPicker.launch("image/*")
                        }
                    ) {
                        Text(
                            "Choose from Gallery",
                            color = purple
                        )
                    }
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showPhotoOptions = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F7FC))
            .verticalScroll(rememberScrollState())
    ) {

        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(purple),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Materials",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 24.dp)
            )
        }

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = "Manage your study materials.",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Search bar
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Search materials...")
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Upload buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Button(
                    onClick = {
                        filePicker.launch(arrayOf("*/*"))
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = purple
                    )
                ) {
                    Text("Upload File", fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        showPhotoOptions = true
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = purple
                    )
                ) {
                    Text("Upload Photo", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "All Files",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF19152A)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Display materials saved in Room
            if (filteredMaterials.isEmpty()) {

                Text(
                    text = if (searchText.isBlank()) {
                        "No materials uploaded yet."
                    } else {
                        "No matching materials found."
                    },
                    color = Color.Gray,
                    fontSize = 14.sp
                )

            } else {

                filteredMaterials.forEach { material ->

                    MaterialFileCard(
                        fileName = material.fileName,
                        fileType = material.fileType,
                        fileSize = "Saved successfully",

                        onDelete = {
                            scope.launch {
                                try {
                                    withContext(Dispatchers.IO) {
                                        val file = File(material.filePath)

                                        if (file.exists() && !file.delete()) {
                                            error("Unable to delete file")
                                        }
                                    }

                                    materialDao.deleteMaterial(material)

                                    Toast.makeText(
                                        context,
                                        "Material deleted",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Delete failed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MaterialFileCard(
    fileName: String,
    fileType: String,
    fileSize: String,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Color(0xFFF1E7FA),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "File",
                    tint = Color(0xFF6323A5),
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = fileName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF19152A)
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "$fileType • $fileSize",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            TextButton(
                onClick = onDelete
            ) {
                Text(
                    text = "Delete",
                    color = Color.Red,
                    fontSize = 12.sp
                )
            }
        }
    }
}
