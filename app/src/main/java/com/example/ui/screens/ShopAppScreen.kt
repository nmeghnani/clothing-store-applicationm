package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.example.data.model.Item
import com.example.data.model.Party
import com.example.data.model.Transaction
import com.example.ui.AppViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ShopTab {
    DASHBOARD,
    ITEMS,
    PARTIES,
    LOGS
}

enum class ActionSheet {
    NONE,
    ADD_ITEM,
    ADD_PARTY,
    MAKE_SALE,
    MAKE_PURCHASE,
    ADJUST_STOCK,
    ADD_EXPENSE,
    MAKE_DISCOUNT,
    RECORD_PAYMENT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopApp(viewModel: AppViewModel) {
    var currentTab by remember { mutableStateOf(ShopTab.DASHBOARD) }
    var currentSheet by remember { mutableStateOf(ActionSheet.NONE) }
    
    val items by viewModel.items.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val parties by viewModel.parties.collectAsStateWithLifecycle()
    val summary by viewModel.financialSummary.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(PolishBackground),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = PolishBottomNav,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = currentTab == ShopTab.DASHBOARD,
                    onClick = { currentTab = ShopTab.DASHBOARD },
                    label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PolishPrimary,
                        selectedTextColor = PolishPrimary,
                        indicatorColor = PolishLightContainer
                    )
                )
                NavigationBarItem(
                    selected = currentTab == ShopTab.ITEMS,
                    onClick = { currentTab = ShopTab.ITEMS },
                    label = { Text("Items", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Category, contentDescription = "Items") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PolishPrimary,
                        selectedTextColor = PolishPrimary,
                        indicatorColor = PolishLightContainer
                    )
                )
                NavigationBarItem(
                    selected = currentTab == ShopTab.PARTIES,
                    onClick = { currentTab = ShopTab.PARTIES },
                    label = { Text("Parties", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.People, contentDescription = "Parties") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PolishPrimary,
                        selectedTextColor = PolishPrimary,
                        indicatorColor = PolishLightContainer
                    )
                )
                NavigationBarItem(
                    selected = currentTab == ShopTab.LOGS,
                    onClick = { currentTab = ShopTab.LOGS },
                    label = { Text("P&L Reports", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Analytics, contentDescription = "Reports") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PolishPrimary,
                        selectedTextColor = PolishPrimary,
                        indicatorColor = PolishLightContainer
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PolishBackground)
        ) {
            when (currentTab) {
                ShopTab.DASHBOARD -> DashboardScreen(
                    transactions = transactions,
                    onNavigateToTab = { currentTab = it },
                    onNavigateToSheet = { currentSheet = it },
                    viewModel = viewModel
                )
                ShopTab.ITEMS -> ItemsListScreen(
                    items = items,
                    onAddNewItem = { currentSheet = ActionSheet.ADD_ITEM },
                    onDeleteItem = { viewModel.deleteItem(it) }
                )
                ShopTab.PARTIES -> PartiesScreen(
                     parties = parties,
                     onAddParty = { currentSheet = ActionSheet.ADD_PARTY },
                     onDeleteParty = { viewModel.deleteParty(it) }
                )
                ShopTab.LOGS -> ReportsScreen(
                    transactions = transactions,
                    items = items,
                    parties = parties
                )
            }

            // Sheet views
            if (currentSheet != ActionSheet.NONE) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black.copy(alpha = 0.5f)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { currentSheet = ActionSheet.NONE }
                        )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.85f)
                                .windowInsetsPadding(WindowInsets.ime),
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                            colors = CardDefaults.cardColors(containerColor = PolishBackground),
                            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = when(currentSheet) {
                                            ActionSheet.ADD_ITEM -> "New Clothing Item"
                                            ActionSheet.ADD_PARTY -> "Add Partner Ledger Profile"
                                            ActionSheet.MAKE_SALE -> "New Invoice (Sale)"
                                            ActionSheet.MAKE_PURCHASE -> "New Supplier Bill (Purchase)"
                                            ActionSheet.ADJUST_STOCK -> "Add/Tally Stock Levels"
                                            ActionSheet.ADD_EXPENSE -> "Add Shop Expense"
                                            ActionSheet.MAKE_DISCOUNT -> "Standalone Store Discount"
                                            ActionSheet.RECORD_PAYMENT -> "Record Ledger Payment"
                                            else -> ""
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = PolishTextDark
                                    )
                                    IconButton(
                                        onClick = { currentSheet = ActionSheet.NONE },
                                        modifier = Modifier.testTag("close_sheet_btn")
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Close sheet")
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Box(modifier = Modifier.weight(1f)) {
                                    when (currentSheet) {
                                        ActionSheet.ADD_ITEM -> AddItemForm(
                                            onSave = { name, code, category, pPrice, sPrice, qty, desc ->
                                                viewModel.addItem(name, code, category, pPrice, sPrice, qty, desc)
                                                currentSheet = ActionSheet.NONE
                                            }
                                        )
                                        ActionSheet.ADD_PARTY -> AddPartyForm(
                                            onSave = { name, phone, type, bal ->
                                                viewModel.addParty(name, phone, type, bal)
                                                currentSheet = ActionSheet.NONE
                                            }
                                        )
                                        ActionSheet.MAKE_SALE -> MakeSaleForm(
                                            items = items,
                                            parties = parties.filter { it.type == "DEBTOR" || it.type == "CUSTOMER" },
                                            onSave = { item, qty, sPrice, disc, party, desc ->
                                                viewModel.makeSale(item, qty, sPrice, disc, party, desc)
                                                currentSheet = ActionSheet.NONE
                                            }
                                        )
                                        ActionSheet.MAKE_PURCHASE -> MakePurchaseForm(
                                            items = items,
                                            parties = parties.filter { it.type == "CREDITOR" },
                                            onSave = { item, qty, cost, party, desc ->
                                                viewModel.makePurchase(item, qty, cost, party, desc)
                                                currentSheet = ActionSheet.NONE
                                            }
                                        )
                                        ActionSheet.ADJUST_STOCK -> AdjustStockForm(
                                            items = items,
                                            onSave = { item, quantity, isTally ->
                                                if (isTally) {
                                                    viewModel.tallyStock(item, quantity)
                                                } else {
                                                    viewModel.addStock(item, quantity)
                                                }
                                                currentSheet = ActionSheet.NONE
                                            }
                                        )
                                        ActionSheet.ADD_EXPENSE -> AddExpenseForm(
                                            onSave = { title, category, amt ->
                                                viewModel.addExpense(title, category, amt)
                                                currentSheet = ActionSheet.NONE
                                            }
                                        )
                                        ActionSheet.MAKE_DISCOUNT -> StandaloneDiscountForm(
                                            parties = parties,
                                            onSave = { amt, party, desc ->
                                                viewModel.makeStandaloneDiscount(amt, party, desc)
                                                currentSheet = ActionSheet.NONE
                                            }
                                        )
                                        ActionSheet.RECORD_PAYMENT -> LedgerPaymentForm(
                                            parties = parties,
                                            onSave = { party, amt ->
                                                viewModel.recordPartyPayment(party, amt)
                                                currentSheet = ActionSheet.NONE
                                            }
                                        )
                                        else -> {}
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 1: DASHBOARD
// ==========================================
@Composable
fun DashboardScreen(
    transactions: List<Transaction>,
    onNavigateToTab: (ShopTab) -> Unit,
    onNavigateToSheet: (ActionSheet) -> Unit,
    viewModel: AppViewModel
) {
    val summary by viewModel.financialSummary.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(PolishPrimary, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "P",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Column {
                        Text(
                            text = "Pehnava Clothing",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextDark
                        )
                        Text(
                            text = "Accounting Dashboard",
                            fontSize = 12.sp,
                            color = PolishTextSecondary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(PolishLightContainer, CircleShape)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User Profile Icon",
                        tint = PolishPrimary
                    )
                }
            }
        }

        // Net Profit Hero Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("net_profit_hero"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PolishLightContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Net Profit (Estimate)",
                            style = MaterialTheme.typography.bodyLarge,
                            color = PolishPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    if (summary.netProfit >= 0) PolishGreen.copy(alpha = 0.2f) else PolishRed.copy(alpha = 0.2f),
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (summary.netProfit >= 0) "Healthy" else "Deficit",
                                color = if (summary.netProfit >= 0) PolishGreen else PolishRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹${String.format(Locale.getDefault(), "%,.2f", summary.netProfit)}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = PolishPrimary
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = PolishPrimary.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Total Sales",
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                                color = PolishTextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "₹${String.format(Locale.getDefault(), "%,.0f", summary.grossSales)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PolishGreen
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Purchases",
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                                color = PolishTextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "₹${String.format(Locale.getDefault(), "%,.0f", summary.totalPurchases)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PolishRed
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Expenses",
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                                color = PolishTextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "₹${String.format(Locale.getDefault(), "%,.0f", summary.totalExpenses)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Operational Controls",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PolishTextDark
            )
        }

        // action grid: Sale, Purchase, Stock, Parties, Expense, P&L
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardActionButton(
                        icon = Icons.Default.PointOfSale,
                        label = "Make Sale",
                        containerColor = SaleColorBg,
                        tintColor = SaleColorText,
                        modifier = Modifier.weight(1f),
                        testTag = "sale_action_btn",
                        onClick = { onNavigateToSheet(ActionSheet.MAKE_SALE) }
                    )
                    DashboardActionButton(
                        icon = Icons.Default.ShoppingBag,
                        label = "Make Purchase",
                        containerColor = PurchaseColorBg,
                        tintColor = PurchaseColorText,
                        modifier = Modifier.weight(1f),
                        testTag = "purchase_action_btn",
                        onClick = { onNavigateToSheet(ActionSheet.MAKE_PURCHASE) }
                    )
                    DashboardActionButton(
                        icon = Icons.Default.Inventory2,
                        label = "Adjust Stock",
                        containerColor = StockColorBg,
                        tintColor = StockColorText,
                        modifier = Modifier.weight(1f),
                        testTag = "stock_action_btn",
                        onClick = { onNavigateToSheet(ActionSheet.ADJUST_STOCK) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardActionButton(
                        icon = Icons.Default.People,
                        label = "Add Party",
                        containerColor = PartiesColorBg,
                        tintColor = PartiesColorText,
                        modifier = Modifier.weight(1f),
                        testTag = "parties_action_btn",
                        onClick = { onNavigateToSheet(ActionSheet.ADD_PARTY) }
                    )
                    DashboardActionButton(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        label = "Add Expense",
                        containerColor = ExpenseColorBg,
                        tintColor = ExpenseColorText,
                        modifier = Modifier.weight(1f),
                        testTag = "expense_action_btn",
                        onClick = { onNavigateToSheet(ActionSheet.ADD_EXPENSE) }
                    )
                    DashboardActionButton(
                        icon = Icons.Default.Discount,
                        label = "Discount / Pay",
                        containerColor = ReportColorBg,
                        tintColor = ReportColorText,
                        modifier = Modifier.weight(1f),
                        testTag = "discount_action_btn",
                        onClick = { onNavigateToSheet(ActionSheet.RECORD_PAYMENT) }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Activity Log",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextDark
                )
                Text(
                    text = "View Ledger",
                    modifier = Modifier
                        .clickable { onNavigateToTab(ShopTab.LOGS) }
                        .padding(4.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishPrimary
                )
            }
        }

        if (transactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, PolishBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.HistoryToggleOff,
                            contentDescription = "No Entries",
                            tint = PolishTextSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No Shop Transactions",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = PolishTextDark
                        )
                        Text(
                            "Sales, purchases and shop expenses will generate records here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PolishTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(transactions.take(8)) { tx ->
                TransactionRowItem(tx = tx, onReverse = { viewModel.deleteTransaction(tx.id) })
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun DashboardActionButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    tintColor: Color,
    modifier: Modifier = Modifier,
    testTag: String = "",
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .testTag(testTag)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, PolishBorder),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(containerColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tintColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PolishTextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TransactionRowItem(
    tx: Transaction,
    onReverse: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    val letter = when (tx.type) {
        "SALE" -> "S"
        "PURCHASE" -> "P"
        "EXPENSE" -> "E"
        "DISCOUNT" -> "D"
        "STOCK_IN" -> "S+"
        "STOCK_OUT" -> "S-"
        "PAYMENT_IN" -> "R"
        "PAYMENT_OUT" -> "Y"
        else -> "T"
    }
    val bg = when (tx.type) {
        "SALE" -> SaleColorBg
        "PURCHASE" -> PurchaseColorBg
        "EXPENSE" -> ExpenseColorBg
        "DISCOUNT", "PAYMENT_IN", "PAYMENT_OUT" -> ReportColorBg
        else -> StockColorBg
    }
    val fg = when (tx.type) {
        "SALE" -> SaleColorText
        "PURCHASE" -> PurchaseColorText
        "EXPENSE" -> ExpenseColorText
        "DISCOUNT", "PAYMENT_IN", "PAYMENT_OUT" -> ReportColorText
        else -> StockColorText
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tx_item_${tx.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, PolishBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(bg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = letter,
                        color = fg,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    val title = when (tx.type) {
                        "SALE" -> "Sale: ${tx.partyName.ifEmpty { "Walk-in retail" }}"
                        "PURCHASE" -> "Purchase: ${tx.partyName.ifEmpty { "Supplier" }}"
                        "EXPENSE" -> tx.description
                        "DISCOUNT" -> "Discount: ${tx.partyName.ifEmpty { "Storewide" }}"
                        "PAYMENT_IN" -> "Recv payment: ${tx.partyName}"
                        "PAYMENT_OUT" -> "Liab payment: ${tx.partyName}"
                        else -> tx.description
                    }
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishTextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val relativeTime = SimpleDateFormat("HH:mm - dd MMM", Locale.getDefault()).format(Date(tx.timestamp))
                    Text(
                        text = "${if(tx.type == "EXPENSE") "Expenses logged" else tx.description} • $relativeTime",
                        fontSize = 11.sp,
                        color = PolishTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val value = when (tx.type) {
                    "SALE" -> "+₹${String.format(Locale.getDefault(), "%,.0f", tx.netAmount)}"
                    "PURCHASE", "EXPENSE" -> "-₹${String.format(Locale.getDefault(), "%,.0f", tx.netAmount)}"
                    "DISCOUNT" -> "-₹${String.format(Locale.getDefault(), "%,.0f", tx.amount)}"
                    "PAYMENT_IN" -> "+₹${String.format(Locale.getDefault(), "%,.0f", tx.amount)}"
                    "PAYMENT_OUT" -> "-₹${String.format(Locale.getDefault(), "%,.0f", tx.amount)}"
                    else -> "Stock count"
                }
                val textColor = when (tx.type) {
                    "SALE", "PAYMENT_IN" -> PolishGreen
                    "PURCHASE", "EXPENSE", "PAYMENT_OUT", "DISCOUNT" -> PolishRed
                    else -> PolishTextDark
                }
                Text(
                    text = value,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = textColor
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (tx.discount > 0) {
                        Text(
                            text = "Disc: ₹${tx.discount.toInt()}",
                            fontSize = 10.sp,
                            color = PolishPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Reverse options",
                            tint = PolishTextSecondary,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { showMenu = !showMenu }
                        )
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Reverse Entry") },
                                onClick = {
                                    showMenu = false
                                    onReverse()
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Undo,
                                        contentDescription = "Undo Transaction",
                                        tint = PolishRed
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// SCREEN 2: ALL ITEMS / APPAREL CATALOGUE
// ==========================================
@Composable
fun ItemsListScreen(
    items: List<Item>,
    onAddNewItem: () -> Unit,
    onDeleteItem: (Item) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Fashion Stock Book",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextDark
                )
                Text(
                    text = "${items.size} Clothing items registered",
                    fontSize = 12.sp,
                    color = PolishTextSecondary
                )
            }
            Button(
                onClick = onAddNewItem,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
                modifier = Modifier.testTag("add_item_nav_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Item", fontWeight = FontWeight.Bold)
            }
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, PolishBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = "No items",
                            modifier = Modifier.size(54.dp),
                            tint = PolishPrimary.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "Catalog empty",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextDark
                        )
                        Text(
                            text = "Log pieces like Kurtis, Sarees, Suit material, with retail margins.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PolishTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onAddNewItem,
                            colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary)
                        ) {
                            Text("Create First Merchandise Item", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items) { item ->
                    var isExpanded by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isExpanded = !isExpanded }
                            .testTag("item_card_${item.id}"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, PolishBorder),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(PolishLightContainer, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Checkroom,
                                            contentDescription = "Clothes outline",
                                            tint = PolishPrimary
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = item.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PolishTextDark
                                        )
                                        Text(
                                            text = "${item.category} • SKU: ${item.code.ifEmpty { "N/A" }}",
                                            fontSize = 11.sp,
                                            color = PolishTextSecondary
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (item.quantity > 5) PurchaseColorBg else StockColorBg,
                                                RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${item.quantity} units",
                                            color = if (item.quantity > 5) PurchaseColorText else StockColorText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (item.quantity <= 5) {
                                        Text(
                                            "Needs Reorder",
                                            color = PolishRed,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }

                            if (isExpanded) {
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = PolishBorder.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Wholesale cost", fontSize = 10.sp, color = PolishTextSecondary)
                                        Text("₹${item.purchasePrice}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PolishRed)
                                    }
                                    Column {
                                        Text("Listing Price", fontSize = 10.sp, color = PolishTextSecondary)
                                        Text("₹${item.salePrice}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PolishGreen)
                                    }
                                    Column {
                                        Text("Gained margin", fontSize = 10.sp, color = PolishTextSecondary)
                                        val profit = item.salePrice - item.purchasePrice
                                        Text("₹$profit", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PolishPrimary)
                                    }
                                    IconButton(
                                        onClick = { onDeleteItem(item) },
                                        modifier = Modifier.testTag("delete_item_btn")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete clothing article", tint = PolishRed)
                                    }
                                }

                                if (item.description.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Specifications: ${item.description}",
                                        fontSize = 11.sp,
                                        color = PolishTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// SCREEN 3: PARTIES LEDGER
// ==========================================
@Composable
fun PartiesScreen(
    parties: List<Party>,
    onAddParty: () -> Unit,
    onDeleteParty: (Party) -> Unit
) {
    var partyFilter by remember { mutableStateOf("ALL") }

    val filteredParties = when (partyFilter) {
        "ALL" -> parties
        else -> parties.filter { it.type == partyFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Customer & Supplier ledger",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextDark
                )
                Text(
                    text = "Track Outstanding Debtors and supplier balances",
                    fontSize = 12.sp,
                    color = PolishTextSecondary
                )
            }
            Button(
                onClick = onAddParty,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
                modifier = Modifier.testTag("add_party_nav_btn")
            ) {
                Icon(Icons.Default.GroupAdd, contentDescription = "Add Party")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Party", fontWeight = FontWeight.Bold)
            }
        }

        // Filters tab
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val list = listOf("ALL", "DEBTOR", "CREDITOR", "CUSTOMER")
            list.forEach { filter ->
                val isSelected = partyFilter == filter
                Box(
                    modifier = Modifier
                        .clickable { partyFilter = filter }
                        .weight(1f)
                        .background(
                            if (isSelected) PolishPrimary else PolishBottomNav,
                            RoundedCornerShape(30)
                        )
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (filter == "ALL") "All Profiles" else if (filter == "DEBTOR") "Debtors" else if (filter == "CREDITOR") "Creditors" else "Customers",
                        color = if (isSelected) Color.White else PolishTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (filteredParties.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, PolishBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SupervisedUserCircle,
                            contentDescription = "Empty parties",
                            modifier = Modifier.size(54.dp),
                            tint = PolishPrimary.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "No Partner Profiles Found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextDark
                        )
                        Text(
                            text = "Add boutique suppliers, credit customers, or client records with phone books.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PolishTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredParties) { party ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("party_card_${party.id}"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, PolishBorder),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val pBg = when (party.type) {
                                    "DEBTOR" -> SaleColorBg
                                    "CREDITOR" -> StockColorBg
                                    else -> PartiesColorBg
                                }
                                val pFg = when (party.type) {
                                    "DEBTOR" -> SaleColorText
                                    "CREDITOR" -> StockColorText
                                    else -> PartiesColorText
                                }
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(pBg, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = party.name.take(2).uppercase(),
                                        color = pFg,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }

                                Column {
                                    Text(
                                        text = party.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PolishTextDark
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Phone, contentDescription = "Phone call", modifier = Modifier.size(10.dp), tint = PolishTextSecondary)
                                        Text(
                                            text = if (party.phoneNumber.isEmpty()) "No phone number added" else party.phoneNumber,
                                            fontSize = 11.sp,
                                            color = PolishTextSecondary
                                        )
                                    }
                                    Badge(
                                        containerColor = pBg,
                                        contentColor = pFg,
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Text(
                                            text = if (party.type == "DEBTOR") "Debtor (They Owe)" else if (party.type == "CREDITOR") "Creditor (We Owe)" else "Customer profile",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (party.type == "DEBTOR") "Out. balance" else if (party.type == "CREDITOR") "Liab. balance" else "Net record",
                                    fontSize = 9.sp,
                                    color = PolishTextSecondary
                                )
                                Text(
                                    text = "₹${String.format(Locale.getDefault(), "%,.0f", party.balance)}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (party.type == "DEBTOR") PolishGreen else if (party.type == "CREDITOR") PolishRed else PolishPrimary
                                )
                                IconButton(
                                    onClick = { onDeleteParty(party) },
                                    modifier = Modifier
                                        .size(24.dp)
                                        .testTag("delete_party_${party.id}")
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete contact card",
                                        tint = PolishRed.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// SCREEN 4: P&L REPORTS
// ==========================================
@Composable
fun ReportsScreen(
    transactions: List<Transaction>,
    items: List<Item>,
    parties: List<Party>
) {
    val totalSales = transactions.filter { it.type == "SALE" }.sumOf { it.amount }
    val totalPurchases = transactions.filter { it.type == "PURCHASE" }.sumOf { it.amount }
    val totalExpenses = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val totalDiscounts = transactions.filter { it.type == "DISCOUNT" || it.type == "SALE" }.sumOf { it.discount }
    
    val netSales = totalSales - totalDiscounts
    val netProfit = netSales - totalPurchases - totalExpenses

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Financial Statements",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextDark
                )
                Text(
                    text = "Pehnava Clothing boutique profit and loss registers",
                    fontSize = 12.sp,
                    color = PolishTextSecondary
                )
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pl_statement_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, PolishBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Income Statement",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishPrimary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    ReportMetricRow("Gross Retail Revenue", "₹$totalSales", PolishGreen)
                    ReportMetricRow("Less: Sales Discounts Given", "- ₹$totalDiscounts", PolishRed)
                    ReportMetricRow("Net Store Revenue", "₹$netSales", PolishGreen)
                    ReportMetricRow("Wholesale Apparel Cost (Purchases)", "- ₹$totalPurchases", PolishRed)
                    ReportMetricRow("Shop Administrative Expenses", "- ₹$totalExpenses", Color(0xFFE65100))

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = PolishBorder.copy(alpha = 0.5f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Net Boutique Profit",
                            fontWeight = FontWeight.Black,
                            color = PolishTextDark,
                            fontSize = 15.sp
                        )
                        Text(
                            "₹$netProfit",
                            color = if (netProfit >= 0) PolishGreen else PolishRed,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, PolishBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "Stock Valuation & Catalog Levels",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PolishTextDark
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val totalStockQty = items.sumOf { it.quantity }
                    val assetValue = items.sumOf { it.quantity * it.purchasePrice }
                    val retailValue = items.sumOf { it.quantity * it.salePrice }

                    ReportMetricRow("Total Stock pieces on Hand", "$totalStockQty pcs", PolishPrimary)
                    ReportMetricRow("Stock Asset Value (Wholesale Cost)", "₹$assetValue", PolishPrimary)
                    ReportMetricRow("Target Retail Selling Value", "₹$retailValue", PolishGreen)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, PolishBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "Outstanding Credit Ledger Summary",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PolishTextDark
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val debtorsOutstanding = parties.filter { it.type == "DEBTOR" }.sumOf { it.balance }
                    val creditorsOutstanding = parties.filter { it.type == "CREDITOR" }.sumOf { it.balance }

                    ReportMetricRow("Receivable Debtors Owe Us", "₹$debtorsOutstanding", PolishGreen)
                    ReportMetricRow("Payable Creditors We Owe", "₹$creditorsOutstanding", PolishRed)
                }
            }
        }

        item {
            Text(
                "Full Statement Logs",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PolishTextDark
            )
        }

        if (transactions.isEmpty()) {
            item {
                Text(
                    "No historic statements archived",
                    fontSize = 11.sp,
                    color = PolishTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            items(transactions) { tx ->
                TransactionRowItem(tx = tx, onReverse = {})
            }
        }
    }
}

@Composable
fun ReportMetricRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = PolishTextSecondary,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}


// ==========================================
// SECTOR: FORMS COMPOSABLES
// ==========================================

// 1. ADD ITEM FORM
@Composable
fun AddItemForm(
    onSave: (String, String, String, Double, Double, Int, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Casual Wear") }
    var purchasePrice by remember { mutableStateOf("") }
    var salePrice by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val categories = listOf("Casual Wear", "Ethnic Wear", "Bridal Wear", "Formal Wear", "Accessories", "Fabrics")
    var categoryExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Apparel Item Name* (e.g. Saree, Kurti)") },
            modifier = Modifier.fillMaxWidth().testTag("add_item_name_input"),
            shape = RoundedCornerShape(12.dp)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("SKU / Barcode") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )

            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = {
                        IconButton(onClick = { categoryExpanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().clickable { categoryExpanded = true },
                    shape = RoundedCornerShape(12.dp)
                )
                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = purchasePrice,
                onValueChange = { purchasePrice = it },
                label = { Text("Purchase Price (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).testTag("add_item_pprice_input"),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = salePrice,
                onValueChange = { salePrice = it },
                label = { Text("Listing Price (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).testTag("add_item_sprice_input"),
                shape = RoundedCornerShape(12.dp)
            )
        }

        OutlinedTextField(
            value = quantity,
            onValueChange = { quantity = it },
            label = { Text("Starting Stock Count (pcs)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("add_item_qty_input"),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Specifications (e.g. Silk, Cotton, Supplier info)") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                onSave(
                    name,
                    code,
                    category,
                    purchasePrice.toDoubleOrNull() ?: 0.0,
                    salePrice.toDoubleOrNull() ?: 0.0,
                    quantity.toIntOrNull() ?: 0,
                    description
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_item_button"),
            colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Save Closet apparel", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

// 2. ADD PARTY FORM
@Composable
fun AddPartyForm(
    onSave: (String, String, String, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("DEBTOR") }
    var balance by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Contact Full Name*") },
            modifier = Modifier.fillMaxWidth().testTag("add_party_name"),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Phone Number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Text("Profile Type Designation", fontWeight = FontWeight.Bold, fontSize = 13.sp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val types = listOf("DEBTOR", "CREDITOR", "CUSTOMER")
            types.forEach { partyType ->
                val isSelected = type == partyType
                Box(
                    modifier = Modifier
                        .clickable { type = partyType }
                        .weight(1f)
                        .background(
                            if (isSelected) PolishPrimary else PolishBottomNav,
                            RoundedCornerShape(10.dp)
                        )
                        .border(1.dp, if (isSelected) PolishPrimary else PolishBorder, RoundedCornerShape(10.dp))
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (partyType == "DEBTOR") "Debtor (They owe)" else if (partyType == "CREDITOR") "Supplier (We owe)" else "Standard Client",
                        color = if (isSelected) Color.White else PolishTextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        OutlinedTextField(
            value = balance,
            onValueChange = { balance = it },
            label = { Text("Starting Outstanding Balance (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("add_party_balance"),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                onSave(
                    name,
                    phoneNumber,
                    type,
                    balance.toDoubleOrNull() ?: 0.0
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_party_button"),
            colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Register Partner profile", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}


@androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
@Composable
fun CameraPreview(
    onBarcodeScanned: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val executor = ContextCompat.getMainExecutor(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                val barcodeScanner = BarcodeScanning.getClient()

                imageAnalysis.setAnalyzer(executor) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage != null) {
                        val image = InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.imageInfo.rotationDegrees
                        )
                        barcodeScanner.process(image)
                            .addOnSuccessListener { barcodes ->
                                for (barcode in barcodes) {
                                    val rawValue = barcode.rawValue
                                    if (!rawValue.isNullOrEmpty()) {
                                        onBarcodeScanned(rawValue)
                                        break
                                    }
                                }
                            }
                            .addOnCompleteListener {
                                imageProxy.close()
                            }
                    } else {
                        imageProxy.close()
                    }
                }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, executor)

            previewView
        },
        modifier = modifier
    )
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun BarcodeScannerDialog(
    items: List<Item>,
    onItemSelected: (Item) -> Unit,
    onDismiss: () -> Unit
) {
    var manualCode by remember { mutableStateOf("") }
    val filteredItems = remember(manualCode, items) {
        if (manualCode.isEmpty()) {
            items.filter { it.code.isNotEmpty() }
        } else {
            items.filter { it.code.contains(manualCode, ignoreCase = true) || it.name.contains(manualCode, ignoreCase = true) }
        }
    }

    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val scanLineOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 180f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_offset"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = PolishTextSecondary)
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.QrCode, contentDescription = null, tint = PolishPrimary)
                Text(
                    "Pehnava Barcode Scanner",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = PolishTextDark
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(240.dp, 200.dp)
                        .background(Color(0xFF1E1E24), RoundedCornerShape(16.dp))
                        .border(2.dp, PolishPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (cameraPermissionState.status.isGranted) {
                        CameraPreview(
                            onBarcodeScanned = { barcodeVal ->
                                val barcodeClean = barcodeVal.trim()
                                manualCode = barcodeClean
                                items.find { it.code.trim().equals(barcodeClean, ignoreCase = true) }?.let { matched ->
                                    onItemSelected(matched)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Camera permission is required to scan barcodes",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { cameraPermissionState.launchPermissionRequest() },
                                colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Grant Permission", fontSize = 11.sp)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .offset(y = scanLineOffset.dp)
                            .background(PolishRed)
                    )

                    Box(
                        modifier = Modifier
                            .size(160.dp, 100.dp)
                            .align(Alignment.Center)
                            .border(2.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    )

                    Text(
                        text = if (cameraPermissionState.status.isGranted) "Point camera at clothing tag / barcode" else "Camera disabled",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    )
                }

                Text(
                    text = "Detecting barcodes in real-time or select / search manually below",
                    fontSize = 11.sp,
                    color = PolishTextSecondary,
                    textAlign = TextAlign.Center,
                )

                OutlinedTextField(
                    value = manualCode,
                    onValueChange = { input -> 
                        manualCode = input
                        items.find { it.code.trim().equals(input.trim(), ignoreCase = true) }?.let { matched ->
                            onItemSelected(matched)
                        }
                    },
                    label = { Text("Search Item or Type/Paste Barcode SKU") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PolishPrimary) },
                    trailingIcon = {
                        if (manualCode.isNotEmpty()) {
                            IconButton(onClick = { manualCode = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Matched Apparel Stock (${filteredItems.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = PolishTextDark
                    )

                    if (filteredItems.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = PolishBackground),
                            border = BorderStroke(1.dp, PolishBorder.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "No items match that SKU/name. Please add barcode code to items in the Stock Book first.",
                                fontSize = 11.sp,
                                modifier = Modifier.padding(12.dp),
                                color = PolishTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        filteredItems.forEach { item ->
                            Card(
                                onClick = { onItemSelected(item) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("scan_select_item_${item.id}"),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, PolishBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = PolishTextDark
                                        )
                                        Text(
                                            text = "SKU: ${item.code} | Stock: ${item.quantity} units",
                                            fontSize = 10.sp,
                                            color = PolishTextSecondary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(PolishLightContainer, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "₹${item.salePrice}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = PolishPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = PolishBackground
    )
}


// 3. MAKE SALE FORM
@Composable
fun MakeSaleForm(
    items: List<Item>,
    parties: List<Party>,
    onSave: (Item, Int, Double, Double, Party?, String) -> Unit
) {
    var selectedItemId by remember { mutableStateOf(0) }
    var selectedItemPrice by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var discount by remember { mutableStateOf("0") }
    var selectedPartyId by remember { mutableStateOf<Int?>(null) }
    var description by remember { mutableStateOf("") }

    var itemsMenuExpanded by remember { mutableStateOf(false) }
    var partiesMenuExpanded by remember { mutableStateOf(false) }
    var showScannerDialog by remember { mutableStateOf(false) }

    val selectedItem = items.find { it.id == selectedItemId }
    val selectedParty = parties.find { it.id == selectedPartyId }

    LaunchedEffect(selectedItem) {
        selectedItem?.let {
            selectedItemPrice = it.salePrice.toString()
        }
    }

    if (showScannerDialog) {
        BarcodeScannerDialog(
            items = items,
            onItemSelected = { item ->
                selectedItemId = item.id
                showScannerDialog = false
            },
            onDismiss = { showScannerDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Select Apparel Item*", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = selectedItem?.name ?: "Click to choose clothing product",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().clickable { itemsMenuExpanded = true }.testTag("choose_item_btn"),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        IconButton(onClick = { itemsMenuExpanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown")
                        }
                    }
                )
                DropdownMenu(
                    expanded = itemsMenuExpanded,
                    onDismissRequest = { itemsMenuExpanded = false }
                ) {
                    items.forEach { item ->
                        DropdownMenuItem(
                            text = { Text("${item.name} (Stock: ${item.quantity} | ₹${item.salePrice})") },
                            onClick = {
                                selectedItemId = item.id
                                itemsMenuExpanded = false
                            }
                        )
                    }
                }
            }

            IconButton(
                onClick = { showScannerDialog = true },
                modifier = Modifier
                    .size(56.dp)
                    .background(PolishLightContainer, RoundedCornerShape(12.dp))
                    .border(1.dp, PolishBorder, RoundedCornerShape(12.dp))
                    .testTag("scan_barcode_sale_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode,
                    contentDescription = "Scan apparel barcode",
                    tint = PolishPrimary
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it },
                label = { Text("Quantity Sold") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).testTag("sale_qty_input"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = selectedItemPrice,
                onValueChange = { selectedItemPrice = it },
                label = { Text("Sale Price (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        OutlinedTextField(
            value = discount,
            onValueChange = { discount = it },
            label = { Text("Discount Deducted (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("sale_discount_input"),
            shape = RoundedCornerShape(12.dp)
        )

        // Customer Selection
        Text("Customer Profile Ledger (Optional)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedParty?.name ?: "Walk-in Retail Customer",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth().clickable { partiesMenuExpanded = true },
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { partiesMenuExpanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown")
                    }
                }
            )
            DropdownMenu(
                expanded = partiesMenuExpanded,
                onDismissRequest = { partiesMenuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Walk-in Retail Customer") },
                    onClick = {
                        selectedPartyId = null
                        partiesMenuExpanded = false
                    }
                )
                parties.forEach { party ->
                    DropdownMenuItem(
                        text = { Text("${party.name} (${party.type})") },
                        onClick = {
                            selectedPartyId = party.id
                            partiesMenuExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Sale remarks (payment medium details etc)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        // Receipt calculation
        val finalPrice = selectedItemPrice.toDoubleOrNull() ?: 0.0
        val finalQty = quantity.toIntOrNull() ?: 1
        val finalSubtotal = finalPrice * finalQty
        val finalDiscount = discount.toDoubleOrNull() ?: 0.0
        val finalNetTotal = maxOf(0.0, finalSubtotal - finalDiscount)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SaleColorBg.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Boutique invoicing summary", fontSize = 10.sp, color = SaleColorText, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtotal", fontSize = 12.sp)
                    Text("₹$finalSubtotal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Discounts Given", fontSize = 12.sp)
                    Text("- ₹$finalDiscount", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PolishRed)
                }
                HorizontalDivider(color = PolishBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Invoice Net Total", fontSize = 14.sp, fontWeight = FontWeight.Black)
                    Text("₹$finalNetTotal", fontSize = 16.sp, fontWeight = FontWeight.Black, color = PolishGreen)
                }
            }
        }

        Button(
            onClick = {
                selectedItem?.let {
                    onSave(
                        it,
                        finalQty,
                        finalPrice,
                        finalDiscount,
                        selectedParty,
                        description
                    )
                }
            },
            enabled = selectedItem != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_sale_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Complete Invoice Sale", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}


// 4. MAKE PURCHASE FORM
@Composable
fun MakePurchaseForm(
    items: List<Item>,
    parties: List<Party>,
    onSave: (Item, Int, Double, Party?, String) -> Unit
) {
    var selectedItemId by remember { mutableStateOf(0) }
    var selectedItemCost by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("10") }
    var selectedPartyId by remember { mutableStateOf<Int?>(null) }
    var description by remember { mutableStateOf("") }

    var itemsMenuExpanded by remember { mutableStateOf(false) }
    var partiesMenuExpanded by remember { mutableStateOf(false) }
    var showScannerDialog by remember { mutableStateOf(false) }

    val selectedItem = items.find { it.id == selectedItemId }
    val selectedParty = parties.find { it.id == selectedPartyId }

    LaunchedEffect(selectedItem) {
        selectedItem?.let {
            selectedItemCost = it.purchasePrice.toString()
        }
    }

    if (showScannerDialog) {
        BarcodeScannerDialog(
            items = items,
            onItemSelected = { item ->
                selectedItemId = item.id
                showScannerDialog = false
            },
            onDismiss = { showScannerDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Select Apparel Item*", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = selectedItem?.name ?: "Select product from stock",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().clickable { itemsMenuExpanded = true }.testTag("purchase_item_btn"),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        IconButton(onClick = { itemsMenuExpanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown")
                        }
                    }
                )
                DropdownMenu(
                    expanded = itemsMenuExpanded,
                    onDismissRequest = { itemsMenuExpanded = false }
                ) {
                    items.forEach { item ->
                        DropdownMenuItem(
                            text = { Text("${item.name} (Wholesale cost: ₹${item.purchasePrice})") },
                            onClick = {
                                selectedItemId = item.id
                                itemsMenuExpanded = false
                            }
                        )
                    }
                }
            }

            IconButton(
                onClick = { showScannerDialog = true },
                modifier = Modifier
                    .size(56.dp)
                    .background(PolishLightContainer, RoundedCornerShape(12.dp))
                    .border(1.dp, PolishBorder, RoundedCornerShape(12.dp))
                    .testTag("scan_barcode_purchase_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode,
                    contentDescription = "Scan apparel barcode",
                    tint = PolishPrimary
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it },
                label = { Text("Quantity Bought") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).testTag("purchase_qty_input"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = selectedItemCost,
                onValueChange = { selectedItemCost = it },
                label = { Text("Cost Price (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Supplier
        Text("Select Supplier / Creditor*", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedParty?.name ?: "Click to choose Supplier link",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth().clickable { partiesMenuExpanded = true },
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { partiesMenuExpanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown")
                    }
                }
            )
            DropdownMenu(
                expanded = partiesMenuExpanded,
                onDismissRequest = { partiesMenuExpanded = false }
            ) {
                parties.forEach { supplier ->
                    DropdownMenuItem(
                        text = { Text("${supplier.name} (${supplier.type})") },
                        onClick = {
                            selectedPartyId = supplier.id
                            partiesMenuExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Purchase notes (e.g. consignment number)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        val finalCost = selectedItemCost.toDoubleOrNull() ?: 0.0
        val finalQty = quantity.toIntOrNull() ?: 1
        val finalBill = finalCost * finalQty

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = PurchaseColorBg.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total Consignment Cost", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("₹$finalBill", fontWeight = FontWeight.Black, color = PolishRed, fontSize = 16.sp)
            }
        }

        Button(
            onClick = {
                selectedItem?.let {
                    onSave(
                        it,
                        finalQty,
                        finalCost,
                        selectedParty,
                        description
                    )
                }
            },
            enabled = selectedItem != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_purchase_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Receive Consignment Stock", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}


// 5. ADJUST STOCK FORM
@Composable
fun AdjustStockForm(
    items: List<Item>,
    onSave: (Item, Int, Boolean) -> Unit
) {
    var selectedItemId by remember { mutableStateOf(0) }
    var quantity by remember { mutableStateOf("") }
    var isTallyMode by remember { mutableStateOf(true) }

    var itemsMenuExpanded by remember { mutableStateOf(false) }
    val selectedItem = items.find { it.id == selectedItemId }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Select Clothing item*", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedItem?.name ?: "Click to choose clothing product",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth().clickable { itemsMenuExpanded = true }.testTag("adjust_stock_item_btn"),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { itemsMenuExpanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown")
                    }
                }
            )
            DropdownMenu(
                expanded = itemsMenuExpanded,
                onDismissRequest = { itemsMenuExpanded = false }
            ) {
                items.forEach { item ->
                    DropdownMenuItem(
                        text = { Text("${item.name} (Current: ${item.quantity} pcs)") },
                        onClick = {
                            selectedItemId = item.id
                            itemsMenuExpanded = false
                        }
                    )
                }
            }
        }

        Text("Operation Type", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .clickable { isTallyMode = true }
                    .weight(1f)
                    .background(
                        if (isTallyMode) PolishPrimary else PolishBottomNav,
                        RoundedCornerShape(10.dp)
                    )
                    .border(1.dp, if (isTallyMode) PolishPrimary else PolishBorder, RoundedCornerShape(10.dp))
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tally Stock (Set Exact)",
                    color = if (isTallyMode) Color.White else PolishTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .clickable { isTallyMode = false }
                    .weight(1f)
                    .background(
                        if (!isTallyMode) PolishPrimary else PolishBottomNav,
                        RoundedCornerShape(10.dp)
                    )
                    .border(1.dp, if (!isTallyMode) PolishPrimary else PolishBorder, RoundedCornerShape(10.dp))
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Add Stock (Increase)",
                    color = if (!isTallyMode) Color.White else PolishTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedTextField(
            value = quantity,
            onValueChange = { quantity = it },
            label = { Text(if (isTallyMode) "Set Exact count (pcs)*" else "Number of pieces to add*") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("adjust_stock_qty_input"),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                selectedItem?.let {
                    onSave(
                        it,
                        quantity.toIntOrNull() ?: 0,
                        isTallyMode
                    )
                }
            },
            enabled = selectedItem != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_adjust_stock_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Adjust boutique inventory levels", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}


// 6. ADD EXPENSE FORM
@Composable
fun AddExpenseForm(
    onSave: (String, String, Double) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Rent") }

    var dropdownExpanded by remember { mutableStateOf(false) }
    val categories = listOf("Rent", "Electricity / Utilities", "Staff Salaries", "Tea & Snacks", "Transit", "Visual advertising", "Miscellaneous")

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Expense Details* (e.g. June Office Rent)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Expense Cost (₹)*") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("add_expense_amt_input"),
            shape = RoundedCornerShape(12.dp)
        )

        Text("Expense Category*", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth().clickable { dropdownExpanded = true },
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { dropdownExpanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown")
                    }
                }
            )
            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false }
            ) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = {
                            category = cat
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                onSave(
                    title,
                    category,
                    amount.toDoubleOrNull() ?: 0.0
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_expense_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Save Shop Expense Item", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}


// 7. STANDALONE STORE DISCOUNT FORM
@Composable
fun StandaloneDiscountForm(
    parties: List<Party>,
    onSave: (Double, Party?, String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var selectedPartyId by remember { mutableStateOf<Int?>(null) }
    var notes by remember { mutableStateOf("") }

    var partiesMenuExpanded by remember { mutableStateOf(false) }
    val selectedParty = parties.find { it.id == selectedPartyId }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Discount Amount (₹)*") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Text("Link customer ledger (Optional)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedParty?.name ?: "Storewide General Discount",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth().clickable { partiesMenuExpanded = true },
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { partiesMenuExpanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown")
                    }
                }
            )
            DropdownMenu(
                expanded = partiesMenuExpanded,
                onDismissRequest = { partiesMenuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Storewide General Discount") },
                    onClick = {
                        selectedPartyId = null
                        partiesMenuExpanded = false
                    }
                )
                parties.forEach { party ->
                    DropdownMenuItem(
                        text = { Text("${party.name} (${party.type})") },
                        onClick = {
                            selectedPartyId = party.id
                            partiesMenuExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Discount promo descriptions (e.g. Diwali Gift coupon)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                onSave(
                    amount.toDoubleOrNull() ?: 0.0,
                    selectedParty,
                    notes
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Issue Storewide Coupon/Discount", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}


// 8. LEDGER PAYMENT RECONCILATION FORM
@Composable
fun LedgerPaymentForm(
    parties: List<Party>,
    onSave: (Party, Double) -> Unit
) {
    var selectedPartyId by remember { mutableStateOf(0) }
    var amount by remember { mutableStateOf("") }

    var partiesMenuExpanded by remember { mutableStateOf(false) }
    val selectedParty = parties.find { it.id == selectedPartyId }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Select Debtor / Supplier to Clear*", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedParty?.name ?: "Click to choose Party contact",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth().clickable { partiesMenuExpanded = true }.testTag("payment_party_btn"),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { partiesMenuExpanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown")
                    }
                }
            )
            DropdownMenu(
                expanded = partiesMenuExpanded,
                onDismissRequest = { partiesMenuExpanded = false }
            ) {
                parties.forEach { party ->
                    DropdownMenuItem(
                        text = { Text("${party.name} (${party.type} | Current: ₹${party.balance})") },
                        onClick = {
                            selectedPartyId = party.id
                            partiesMenuExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Payment/Settlement Amount (₹)*") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("payment_amt_input"),
            shape = RoundedCornerShape(12.dp)
        )

        if (selectedParty != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ReportColorBg.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val originalBal = selectedParty.balance
                    val payAmt = amount.toDoubleOrNull() ?: 0.0
                    val finalBal = maxOf(0.0, originalBal - payAmt)

                    Text("Reconciliation ledger", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PolishPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Current Balance", fontSize = 12.sp)
                        Text("₹$originalBal", fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Settlement payment", fontSize = 12.sp)
                        Text("- ₹$payAmt", fontSize = 12.sp, color = PolishGreen, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(color = PolishBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("New remaining balance", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("₹$finalBal", fontSize = 14.sp, fontWeight = FontWeight.Black, color = PolishPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                selectedParty?.let {
                    onSave(
                        it,
                        amount.toDoubleOrNull() ?: 0.0
                    )
                }
            },
            enabled = selectedParty != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_payment_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Reconcile ledger balance", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}
