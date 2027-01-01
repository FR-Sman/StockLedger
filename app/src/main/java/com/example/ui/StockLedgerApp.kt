package com.example.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.StockLedgerHeaderBar
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.TrashScreen
import com.example.ui.theme.LedgerTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class NavDestination(
  val tab: LedgerTab,
  val label: String,
  val icon: ImageVector,
  val selectedIcon: ImageVector,
)

private val Destinations = listOf(
  NavDestination(LedgerTab.LEDGER, "ক্রয় খাতা", Icons.Outlined.ReceiptLong, Icons.Rounded.ReceiptLong),
  NavDestination(LedgerTab.REPORTS, "রিপোর্ট", Icons.Outlined.Assessment, Icons.Rounded.Assessment),
  NavDestination(LedgerTab.TRASH, "Trash", Icons.Outlined.DeleteOutline, Icons.Rounded.Delete),
  NavDestination(LedgerTab.BACKUP, "Backup", Icons.Outlined.Backup, Icons.Rounded.Backup),
)

@Composable
fun StockLedgerApp(viewModel: StockLedgerViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  var pendingPickedImportUri by remember { mutableStateOf<Uri?>(null) }

  // SAF picker: import JSON from any folder / another phone
  val importJsonLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri: Uri? ->
    if (uri != null) {
      pendingPickedImportUri = uri
    }
  }

  // SAF creator: save an extra JSON copy anywhere the user wants
  val exportJsonLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri: Uri? ->
    if (uri != null) {
      viewModel.exportCopyToUri(uri)
    }
  }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        is LedgerUiEvent.Message -> snackbarHostState.showSnackbar(event.text)
        is LedgerUiEvent.LaunchShare -> runCatching { context.startActivity(event.intent) }
      }
    }
  }

  // Exit selection mode or navigate back to Ledger tab
  BackHandler(enabled = state.isSelectionMode || state.currentTab != LedgerTab.LEDGER) {
    if (state.isSelectionMode) {
      viewModel.exitSelectionMode()
    } else {
      viewModel.selectTab(LedgerTab.LEDGER)
    }
  }

  if (pendingPickedImportUri != null) {
    val uri = pendingPickedImportUri!!
    AlertDialog(
      onDismissRequest = { pendingPickedImportUri = null },
      title = { Text("Import JSON Backup") },
      text = {
        Text("নির্বাচিত JSON ফাইল থেকে এন্ট্রি ইমপোর্ট করবেন কীভাবে? Replace করলে বর্তমান ডেটা মুছে নতুন ব্যাকআপ লোড হবে, আর Merge করলে বিদ্যমান এন্ট্রির সাথে যোগ হবে।")
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.importBackupFromUri(uri, replaceExisting = true)
            pendingPickedImportUri = null
          },
          modifier = Modifier.testTag("saf_import_replace_button"),
        ) {
          Text("Replace All")
        }
      },
      dismissButton = {
        Row {
          TextButton(
            onClick = {
              viewModel.importBackupFromUri(uri, replaceExisting = false)
              pendingPickedImportUri = null
            },
          ) {
            Text("Merge")
          }
          TextButton(onClick = { pendingPickedImportUri = null }) {
            Text("Cancel")
          }
        }
      },
    )
  }

  val onPickImport = {
    importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
  }
  val onExportCopy = {
    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    exportJsonLauncher.launch("stockledger_backup_$stamp.json")
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    val useRail = maxWidth >= 700.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        if (state.isSelectionMode && state.currentTab == LedgerTab.LEDGER) {
          SelectionTopBar(
            selectedCount = state.selectedLedgerIds.size,
            totalCount = state.filteredLedgerEntries.size,
            onClose = viewModel::exitSelectionMode,
            onToggleSelectAll = viewModel::toggleSelectAllLedger,
            onMoveToTrash = viewModel::moveSelectedToTrash,
          )
        } else {
          StockLedgerHeaderBar(
            businessName = state.preferences.businessName,
            darkTheme = state.preferences.darkTheme,
            onToggleTheme = viewModel::toggleDarkTheme,
          )
        }
      },
      floatingActionButton = {
        if (state.currentTab == LedgerTab.LEDGER && !state.isSelectionMode) {
          ExtendedFloatingActionButton(
            onClick = viewModel::createNewEntry,
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("New") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.testTag("fab_new_entry"),
          )
        }
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            Destinations.forEach { dest ->
              val selected = state.currentTab == dest.tab
              val badgeCount = if (dest.tab == LedgerTab.TRASH) state.trashedEntries.size else 0
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(dest.tab) },
                icon = {
                  if (badgeCount > 0) {
                    BadgedBox(badge = { Badge { Text(badgeCount.toString()) } }) {
                      Icon(if (selected) dest.selectedIcon else dest.icon, contentDescription = dest.label)
                    }
                  } else {
                    Icon(if (selected) dest.selectedIcon else dest.icon, contentDescription = dest.label)
                  }
                },
                label = { Text(dest.label, maxLines = 1) },
                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            Spacer(Modifier.padding(top = 8.dp))
            Destinations.forEach { dest ->
              val selected = state.currentTab == dest.tab
              val badgeCount = if (dest.tab == LedgerTab.TRASH) state.trashedEntries.size else 0
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(dest.tab) },
                icon = {
                  if (badgeCount > 0) {
                    BadgedBox(badge = { Badge { Text(badgeCount.toString()) } }) {
                      Icon(if (selected) dest.selectedIcon else dest.icon, contentDescription = dest.label)
                    }
                  } else {
                    Icon(if (selected) dest.selectedIcon else dest.icon, contentDescription = dest.label)
                  }
                },
                label = { Text(dest.label, maxLines = 1) },
                modifier = Modifier.testTag("rail_${dest.tab.name.lowercase()}"),
              )
            }
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          contentAlignment = Alignment.TopCenter,
        ) {
          val contentModifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)

          when (state.currentTab) {
            LedgerTab.LEDGER -> LedgerScreen(
              state = state,
              onSearchChange = viewModel::updateSearchQuery,
              onClearSupplierFilter = viewModel::clearSupplierFilter,
              onToggleExpand = viewModel::toggleExpandEntry,
              onLongPressEntry = viewModel::enterSelectionMode,
              onEnterSelectionMode = { viewModel.enterSelectionMode(null) },
              onStartEdit = viewModel::startEditingEntry,
              onCancelEdit = viewModel::cancelEditingEntry,
              onSaveEntry = viewModel::saveEntry,
              onDuplicateEntry = viewModel::duplicateEntry,
              onTrashEntry = viewModel::moveEntryToTrash,
              onCreateNewEntry = viewModel::createNewEntry,
              modifier = contentModifier,
            )
            LedgerTab.REPORTS -> ReportsScreen(
              state = state,
              onSelectDatePreset = viewModel::selectDatePreset,
              onSetCustomDateRange = viewModel::setCustomDateRange,
              onSelectSubTab = viewModel::selectReportSubTab,
              onJumpToSupplier = viewModel::filterBySupplier,
              onToggleRateExpand = viewModel::toggleRateItemExpand,
              modifier = contentModifier,
            )
            LedgerTab.TRASH -> TrashScreen(
              state = state,
              onToggleSelect = viewModel::toggleTrashSelection,
              onToggleSelectAll = viewModel::toggleSelectAllTrash,
              onRestoreSelected = viewModel::restoreTrashEntries,
              onDeletePermanently = viewModel::deleteTrashPermanently,
              onClearAll = viewModel::clearAllTrash,
              modifier = contentModifier,
            )
            LedgerTab.BACKUP -> BackupScreen(
              state = state,
              onSaveJsonBackup = { viewModel.saveManualJsonBackup(createTimestampedCopy = true) },
              onPickJsonToImport = onPickImport,
              onExportCopy = onExportCopy,
              onShareLatest = viewModel::shareLatestBackup,
              onRefreshBackups = viewModel::refreshSavedBackups,
              onImportFromSavedFile = viewModel::importBackupFromUri,
              onToggleAutoBackup = viewModel::setAutoJsonBackup,
              onSetDarkTheme = viewModel::setDarkTheme,
              onSetAccentKey = viewModel::setAccentKey,
              onSetCompactDensity = viewModel::setCompactDensity,
              onSetCurrencySymbol = viewModel::setCurrencySymbol,
              onSetBusinessName = viewModel::setBusinessName,
              modifier = contentModifier,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SelectionTopBar(
  selectedCount: Int,
  totalCount: Int,
  onClose: () -> Unit,
  onToggleSelectAll: () -> Unit,
  onMoveToTrash: () -> Unit,
) {
  val colors = LedgerTokens.colors
  Surface(
    color = colors.accentSoft,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      IconButton(onClick = onClose, modifier = Modifier.testTag("selection_close_button")) {
        Icon(Icons.Outlined.Close, contentDescription = "Exit selection mode", tint = colors.accentText)
      }
      Text(
        text = "$selectedCount / $totalCount Selected",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = colors.accentText,
        modifier = Modifier.weight(1f),
      )
      TextButton(onClick = onToggleSelectAll) {
        Text(if (selectedCount == totalCount && totalCount > 0) "Clear" else "All", color = colors.accentText)
      }
      Spacer(Modifier.width(2.dp))
      IconButton(
        onClick = onMoveToTrash,
        enabled = selectedCount > 0,
        modifier = Modifier.testTag("selection_trash_button"),
      ) {
        Icon(
          Icons.Outlined.DeleteOutline,
          contentDescription = "Move selected entries to Trash",
          tint = if (selectedCount > 0) colors.dangerText else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
