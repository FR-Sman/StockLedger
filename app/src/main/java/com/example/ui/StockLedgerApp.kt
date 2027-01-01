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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.StockLedgerTopBar
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.FaqScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TermsPolicyScreen
import com.example.ui.screens.TrashScreen
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LedgerTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private data class NavDestination(
  val tab: LedgerTab,
  val label: String,
  val icon: ImageVector,
  val selectedIcon: ImageVector,
)

private val Destinations = listOf(
  NavDestination(LedgerTab.LEDGER, "Ledger", Icons.Outlined.ReceiptLong, Icons.Rounded.ReceiptLong),
  NavDestination(LedgerTab.REPORTS, "Reports", Icons.Outlined.Assessment, Icons.Rounded.Assessment),
  NavDestination(LedgerTab.TRASH, "Trash", Icons.Outlined.DeleteOutline, Icons.Rounded.Delete),
  NavDestination(LedgerTab.BACKUP, "Backup", Icons.Outlined.Backup, Icons.Rounded.Backup),
)

@Composable
fun StockLedgerApp(viewModel: StockLedgerViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val drawerState = rememberDrawerState(DrawerValue.Closed)
  val scope = rememberCoroutineScope()
  var pendingPickedImportUri by remember { mutableStateOf<Uri?>(null) }

  val importJsonLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri: Uri? ->
    if (uri != null) pendingPickedImportUri = uri
  }

  val exportJsonLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri: Uri? ->
    if (uri != null) viewModel.exportCopyToUri(uri)
  }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        is LedgerUiEvent.Message -> snackbarHostState.showSnackbar(event.text)
        is LedgerUiEvent.LaunchShare -> runCatching { context.startActivity(event.intent) }
      }
    }
  }

  BackHandler(
    enabled = drawerState.isOpen ||
      state.isSelectionMode ||
      state.secondaryPage != SecondaryPage.NONE ||
      state.currentTab != LedgerTab.LEDGER,
  ) {
    when {
      drawerState.isOpen -> scope.launch { drawerState.close() }
      state.isSelectionMode -> viewModel.exitSelectionMode()
      state.secondaryPage != SecondaryPage.NONE -> viewModel.closeSecondaryPage()
      else -> viewModel.selectTab(LedgerTab.LEDGER)
    }
  }

  if (pendingPickedImportUri != null) {
    val uri = pendingPickedImportUri!!
    AlertDialog(
      onDismissRequest = { pendingPickedImportUri = null },
      title = { Text("Import JSON") },
      text = { Text("Choose how to restore entries.") },
      confirmButton = {
        Button(
          onClick = {
            viewModel.importBackupFromUri(uri, replaceExisting = true)
            pendingPickedImportUri = null
          },
          modifier = Modifier.testTag("saf_import_replace_button"),
        ) {
          Text("Replace")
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

  val showSecondary = state.secondaryPage != SecondaryPage.NONE
  val topBarTitle = when {
    showSecondary -> state.secondaryPage.title
    state.preferences.businessName.isNotBlank() && state.currentTab == LedgerTab.LEDGER -> state.preferences.businessName
    else -> "StockLedger"
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    gesturesEnabled = !state.isSelectionMode,
    drawerContent = {
      ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.width(290.dp),
      ) {
        // Drawer brand header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 22.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          BrandLogoMark(sizeDp = 42)
          Column {
            Text(
              text = "StockLedger",
              fontFamily = DisplaySans,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
            )
            Text(
              text = "v1.0.0",
              fontFamily = JetBrainsMono,
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        HorizontalDivider(color = LedgerTokens.colors.borderSubtle)
        Spacer(Modifier.height(8.dp))

        Destinations.forEach { dest ->
          val selected = !showSecondary && state.currentTab == dest.tab
          val badgeCount = if (dest.tab == LedgerTab.TRASH) state.trashedEntries.size else 0
          NavigationDrawerItem(
            label = { Text(dest.label) },
            selected = selected,
            icon = { Icon(if (selected) dest.selectedIcon else dest.icon, contentDescription = null) },
            badge = if (badgeCount > 0) {
              { Text(badgeCount.toString(), fontFamily = JetBrainsMono, fontSize = 12.sp) }
            } else null,
            onClick = {
              viewModel.selectTab(dest.tab)
              scope.launch { drawerState.close() }
            },
            modifier = Modifier
              .padding(horizontal = 12.dp)
              .testTag("drawer_${dest.tab.name.lowercase()}"),
          )
        }

        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = LedgerTokens.colors.borderSubtle, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(8.dp))

        val secondaryItems = listOf(
          Triple(SecondaryPage.SETTINGS, "Settings", Icons.Outlined.Settings),
          Triple(SecondaryPage.FAQ, "FAQ", Icons.Outlined.HelpOutline),
          Triple(SecondaryPage.ABOUT, "About", Icons.Outlined.Info),
          Triple(SecondaryPage.POLICY, "Terms & Policy", Icons.Outlined.Description),
        )
        secondaryItems.forEach { (page, label, icon) ->
          val selected = state.secondaryPage == page
          NavigationDrawerItem(
            label = { Text(label) },
            selected = selected,
            icon = { Icon(icon, contentDescription = null) },
            onClick = {
              viewModel.openSecondaryPage(page)
              scope.launch { drawerState.close() }
            },
            modifier = Modifier
              .padding(horizontal = 12.dp)
              .testTag("drawer_${page.name.lowercase()}"),
          )
        }
      }
    },
  ) {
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
          if (state.isSelectionMode && state.currentTab == LedgerTab.LEDGER && !showSecondary) {
            SelectionTopBar(
              selectedCount = state.selectedLedgerIds.size,
              totalCount = state.filteredLedgerEntries.size,
              onClose = viewModel::exitSelectionMode,
              onToggleSelectAll = viewModel::toggleSelectAllLedger,
              onMoveToTrash = viewModel::moveSelectedToTrash,
            )
          } else {
            StockLedgerTopBar(
              title = topBarTitle,
              showBack = showSecondary,
              darkTheme = state.preferences.darkTheme,
              onBack = viewModel::closeSecondaryPage,
              onOpenDrawer = { scope.launch { drawerState.open() } },
              onToggleTheme = viewModel::toggleDarkTheme,
              onBackupNow = { viewModel.saveManualJsonBackup(createTimestampedCopy = true) },
              onOpenSettings = { viewModel.openSecondaryPage(SecondaryPage.SETTINGS) },
              onOpenFaq = { viewModel.openSecondaryPage(SecondaryPage.FAQ) },
              onOpenAbout = { viewModel.openSecondaryPage(SecondaryPage.ABOUT) },
              onOpenPolicy = { viewModel.openSecondaryPage(SecondaryPage.POLICY) },
            )
          }
        },
        floatingActionButton = {
          if (!showSecondary && state.currentTab == LedgerTab.LEDGER && !state.isSelectionMode) {
            FloatingActionButton(
              onClick = viewModel::createNewEntry,
              shape = RoundedCornerShape(14.dp),
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("fab_new_entry"),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = "New Entry")
            }
          }
        },
        bottomBar = {
          if (!useRail && !showSecondary) {
            Column {
              HorizontalDivider(color = LedgerTokens.colors.borderSubtle)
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
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (useRail && !showSecondary) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxHeight(),
            ) {
              Spacer(Modifier.height(8.dp))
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

            when (state.secondaryPage) {
              SecondaryPage.SETTINGS -> SettingsScreen(
                state = state,
                onSetDarkTheme = viewModel::setDarkTheme,
                onSetAccentKey = viewModel::setAccentKey,
                onSetCompactDensity = viewModel::setCompactDensity,
                onSetAutoBackup = viewModel::setAutoJsonBackup,
                onSetCurrencySymbol = viewModel::setCurrencySymbol,
                onSetBusinessName = viewModel::setBusinessName,
                onClearTrash = viewModel::clearAllTrash,
                onOpenPage = viewModel::openSecondaryPage,
                modifier = contentModifier,
              )
              SecondaryPage.FAQ -> FaqScreen(modifier = contentModifier)
              SecondaryPage.ABOUT -> AboutScreen(
                entryCount = state.activeEntries.size,
                backupPath = state.backupFolderPath,
                modifier = contentModifier,
              )
              SecondaryPage.POLICY -> TermsPolicyScreen(modifier = contentModifier)
              SecondaryPage.NONE -> when (state.currentTab) {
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
                  modifier = contentModifier,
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
        .height(58.dp)
        .padding(horizontal = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      IconButton(onClick = onClose, modifier = Modifier.testTag("selection_close_button")) {
        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = colors.accentText)
      }
      Text(
        text = "$selectedCount / $totalCount",
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = colors.accentText,
        modifier = Modifier.weight(1f),
      )
      TextButton(onClick = onToggleSelectAll) {
        Text(if (selectedCount == totalCount && totalCount > 0) "Clear" else "All", color = colors.accentText)
      }
      IconButton(
        onClick = onMoveToTrash,
        enabled = selectedCount > 0,
        modifier = Modifier.testTag("selection_trash_button"),
      ) {
        Icon(
          Icons.Outlined.DeleteOutline,
          contentDescription = "Trash",
          tint = if (selectedCount > 0) colors.dangerText else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
