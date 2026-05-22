package com.example.ui.editor

import android.net.Uri
import android.os.Build
import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.MemeDraft
import com.example.data.MemePanel
import com.example.utils.ImageUtils
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    draftId: Int?,
    onNavigateBack: () -> Unit,
    viewModel: EditorViewModel = viewModel()
) {
    val draft by viewModel.draftState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // We just request them, PhotoPicker and MediaStore handle the rest anyway.
        // But doing so satisfies the user's explicit request.
    }

    LaunchedEffect(Unit) {
        val permissionsToRequest = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
        permissionLauncher.launch(permissionsToRequest.toTypedArray())
    }

    LaunchedEffect(draftId) {
        if (draftId != null) {
            viewModel.loadDraft(draftId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Meme") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.saveDraft {
                            Toast.makeText(context, "Draft Saved", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "Save Draft")
                    }
                    IconButton(onClick = {
                        coroutineScope.launch {
                            val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                            val uri = ImageUtils.saveBitmapToMediaStore(context, bitmap)
                            if (uri != null) {
                                Toast.makeText(context, "Meme Exported!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Export Failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }) {
                        Icon(Icons.Default.Check, contentDescription = "Export Meme")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Configuration Section
            Card(modifier = Modifier.padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = draft.title,
                        onValueChange = { viewModel.updateTitle(it) },
                        label = { Text("Meme Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Select Panels", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        (1..4).forEach { count ->
                            FilterChip(
                                selected = draft.panelCount == count,
                                onClick = { viewModel.updatePanelCount(count) },
                                label = { Text("$count") }
                            )
                        }
                    }
                }
            }

            // Live Preview Section
            Text(
                text = "Live Preview",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f) // Square aspect ratio for the final meme
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    .background(Color.White)
            ) {
                // The actual Meme that gets captured
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            graphicsLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(graphicsLayer)
                        }
                ) {
                    MemeCanvas(draft = draft)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Panels Editor Section
            Text(
                "Edit Panels",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            draft.panels.forEachIndexed { index, panel ->
                PanelEditorItem(
                    index = index,
                    panel = panel,
                    onTopTextChanged = { viewModel.updatePanelTextTop(panel.id, it) },
                    onBottomTextChanged = { viewModel.updatePanelTextBottom(panel.id, it) },
                    onImagePicked = { uri ->
                        coroutineScope.launch {
                            val path = ImageUtils.copyUriToLocalAndGetPath(context, uri)
                            viewModel.updatePanelImage(panel.id, path)
                        }
                    }
                )
            }

            // Watermark Section
            Card(modifier = Modifier.padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Watermark Settings", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = draft.watermarkEnabled,
                            onCheckedChange = { viewModel.setWatermark(it) }
                        )
                        Text("Enable Watermark")
                    }
                    if (draft.watermarkEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = draft.watermarkType == "TEXT",
                                onClick = { viewModel.setWatermarkType("TEXT") },
                                label = { Text("Text") }
                            )
                            FilterChip(
                                selected = draft.watermarkType == "IMAGE",
                                onClick = { viewModel.setWatermarkType("IMAGE") },
                                label = { Text("Image") }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        if (draft.watermarkType == "TEXT") {
                            OutlinedTextField(
                                value = draft.watermarkText,
                                onValueChange = { viewModel.setWatermarkText(it) },
                                label = { Text("Watermark Text") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            val logoLauncher = rememberLauncherForActivityResult(
                                contract = ActivityResultContracts.PickVisualMedia()
                            ) { uri: Uri? ->
                                uri?.let {
                                    coroutineScope.launch {
                                        val path = ImageUtils.copyUriToLocalAndGetPath(context, it)
                                        viewModel.setWatermarkImage(path)
                                    }
                                }
                            }
                            Button(onClick = { logoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                                Icon(Icons.Default.Image, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (draft.watermarkImagePath != null) "Change Logo" else "Add Logo")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            FilterChip(
                                selected = draft.watermarkPosition == "TL",
                                onClick = { viewModel.setWatermarkPosition("TL") },
                                label = { Text("Top L") }
                            )
                            FilterChip(
                                selected = draft.watermarkPosition == "C",
                                onClick = { viewModel.setWatermarkPosition("C") },
                                label = { Text("Center") }
                            )
                            FilterChip(
                                selected = draft.watermarkPosition == "BR",
                                onClick = { viewModel.setWatermarkPosition("BR") },
                                label = { Text("Bottom R") }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun PanelEditorItem(
    index: Int,
    panel: MemePanel,
    onTopTextChanged: (String) -> Unit,
    onBottomTextChanged: (String) -> Unit,
    onImagePicked: (Uri) -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> uri?.let { onImagePicked(it) } }

    Card(modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Panel ${index + 1}", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = panel.textTop,
                onValueChange = onTopTextChanged,
                label = { Text("Top Text") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = panel.textBottom,
                onValueChange = onBottomTextChanged,
                label = { Text("Bottom Text") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                Icon(Icons.Default.Image, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (panel.imagePath != null) "Change Image" else "Add Image")
            }
        }
    }
}
