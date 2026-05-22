package com.example.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MemeDraft
import com.example.data.MemePanel
import java.io.File

@Composable
fun MemeCanvas(draft: MemeDraft) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        val panels = draft.panels
        when (draft.panelCount) {
            1 -> {
                if (panels.isNotEmpty()) {
                    MemePanelContent(panel = panels[0], modifier = Modifier.fillMaxSize())
                }
            }
            2 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (panels.isNotEmpty()) MemePanelContent(panels[0], Modifier.weight(1f))
                    if (panels.size > 1) MemePanelContent(panels[1], Modifier.weight(1f))
                }
            }
            3 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (panels.isNotEmpty()) MemePanelContent(panels[0], Modifier.weight(1f))
                    if (panels.size > 1) MemePanelContent(panels[1], Modifier.weight(1f))
                    if (panels.size > 2) MemePanelContent(panels[2], Modifier.weight(1f))
                }
            }
            4 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.weight(1f)) {
                        if (panels.isNotEmpty()) MemePanelContent(panels[0], Modifier.weight(1f))
                        if (panels.size > 1) MemePanelContent(panels[1], Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.weight(1f)) {
                        if (panels.size > 2) MemePanelContent(panels[2], Modifier.weight(1f))
                        if (panels.size > 3) MemePanelContent(panels[3], Modifier.weight(1f))
                    }
                }
            }
        }

        if (draft.watermarkEnabled) {
            val align = when (draft.watermarkPosition) {
                "TL" -> Alignment.TopStart
                "C" -> Alignment.Center
                "BR" -> Alignment.BottomEnd
                else -> Alignment.BottomEnd
            }
            if (draft.watermarkType == "TEXT") {
                Text(
                    text = draft.watermarkText,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(align)
                        .background(Color.Black.copy(alpha = 0.3f))
                        .padding(4.dp)
                )
            } else if (draft.watermarkType == "IMAGE" && draft.watermarkImagePath != null) {
                AsyncImage(
                    model = File(draft.watermarkImagePath),
                    contentDescription = "Watermark",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(align)
                        .padding(8.dp)
                        .size(48.dp)
                )
            }
        }
    }
}

@Composable
fun MemePanelContent(panel: MemePanel, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(2.dp)
    ) {
        if (panel.imagePath != null) {
            AsyncImage(
                model = File(panel.imagePath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = panel.textTop.uppercase(),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                style = androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black,
                        blurRadius = 8f
                    )
                )
            )
            
            Text(
                text = panel.textBottom.uppercase(),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                style = androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black,
                        blurRadius = 8f
                    )
                )
            )
        }
    }
}
