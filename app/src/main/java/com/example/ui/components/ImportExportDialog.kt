package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CsvHelper
import com.example.data.CsvImportResult
import com.example.data.CsvParseResult
import com.example.data.MediaType
import com.example.ui.theme.*
import com.example.viewmodel.MediaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportExportDialog(
    viewModel: MediaViewModel,
    initialTargetCategory: MediaType? = null,
    initialTab: Int = if (initialTargetCategory != null) 1 else 0,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val allMedia by viewModel.allMedia.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(initialTab) } // 0 = Export, 1 = Import
    var selectedImportCategory by remember { mutableStateOf<MediaType?>(initialTargetCategory) }
    var selectedExportCategory by remember { mutableStateOf<MediaType?>(initialTargetCategory) }
    var importCsvText by remember { mutableStateOf("") }
    var isImporting by remember { mutableStateOf(false) }
    var isBatchExporting by remember { mutableStateOf(false) }
    var lastImportResult by remember { mutableStateOf<CsvImportResult?>(null) }
    var importStatusMessage by remember { mutableStateOf<String?>(null) }
    var exportStatusMessage by remember { mutableStateOf<String?>(null) }

    val categoryCounts = remember(allMedia) {
        allMedia.groupingBy { it.category }.eachCount()
    }

    val exportMedia = remember(allMedia, selectedExportCategory) {
        if (selectedExportCategory == null) allMedia
        else allMedia.filter { it.category == selectedExportCategory }
    }

    val exportCsv = remember(exportMedia) {
        CsvHelper.exportToCsv(exportMedia)
    }

    val liveParsedResult = remember(importCsvText, selectedImportCategory) {
        if (importCsvText.isNotBlank()) {
            CsvHelper.parseCsv(importCsvText, selectedImportCategory)
        } else {
            null
        }
    }

    val liveUpsertPreview = remember(liveParsedResult, allMedia) {
        val items = liveParsedResult?.items.orEmpty()
        if (items.isNotEmpty()) {
            viewModel.previewImportCounts(items)
        } else {
            0 to 0
        }
    }

    // Single CSV file saver launcher
    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            val payload = exportCsv
            val count = exportMedia.size
            val label = selectedExportCategory?.displayName ?: "Full library"
            coroutineScope.launch {
                val writeResult = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                            outputStream.write(payload.toByteArray(Charsets.UTF_8))
                        } ?: error("Unable to open output stream")
                    }
                }
                writeResult.onSuccess {
                    exportStatusMessage = "$label exported ($count items) to .csv file."
                    Toast.makeText(context, "$label exported ($count items) to CSV!", Toast.LENGTH_LONG).show()
                }.onFailure { e ->
                    exportStatusMessage = "Failed to save CSV: ${e.localizedMessage}"
                    Toast.makeText(context, "Failed to save CSV: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Batch folder picker launcher: writes one .csv file per non-empty category
    val batchExportFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri: Uri? ->
        if (treeUri != null) {
            val perCategoryPayloads = viewModel.exportCategoriesSeparately()
            if (perCategoryPayloads.isEmpty()) {
                exportStatusMessage = "Library is empty — nothing to export."
                return@rememberLauncherForActivityResult
            }
            isBatchExporting = true
            coroutineScope.launch {
                val summary = withContext(Dispatchers.IO) {
                    runCatching {
                        val docId = DocumentsContract.getTreeDocumentId(treeUri)
                        val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        var filesWritten = 0
                        var itemsWritten = 0

                        for ((category, csvPayload) in perCategoryPayloads) {
                            val fileName = "media_tracker_${category.name.lowercase()}.csv"
                            val fileUri = DocumentsContract.createDocument(
                                context.contentResolver,
                                parentDocUri,
                                "text/csv",
                                fileName
                            )
                            if (fileUri != null) {
                                context.contentResolver.openOutputStream(fileUri)?.use { out ->
                                    out.write(csvPayload.toByteArray(Charsets.UTF_8))
                                }
                                filesWritten++
                                itemsWritten += categoryCounts[category] ?: 0
                            }
                        }
                        filesWritten to itemsWritten
                    }
                }
                isBatchExporting = false
                summary.onSuccess { (filesWritten, itemsWritten) ->
                    exportStatusMessage = "Exported $filesWritten category .csv files ($itemsWritten total items) to selected folder."
                    Toast.makeText(
                        context,
                        "Saved $filesWritten category CSV files!",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { e ->
                    exportStatusMessage = "Batch export failed: ${e.localizedMessage}"
                    Toast.makeText(context, "Batch export failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // CSV file picker launcher (supports standard & generic spreadsheet MIME types)
    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val readResult = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { inputStream ->
                            BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).readText()
                        } ?: error("Unable to open selected file")
                    }
                }
                readResult.onSuccess { content ->
                    importCsvText = content
                    lastImportResult = null
                    importStatusMessage = "Loaded CSV file. Review detected items below and tap Import."
                }.onFailure { e ->
                    Toast.makeText(context, "Failed to read file: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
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
                .fillMaxHeight(0.9f)
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, DarkCardBorder)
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
                                text = "Import / Export CSV",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnDarkTextPrimary
                            )
                            Text(
                                text = "Full library & per-category .csv backup",
                                fontSize = 12.sp,
                                color = OnDarkTextMuted
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(DarkBackground)
                            .testTag("import_export_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = OnDarkTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tab Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkBackground)
                        .padding(4.dp)
                ) {
                    TabButton(
                        title = "Export",
                        icon = Icons.Default.FileDownload,
                        selected = selectedTab == 0,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_tab_button"),
                        onClick = { selectedTab = 0 }
                    )

                    TabButton(
                        title = "Import",
                        icon = Icons.Default.FileUpload,
                        selected = selectedTab == 1,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_tab_button"),
                        onClick = { selectedTab = 1 }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tab Content
                Box(modifier = Modifier.weight(1f)) {
                    if (selectedTab == 0) {
                        ExportTab(
                            selectedCategory = selectedExportCategory,
                            onSelectCategory = {
                                selectedExportCategory = it
                                exportStatusMessage = null
                            },
                            totalLibraryCount = allMedia.size,
                            categoryCounts = categoryCounts,
                            exportMediaCount = exportMedia.size,
                            isBatchExporting = isBatchExporting,
                            statusMessage = exportStatusMessage,
                            onSaveToFile = {
                                val name = selectedExportCategory?.name?.lowercase() ?: "all_library"
                                exportFileLauncher.launch("media_tracker_${name}.csv")
                            },
                            onBatchExportCategories = {
                                batchExportFolderLauncher.launch(null)
                            },
                            onShareCsv = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, exportCsv)
                                    val label = selectedExportCategory?.displayName ?: "Full Library"
                                    putExtra(Intent.EXTRA_TITLE, "Media Tracker ($label - ${exportMedia.size} items).csv")
                                    type = "text/csv"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Export CSV"))
                            },
                            onCopyToClipboard = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Media Tracker CSV", exportCsv)
                                clipboard.setPrimaryClip(clip)
                                val label = selectedExportCategory?.displayName ?: "Full Library"
                                Toast.makeText(
                                    context,
                                    "$label CSV copied to clipboard (${exportMedia.size} items)!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    } else {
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
                            liveUpsertPreview = liveUpsertPreview,
                            lastImportResult = lastImportResult,
                            statusMessage = importStatusMessage,
                            isImporting = isImporting,
                            onSelectFile = {
                                importFileLauncher.launch(
                                    arrayOf(
                                        "text/csv",
                                        "text/comma-separated-values",
                                        "application/csv",
                                        "application/vnd.ms-excel",
                                        "text/plain",
                                        "*/*"
                                    )
                                )
                            },
                            onCopySampleTemplate = {
                                val templateCsv = CsvHelper.getSampleCsvForCategory(selectedImportCategory)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("CSV Template", templateCsv))
                                val label = selectedImportCategory?.displayName ?: "Full Library"
                                Toast.makeText(context, "Copied $label export template to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            onClearText = {
                                importCsvText = ""
                                lastImportResult = null
                                importStatusMessage = null
                            },
                            onPerformImport = {
                                if (importCsvText.isBlank()) {
                                    Toast.makeText(context, "Please select or paste CSV data first", Toast.LENGTH_SHORT).show()
                                    return@ImportByCategoryTab
                                }
                                isImporting = true
                                coroutineScope.launch {
                                    val result = viewModel.importCsvContent(importCsvText, selectedImportCategory)
                                    lastImportResult = result
                                    isImporting = false
                                    if (result.importedCount > 0) {
                                        val summary = "Imported ${result.importedCount} items (${result.addedCount} added, ${result.updatedCount} updated)."
                                        importStatusMessage = summary
                                        Toast.makeText(context, summary, Toast.LENGTH_LONG).show()
                                    } else {
                                        importStatusMessage = result.errorMessage ?: "No valid rows found to import."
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
    icon: ImageVector,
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
private fun ExportTab(
    selectedCategory: MediaType?,
    onSelectCategory: (MediaType?) -> Unit,
    totalLibraryCount: Int,
    categoryCounts: Map<MediaType, Int>,
    exportMediaCount: Int,
    isBatchExporting: Boolean,
    statusMessage: String?,
    onSaveToFile: () -> Unit,
    onBatchExportCategories: () -> Unit,
    onShareCsv: () -> Unit,
    onCopyToClipboard: () -> Unit
) {
    val scrollState = rememberScrollState()
    val populatedCategoryCount = categoryCounts.count { it.value > 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "1. CHOOSE EXPORT SCOPE",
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
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onSelectCategory(null) },
                label = { Text("All ($totalLibraryCount)", fontSize = 12.sp) },
                modifier = Modifier.testTag("export_chip_all"),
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
                val count = categoryCounts[type] ?: 0
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCategory(type) },
                    label = { Text("${type.displayName} ($count)", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = type.getIcon(),
                            contentDescription = null,
                            tint = if (isSelected) Color.Black else type.color,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    modifier = Modifier.testTag("export_chip_${type.name.lowercase()}"),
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

        // Overview Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkBackground),
            border = BorderStroke(1.dp, DarkCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "DATA TO EXPORT",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PurplePrimary,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$exportMediaCount item(s) ready",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnDarkTextPrimary
                )
                Text(
                    text = "Includes full metadata, ratings, notes, watch counts, TV seasons, and album tracks.",
                    fontSize = 11.sp,
                    color = OnDarkTextMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Main Action: Save Single CSV
        Button(
            onClick = onSaveToFile,
            enabled = exportMediaCount > 0 && !isBatchExporting,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("export_single_csv_button"),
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
                text = if (selectedCategory == null) "Export Full Library (.csv)" else "Export ${selectedCategory.displayName} (.csv)",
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
                enabled = exportMediaCount > 0 && !isBatchExporting,
                modifier = Modifier
                    .weight(1f)
                    .testTag("export_share_csv_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DarkCardBorder),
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
                Text("Share CSV", color = OnDarkTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = onCopyToClipboard,
                enabled = exportMediaCount > 0 && !isBatchExporting,
                modifier = Modifier
                    .weight(1f)
                    .testTag("export_copy_csv_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DarkCardBorder),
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
                Text("Copy CSV", color = OnDarkTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Batch Folder Export Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkBackground),
            border = BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "BATCH CATEGORY EXPORT",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurplePrimary,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (populatedCategoryCount > 0) {
                        "Save $populatedCategoryCount separate .csv files (one per populated category) into a chosen folder."
                    } else {
                        "Add media items first to export separate category files."
                    },
                    fontSize = 12.sp,
                    color = OnDarkTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onBatchExportCategories,
                    enabled = populatedCategoryCount > 0 && !isBatchExporting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_all_categories_folder_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkSurface),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    if (isBatchExporting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = PurplePrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Saving Category Files...", color = OnDarkTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.CreateNewFolder,
                            contentDescription = null,
                            tint = PurplePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Export All Categories Separately",
                            color = OnDarkTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (statusMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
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
                    color = OnDarkTextPrimary,
                    fontWeight = FontWeight.Medium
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
    liveUpsertPreview: Pair<Int, Int>,
    lastImportResult: CsvImportResult?,
    statusMessage: String?,
    isImporting: Boolean,
    onSelectFile: () -> Unit,
    onCopySampleTemplate: () -> Unit,
    onClearText: () -> Unit,
    onPerformImport: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "1. FALLBACK CATEGORY (IF MISSING IN CSV)",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PurplePrimary,
            letterSpacing = 1.2.sp
        )
        Text(
            text = "Rows with a category column keep their CSV category; rows without one use this selection.",
            fontSize = 11.sp,
            color = OnDarkTextMuted,
            modifier = Modifier.padding(top = 2.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onSelectCategory(null) },
                label = { Text("All (Auto)", fontSize = 12.sp) },
                modifier = Modifier.testTag("import_chip_all"),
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
                    modifier = Modifier.testTag("import_chip_${type.name.lowercase()}"),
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

        Text(
            text = "2. SUPPLY CSV FILE OR TEXT",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PurplePrimary,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onSelectFile,
                modifier = Modifier
                    .weight(1f)
                    .testTag("import_pick_file_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkBackground),
                border = BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.5f)),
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
                    color = OnDarkTextPrimary
                )
            }

            OutlinedButton(
                onClick = onCopySampleTemplate,
                modifier = Modifier.testTag("import_copy_template_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DarkCardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkBackground),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy template",
                    tint = OnDarkTextSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Template", fontSize = 11.sp, color = OnDarkTextPrimary)
            }

            if (csvText.isNotBlank()) {
                IconButton(
                    onClick = onClearText,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkBackground)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(10.dp))
                        .testTag("import_clear_button")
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

        OutlinedTextField(
            value = csvText,
            onValueChange = onCsvTextChange,
            placeholder = {
                Text(
                    "Or paste exported .csv content here...",
                    fontSize = 12.sp,
                    color = OnDarkTextMuted
                )
            },
            maxLines = 4,
            minLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("import_csv_text_input"),
            shape = RoundedCornerShape(12.dp),
            textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, color = OnDarkTextPrimary),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurplePrimary,
                unfocusedBorderColor = DarkCardBorder,
                focusedContainerColor = DarkBackground,
                unfocusedContainerColor = DarkBackground
            )
        )

        // Live Parsing Feedback Card
        if (liveParsedResult != null) {
            Spacer(modifier = Modifier.height(10.dp))
            if (liveParsedResult.items.isNotEmpty()) {
                val (newCount, updateCount) = liveUpsertPreview
                val breakdown = liveParsedResult.items.groupingBy { it.category }.eachCount()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkBackground),
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f))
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

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$newCount new • $updateCount updates to existing entries",
                            fontSize = 11.sp,
                            color = OnDarkTextPrimary,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            breakdown.entries.forEach { (cat, count) ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = cat.color.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "${cat.displayName}: $count",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = cat.color,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        val previewTitles = liveParsedResult.items.take(3).joinToString(", ") { "• ${it.title}" }
                        Text(
                            text = previewTitles + if (liveParsedResult.items.size > 3) " ... +${liveParsedResult.items.size - 3} more" else "",
                            fontSize = 11.sp,
                            color = OnDarkTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StatusDropped.copy(alpha = 0.12f))
                        .border(1.dp, StatusDropped.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = liveParsedResult.errorMessage ?: "No valid media records detected.",
                        fontSize = 12.sp,
                        color = StatusDropped,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Status Message / Post-Import Summary
        if (statusMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            val isSuccess = (lastImportResult?.importedCount ?: 0) > 0
            val bannerColor = if (isSuccess) Color(0xFF10B981) else PurplePrimary
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(bannerColor.copy(alpha = 0.1f))
                    .border(1.dp, bannerColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = statusMessage,
                    fontSize = 12.sp,
                    color = OnDarkTextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 3: Perform Import Action
        Button(
            onClick = onPerformImport,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("import_commit_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
            enabled = !isImporting && (liveParsedResult?.successCount ?: 0) > 0,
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
                val targetLabel = if (targetCount > 0) "Import $targetCount Item(s)" else "Import CSV to Library"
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
