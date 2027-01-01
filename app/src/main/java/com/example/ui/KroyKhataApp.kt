package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.LocalBackupManager
import com.example.data.local.PaymentEntity
import com.example.data.local.PurchaseOrderEntity
import com.example.data.local.SupplierEntity
import com.example.ui.auth.signOutUser
import com.example.ui.components.BrandHeaderBar
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.PaymentDialog
import com.example.ui.components.PurchaseOrderDialog
import com.example.ui.components.SupplierDialog
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PaymentsScreen
import com.example.ui.screens.SuppliersScreen

enum class KroyKhataTab(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home),
  COMPANIES("Companies", Icons.Rounded.Business, Icons.Outlined.Business),
  ORDERS("Orders", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
  PAYMENTS("Payments", Icons.Rounded.Payments, Icons.Outlined.Payments),
  BACKUP("Backup", Icons.Rounded.CloudUpload, Icons.Outlined.CloudUpload),
}

@Composable
fun KroyKhataApp(
  viewModel: KroyKhataViewModel,
  localBackupManager: LocalBackupManager,
  onSignedOut: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val snackbarHostState = remember { SnackbarHostState() }

  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val supplierSearch by viewModel.supplierSearch.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val orderSearch by viewModel.orderSearch.collectAsStateWithLifecycle()
  val orderStatusFilter by viewModel.orderStatusFilter.collectAsStateWithLifecycle()
  val paymentMethodFilter by viewModel.paymentMethodFilter.collectAsStateWithLifecycle()

  var currentTab by remember { mutableStateOf(KroyKhataTab.HOME) }

  // Dialog states
  var showSupplierDialog by remember { mutableStateOf(false) }
  var editingSupplier by remember { mutableStateOf<SupplierEntity?>(null) }
  var showOrderDialog by remember { mutableStateOf(false) }
  var editingOrder by remember { mutableStateOf<PurchaseOrderEntity?>(null) }
  var preselectedSupplierId by remember { mutableStateOf<String?>(null) }
  var showPaymentDialog by remember { mutableStateOf(false) }
  var preselectedPaymentOrder by remember { mutableStateOf<PurchaseOrderEntity?>(null) }

  var deletingSupplier by remember { mutableStateOf<SupplierEntity?>(null) }
  var deletingOrder by remember { mutableStateOf<PurchaseOrderEntity?>(null) }
  var deletingPayment by remember { mutableStateOf<PaymentEntity?>(null) }

  // Return to Home tab on back press from secondary tabs
  BackHandler(enabled = currentTab != KroyKhataTab.HOME) {
    currentTab = KroyKhataTab.HOME
  }

  // Zero-permission SAF Backup Export & Import launchers
  val exportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    if (uri != null) viewModel.exportBackupToUri(uri)
  }

  val importLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) viewModel.importBackupFromUri(uri)
  }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        is UiEvent.ShowMessage -> {
          snackbarHostState.showSnackbar(event.message)
        }
        is UiEvent.ShareBackup -> {
          val intent = localBackupManager.buildShareIntent(event.file)
          runCatching {
            context.startActivity(Intent.createChooser(intent, "Share KroyKhata Backup"))
          }.onFailure {
            snackbarHostState.showSnackbar("No app found to share backup file.")
          }
        }
      }
    }
  }

  val openAddOrder: (String?) -> Unit = { supId ->
    if (state.suppliers.isEmpty()) {
      editingSupplier = null
      showSupplierDialog = true
    } else {
      editingOrder = null
      preselectedSupplierId = supId
      showOrderDialog = true
    }
  }

  val openAddPayment: (String?, PurchaseOrderEntity?) -> Unit = { supId, ord ->
    if (state.suppliers.isEmpty()) {
      editingSupplier = null
      showSupplierDialog = true
    } else {
      preselectedSupplierId = supId
      preselectedPaymentOrder = ord
      showPaymentDialog = true
    }
  }

  val nextInvoiceNumber = remember(state.orders.size) {
    "INV-${1001 + state.orders.size}"
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 700.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      floatingActionButton = {
        if (currentTab != KroyKhataTab.BACKUP) {
          FloatingActionButton(
            onClick = {
              when (currentTab) {
                KroyKhataTab.COMPANIES -> {
                  editingSupplier = null
                  showSupplierDialog = true
                }
                KroyKhataTab.PAYMENTS -> openAddPayment(null, null)
                else -> openAddOrder(null)
              }
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.testTag("primary_fab"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = when (currentTab) {
                KroyKhataTab.COMPANIES -> "Add company"
                KroyKhataTab.PAYMENTS -> "Record payment"
                else -> "Add purchase order"
              },
            )
          }
        }
      },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
          ) {
            KroyKhataTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, maxLines = 1) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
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
        if (useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .fillMaxHeight()
              .windowInsetsPadding(WindowInsets(0.dp)),
          ) {
            KroyKhataTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label) },
              )
            }
          }
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
          BrandHeaderBar(
            businessName = state.preferences.businessName,
            autoBackupEnabled = state.preferences.autoBackupEnabled,
            isBackupBusy = state.isBackupBusy,
            onBackupBadgeClick = { currentTab = KroyKhataTab.BACKUP },
          )

          Box(modifier = Modifier.weight(1f)) {
            Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
              when (tab) {
                KroyKhataTab.HOME -> DashboardScreen(
                  state = state,
                  onAddSupplier = {
                    editingSupplier = null
                    showSupplierDialog = true
                  },
                  onAddOrder = { openAddOrder(null) },
                  onAddPayment = { openAddPayment(null, null) },
                  onOpenBackup = { currentTab = KroyKhataTab.BACKUP },
                  onViewSuppliers = { currentTab = KroyKhataTab.COMPANIES },
                  onViewOrders = { currentTab = KroyKhataTab.ORDERS },
                  onQuickPayOrder = { order ->
                    if (order.dueAmount > 0.0) {
                      openAddPayment(order.supplierId, order)
                    } else {
                      editingOrder = order
                      preselectedSupplierId = order.supplierId
                      showOrderDialog = true
                    }
                  },
                )

                KroyKhataTab.COMPANIES -> SuppliersScreen(
                  state = state,
                  searchQuery = supplierSearch,
                  selectedCategory = selectedCategory,
                  onSearchChange = viewModel::updateSupplierSearch,
                  onCategoryChange = viewModel::updateSelectedCategory,
                  onAddSupplier = {
                    editingSupplier = null
                    showSupplierDialog = true
                  },
                  onEditSupplier = { sup ->
                    editingSupplier = sup
                    showSupplierDialog = true
                  },
                  onDeleteSupplier = { deletingSupplier = it },
                  onNewOrderFor = { openAddOrder(it.id) },
                  onRecordPaymentFor = { openAddPayment(it.id, null) },
                )

                KroyKhataTab.ORDERS -> OrdersScreen(
                  state = state,
                  searchQuery = orderSearch,
                  statusFilter = orderStatusFilter,
                  onSearchChange = viewModel::updateOrderSearch,
                  onStatusFilterChange = viewModel::updateOrderStatusFilter,
                  onAddOrder = { openAddOrder(null) },
                  onEditOrder = { order ->
                    editingOrder = order
                    preselectedSupplierId = order.supplierId
                    showOrderDialog = true
                  },
                  onDeleteOrder = { deletingOrder = it },
                  onPayOrder = { openAddPayment(it.supplierId, it) },
                )

                KroyKhataTab.PAYMENTS -> PaymentsScreen(
                  state = state,
                  methodFilter = paymentMethodFilter,
                  onMethodFilterChange = viewModel::updatePaymentMethodFilter,
                  onAddPayment = { openAddPayment(null, null) },
                  onDeletePayment = { deletingPayment = it },
                )

                KroyKhataTab.BACKUP -> BackupScreen(
                  state = state,
                  userDisplayName = viewModel.userDisplayName,
                  userEmail = viewModel.userEmail,
                  onBackupNow = viewModel::runBackupNow,
                  onRestoreCloud = viewModel::restoreFromCloud,
                  onExportJson = { exportLauncher.launch(viewModel.suggestedBackupFileName()) },
                  onImportJson = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                  onShareBackup = viewModel::shareBackupFile,
                  onAutoBackupToggle = viewModel::setAutoBackupEnabled,
                  onDarkThemeToggle = viewModel::setDarkTheme,
                  onCurrencyChange = viewModel::setCurrencySymbol,
                  onBusinessNameSave = viewModel::setBusinessName,
                  onSignOut = {
                    signOutUser(
                      credentialManager = credentialManager,
                      scope = scope,
                      onBeforeSignOut = { viewModel.clearLocalCacheForSignOut() },
                      onSignOutComplete = onSignedOut,
                    )
                  },
                )
              }
            }
          }
        }
      }
    }
  }

  // Dialogs
  if (showSupplierDialog) {
    SupplierDialog(
      initial = editingSupplier,
      onDismiss = { showSupplierDialog = false; editingSupplier = null },
      onSave = { name, phone, address, category, notes ->
        viewModel.saveSupplier(editingSupplier?.id, name, phone, address, category, notes) {
          showSupplierDialog = false
          editingSupplier = null
        }
      },
    )
  }

  if (showOrderDialog) {
    PurchaseOrderDialog(
      suppliers = state.suppliers,
      initial = editingOrder,
      preselectedSupplierId = preselectedSupplierId,
      currencySymbol = state.preferences.currencySymbol,
      nextInvoiceNumber = nextInvoiceNumber,
      onDismiss = { showOrderDialog = false; editingOrder = null },
      onSave = { supplier, invoiceNo, summary, qty, total, paid, notes ->
        viewModel.saveOrder(
          existingId = editingOrder?.id,
          supplier = supplier,
          invoiceNo = invoiceNo,
          itemSummary = summary,
          quantity = qty,
          totalAmount = total,
          paidAmount = paid,
          orderDateMillis = editingOrder?.orderDateMillis ?: System.currentTimeMillis(),
          notes = notes,
        ) {
          showOrderDialog = false
          editingOrder = null
        }
      },
    )
  }

  if (showPaymentDialog) {
    PaymentDialog(
      suppliers = state.suppliers,
      orders = state.orders,
      preselectedSupplierId = preselectedSupplierId,
      preselectedOrder = preselectedPaymentOrder,
      currencySymbol = state.preferences.currencySymbol,
      onDismiss = {
        showPaymentDialog = false
        preselectedPaymentOrder = null
      },
      onSave = { supplier, order, amount, method, reference, notes ->
        viewModel.recordPayment(
          supplier = supplier,
          order = order,
          amount = amount,
          method = method,
          reference = reference,
          paymentDateMillis = System.currentTimeMillis(),
          notes = notes,
        ) {
          showPaymentDialog = false
          preselectedPaymentOrder = null
        }
      },
    )
  }

  deletingSupplier?.let { sup ->
    ConfirmDeleteDialog(
      title = "Delete ${sup.name}?",
      message = "This removes the company along with its purchase orders and payment history.",
      onConfirm = {
        viewModel.deleteSupplier(sup)
        deletingSupplier = null
      },
      onDismiss = { deletingSupplier = null },
    )
  }

  deletingOrder?.let { ord ->
    ConfirmDeleteDialog(
      title = "Delete ${ord.invoiceNo}?",
      message = "This removes this purchase order from your phone and cloud backup.",
      onConfirm = {
        viewModel.deleteOrder(ord)
        deletingOrder = null
      },
      onDismiss = { deletingOrder = null },
    )
  }

  deletingPayment?.let { pay ->
    ConfirmDeleteDialog(
      title = "Delete payment?",
      message = "Removing this payment updates any linked order's due balance.",
      onConfirm = {
        viewModel.deletePayment(pay)
        deletingPayment = null
      },
      onDismiss = { deletingPayment = null },
    )
  }
}
