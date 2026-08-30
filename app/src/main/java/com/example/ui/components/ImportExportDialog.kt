package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CsvHelper
import com.example.data.CsvParseResult
import com.example.data.MediaType
import com.example.ui.theme.*
import com.example.viewmodel.MediaViewModel
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportExportDialog(
    viewModel: MediaViewModel,
    initialTargetCategory: MediaType? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val allMedia by viewModel.allMedia.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(if (initialTargetCategory != null) 1 else 0) } // 0 = Export Whole Library, 1 = Import by Category
    var selectedImportCategory by remember { mutableStateOf<MediaType?>(initialTargetCategory) }
    var importCsvText by remember { mutableStateOf("") }
    var showExportPreview by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }
    var lastImportResult by remember { mutableStateOf<CsvParseResult?>(null) }
    var importStatusMessage by remember { mutableStateOf<String?>(null) }

    // Exported full library CSV string
    val fullExportCsv = remember(allMedia) {
        CsvHelper.exportToCsv(allMedia)
    }

    // Live preview of parsed items from import text
    val liveParsedResult = remember(importCsvText, selectedImportCategory) {
        if (importCsvText.isNotBlank()) {
            CsvHelper.parseCsv(importCsvText, selectedImportCategory)
        } else {
            null
        }
    }

    // File saver launcher for Export Whole Library (.csv)
    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(fullExportCsv.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(context, "Full library exported (${allMedia.size} items) to CSV!", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to save CSV: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // File picker launcher for Import by Category (.csv)
    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))
                    val content = reader.readText()
                    importCsvText = content
                    lastImportResult = null
                    importStatusMessage = "Loaded CSV file successfully! Check preview below."
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to read file: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PurplePrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = null,
                                tint = PurplePrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "CSV Data Hub",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Export whole library or import categories",
                                fontSize = 12.sp,
                                color = OnDarkTextMuted
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkBackground)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = OnDarkTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tab Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkBackground)
                        .padding(4.dp)
                ) {
                    TabButton(
                        title = "Export Whole Library",
                        icon = Icons.Default.FileDownload,
                        selected = selectedTab == 0,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 0 }
                    )

                    TabButton(
                        title = "Import by Category",
                        icon = Icons.Default.FileUpload,
                        selected = selectedTab == 1,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 1 }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tab Content
                Box(modifier = Modifier.weight(1f)) {
                    if (selectedTab == 0) {
                        // TAB 0: EXPORT WHOLE LIBRARY
                        ExportWholeLibraryTab(
                            allMediaCount = allMedia.size,
                            allMedia = allMedia,
                            fullExportCsv = fullExportCsv,
                            showExportPreview = showExportPreview,
                            onTogglePreview = { showExportPreview = !showExportPreview },
                            onSaveToFile = {
                                exportFileLauncher.launch("media_vault_all_library_${System.currentTimeMillis()}.csv")
                            },
                            onShareCsv = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, fullExportCsv)
                                    putExtra(Intent.EXTRA_TITLE, "Media Vault Backup (${allMedia.size} items).csv")
                                    type = "text/csv"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Export Full Library CSV")
                                context.startActivity(shareIntent)
                            },
                            onCopyToClipboard = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Media Vault CSV", fullExportCsv)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Full Library CSV copied to clipboard (${allMedia.size} items)!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        // TAB 1: IMPORT BY CATEGORY
                        ImportByCategoryTab(
                            selectedCategory = selectedImportCategory,
                            onSelectCategory = { selectedImportCategory = it },
                            csvText = importCsvText,
                            onCsvTextChange = {
                                importCsvText = it
                                lastImportResult = null
                                importStatusMessage = null
                            },
                            liveParsedResult = liveParsedResult,
                            lastImportResult = lastImportResult,
                            statusMessage = importStatusMessage,
                            isImporting = isImporting,
                            onSelectFile = {
                                importFileLauncher.launch("text/*")
                            },
                            onLoadSample = {
                                val sample = CsvHelper.getSampleCsvForCategory(selectedImportCategory)
                                importCsvText = sample
                                lastImportResult = null
                                importStatusMessage = "Loaded sample CSV format for ${selectedImportCategory?.displayName ?: "All Categories"}"
                            },
                            onClearText = {
                                importCsvText = ""
                                lastImportResult = null
                                importStatusMessage = null
                            },
                            onPerformImport = {
                                if (importCsvText.isBlank()) {
                                    Toast.makeText(context, "Please provide CSV data first", Toast.LENGTH_SHORT).show()
                                    return@ImportByCategoryTab
                                }
                                isImporting = true
                                coroutineScope.launch {
                                    val result = viewModel.importCsvContent(importCsvText, selectedImportCategory)
                                    lastImportResult = result
                                    isImporting = false
                                    if (result.successCount > 0) {
                                        Toast.makeText(
                                            context,
                                            "Imported ${result.successCount} items successfully!",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        importStatusMessage = "Success! Imported ${result.successCount} items into library."
                                    } else {
                                        importStatusMessage = result.errorMessage ?: "Failed to parse items."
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

@Composable
private fun TabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) PurplePrimary else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.Black else OnDarkTextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.Black else OnDarkTextSecondary
            )
        }
    }
}

@Composable
private fun ExportWholeLibraryTab(
    allMediaCount: Int,
    allMedia: List<com.example.data.MediaItem>,
    fullExportCsv: String,
    showExportPreview: Boolean,
    onTogglePreview: () -> Unit,
    onSaveToFile: () -> Unit,
    onShareCsv: () -> Unit,
    onCopyToClipboard: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        // Overview Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkBackground),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ENTIRE LIBRARY BACKUP",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PurplePrimary,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "$allMediaCount items total",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF10B981).copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Single CSV",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Breakdown per category
                Text(
                    text = "Includes all categories:",
                    fontSize = 11.sp,
                    color = OnDarkTextMuted
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MediaType.entries.forEach { type ->
                        val count = allMedia.count { it.category == type }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(type.color.copy(alpha = 0.15f))
                                .border(1.dp, type.color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${type.displayName}: $count",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = type.color
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main Action: Save to File
        Button(
            onClick = onSaveToFile,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FileDownload,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Export & Save CSV File (.csv)",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Secondary Export Actions: Share & Copy
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onShareCsv,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkBackground),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    tint = VioletSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share CSV", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = onCopyToClipboard,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkBackground),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    tint = PurplePrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy CSV", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Preview Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onTogglePreview() }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = OnDarkTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (showExportPreview) "Hide CSV Raw Output" else "Preview Raw CSV Output",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = OnDarkTextSecondary
                )
            }
            Icon(
                imageVector = if (showExportPreview) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = OnDarkTextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }

        AnimatedVisibility(visible = showExportPreview) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F0B18))
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = fullExportCsv.take(2000) + if (fullExportCsv.length > 2000) "\n... [${fullExportCsv.length - 2000} more characters]" else "",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = OnDarkTextSecondary,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImportByCategoryTab(
    selectedCategory: MediaType?,
    onSelectCategory: (MediaType?) -> Unit,
    csvText: String,
    onCsvTextChange: (String) -> Unit,
    liveParsedResult: CsvParseResult?,
    lastImportResult: CsvParseResult?,
    statusMessage: String?,
    isImporting: Boolean,
    onSelectFile: () -> Unit,
    onLoadSample: () -> Unit,
    onClearText: () -> Unit,
    onPerformImport: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        // Step 1: Category Selector
        Text(
            text = "1. CHOOSE TARGET CATEGORY",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PurplePrimary,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // "Auto / All" chip
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onSelectCategory(null) },
                label = { Text("Auto / All", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PurplePrimary,
                    selectedLabelColor = Color.Black,
                    containerColor = DarkBackground,
                    labelColor = OnDarkTextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    borderColor = if (selectedCategory == null) PurplePrimary else DarkCardBorder,
                    enabled = true,
                    selected = selectedCategory == null
                )
            )

            MediaType.entries.forEach { type ->
                val isSelected = selectedCategory == type
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCategory(type) },
                    label = { Text(type.displayName, fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = type.getIcon(),
                            contentDescription = null,
                            tint = if (isSelected) Color.Black else type.color,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = type.color,
                        selectedLabelColor = Color.Black,
                        containerColor = DarkBackground,
                        labelColor = OnDarkTextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = if (isSelected) type.color else DarkCardBorder,
                        enabled = true,
                        selected = isSelected
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Step 2: Supply CSV Source
        Text(
            text = "2. SUPPLY CSV DATA",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PurplePrimary,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onSelectFile,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkBackground),
                border = androidx.compose.foundation.BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.FileUpload,
                    contentDescription = null,
                    tint = PurplePrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Pick .CSV File",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            OutlinedButton(
                onClick = onLoadSample,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkBackground),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoFixHigh,
                    contentDescription = null,
                    tint = VioletSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Load Sample",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            if (csvText.isNotBlank()) {
                IconButton(
                    onClick = onClearText,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkBackground)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = OnDarkTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // CSV Text Input Area
        OutlinedTextField(
            value = csvText,
            onValueChange = onCsvTextChange,
            placeholder = {
                Text(
                    text = "Paste ${selectedCategory?.displayName ?: "any category"} CSV here (e.g. title,creator,status,rating,progress...)",
                    fontSize = 11.sp,
                    color = OnDarkTextMuted,
                    fontFamily = FontFamily.Monospace
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            shape = RoundedCornerShape(12.dp),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = Color.White,
                lineHeight = 15.sp
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkBackground,
                unfocusedContainerColor = DarkBackground,
                focusedBorderColor = PurplePrimary,
                unfocusedBorderColor = DarkCardBorder
            )
        )

        // Live Parsing Feedback Card
        if (liveParsedResult != null && liveParsedResult.items.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkBackground),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Detected ${liveParsedResult.successCount} valid item(s)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF10B981)
                            )
                        }

                        if (liveParsedResult.skippedCount > 0) {
                            Text(
                                text = "${liveParsedResult.skippedCount} skipped",
                                fontSize = 11.sp,
                                color = OnDarkTextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Sample titles preview
                    val previewTitles = liveParsedResult.items.take(3).joinToString(", ") { "• ${it.title}" }
                    Text(
                        text = previewTitles + if (liveParsedResult.items.size > 3) " ... and ${liveParsedResult.items.size - 3} more" else "",
                        fontSize = 11.sp,
                        color = OnDarkTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Status Message / Error
        if (statusMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(PurplePrimary.copy(alpha = 0.1f))
                    .border(1.dp, PurplePrimary.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = statusMessage,
                    fontSize = 12.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 3: Perform Import Action
        Button(
            onClick = onPerformImport,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
            enabled = !isImporting && csvText.isNotBlank(),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            if (isImporting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.Black,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Importing Media...", color = Color.Black, fontWeight = FontWeight.Bold)
            } else {
                Icon(
                    imageVector = Icons.Default.FileUpload,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                val targetCount = liveParsedResult?.successCount ?: 0
                val targetLabel = if (targetCount > 0) "Import $targetCount Items" else "Import to ${selectedCategory?.displayName ?: "Library"}"
                Text(
                    text = targetLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }
        }
    }
}
