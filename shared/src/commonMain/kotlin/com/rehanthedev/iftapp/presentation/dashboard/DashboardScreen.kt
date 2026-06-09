package com.rehanthedev.iftapp.presentation.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.SpaceDashboard
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.SpaceDashboard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rehanthedev.iftapp.domain.model.AccountCategory
import com.rehanthedev.iftapp.domain.model.FinanceAccount
import com.rehanthedev.iftapp.domain.model.FinanceTransaction
import com.rehanthedev.iftapp.domain.model.InsightTone
import com.rehanthedev.iftapp.domain.model.SavingsGoal
import com.rehanthedev.iftapp.domain.model.ShariahStatus
import com.rehanthedev.iftapp.domain.model.TransactionType
import com.rehanthedev.iftapp.ui.theme.trackerBackgroundBrush
import com.rehanthedev.iftapp.ui.theme.trackerHeroBrush

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onSaveAccount: (AccountEditorInput) -> Unit,
    onDeleteAccount: (String) -> Unit,
    onSaveTransaction: (TransactionEditorInput) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onSaveGoal: (GoalEditorInput) -> Unit,
    onDeleteGoal: (String) -> Unit,
) {
    var selectedSection by remember { mutableStateOf(DashboardSection.OVERVIEW) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(trackerBackgroundBrush())
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .padding(bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            HeaderBlock()
            HeroSummary(summary = state.summary)
            when (selectedSection) {
                DashboardSection.OVERVIEW -> OverviewSection(state)
                DashboardSection.ACCOUNTS -> AccountsSection(state, onSaveAccount, onDeleteAccount)
                DashboardSection.ACTIVITY -> ActivitySection(state, onSaveTransaction, onDeleteTransaction)
                DashboardSection.GOALS -> GoalsSection(state, onSaveGoal, onDeleteGoal)
            }
            ProductRoadmapNote(state.roadmap)
            Text(
                text = "Previewing shared UI on ${state.platformName}.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        FloatingBottomNavigation(
            selected = selectedSection,
            onSectionSelected = { selectedSection = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 18.dp),
        )
    }
}

@Composable
private fun HeaderBlock() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Islamic Finance Tracker",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Track halal assets, watch compliance risk, and keep zakat and family goals visible in one place.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HeroSummary(summary: com.rehanthedev.iftapp.domain.model.DashboardSummary) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .background(trackerHeroBrush())
                .fillMaxWidth()
                .padding(22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Net worth",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.84f),
                    )
                    Text(
                        text = formatMoney(summary.netWorth),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                MetricRow(
                    leftLabel = "Halal assets",
                    leftValue = formatMoney(summary.halalAssets),
                    rightLabel = "Monthly surplus",
                    rightValue = formatMoney(summary.monthlySurplus, showPlus = true),
                    labelColor = Color.White.copy(alpha = 0.7f),
                    valueColor = Color.White,
                )
                MetricRow(
                    leftLabel = "Liabilities",
                    leftValue = formatMoney(summary.totalLiabilities),
                    rightLabel = "Est. annual zakat",
                    rightValue = formatMoney(summary.estimatedZakat),
                    labelColor = Color.White.copy(alpha = 0.7f),
                    valueColor = Color.White,
                )
            }
        }
    }
}

@Composable
private fun MetricRow(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
    labelColor: Color,
    valueColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MetricCell(
            label = leftLabel,
            value = leftValue,
            labelColor = labelColor,
            valueColor = valueColor,
            modifier = Modifier.weight(1f),
        )
        MetricCell(
            label = rightLabel,
            value = rightValue,
            labelColor = labelColor,
            valueColor = valueColor,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MetricCell(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
        )
    }
}

@Composable
private fun FloatingBottomNavigation(
    selected: DashboardSection,
    onSectionSelected: (DashboardSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dockShape = RoundedCornerShape(38.dp)
    val dockContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    val dockBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
    val selectedBubbleColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.96f)
    val selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
    val unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = dockShape,
        color = dockContainerColor.copy(alpha = 0.88f),
        shadowElevation = 18.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(width = 1.dp, color = dockBorderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DashboardSection.entries.forEach { section ->
                val selectedState = section == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(dockShape)
                        .clickable { onSectionSelected(section) }
                        .padding(horizontal = 2.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .clip(dockShape)
                            .background(if (selectedState) selectedBubbleColor else Color.Transparent)
                            .fillMaxWidth()
                            .padding(
                                horizontal = if (selectedState) 6.dp else 4.dp,
                                vertical = if (selectedState) 7.dp else 6.dp,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        NavigationGlyph(
                            section = section,
                            selected = selectedState,
                            tint = if (selectedState) selectedContentColor else unselectedContentColor,
                            modifier = Modifier.size(if (selectedState) 24.dp else 22.dp),
                        )
                        Text(
                            text = section.label,
                            fontSize = 11.sp,
                            lineHeight = 11.sp,
                            fontWeight = if (selectedState) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selectedState) selectedContentColor else unselectedContentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationGlyph(
    section: DashboardSection,
    selected: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val icon = when (section) {
        DashboardSection.OVERVIEW -> {
            if (selected) Icons.Filled.SpaceDashboard else Icons.Outlined.SpaceDashboard
        }
        DashboardSection.ACCOUNTS -> {
            if (selected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
        }
        DashboardSection.ACTIVITY -> {
            if (selected) Icons.Filled.BarChart else Icons.Outlined.BarChart
        }
        DashboardSection.GOALS -> {
            if (selected) Icons.Filled.Flag else Icons.Outlined.Flag
        }
    }

    Icon(
        imageVector = icon,
        contentDescription = section.label,
        tint = tint,
        modifier = modifier,
    )
}

@Composable
private fun OverviewSection(state: DashboardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        BalanceHealthCard(summary = state.summary)
        InsightFeed(state.insights)
    }
}

@Composable
private fun BalanceHealthCard(summary: com.rehanthedev.iftapp.domain.model.DashboardSummary) {
    val halalRatio = if (summary.totalAssets > 0.0) {
        (summary.halalAssets / summary.totalAssets).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    SectionCard(title = "Health snapshot", subtitle = "Quick ratios that matter for Islamic money management.") {
        ProgressMetric(
            label = "Halal asset ratio",
            progress = halalRatio,
            trailing = percent(halalRatio),
            accent = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(14.dp))
        ProgressMetric(
            label = "Savings rate",
            progress = summary.savingsRate.toFloat().coerceIn(0f, 1f),
            trailing = percent(summary.savingsRate.toFloat()),
            accent = MaterialTheme.colorScheme.secondary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        Spacer(modifier = Modifier.height(16.dp))
        MetricRow(
            leftLabel = "Reviewed assets",
            leftValue = formatMoney(summary.reviewAssets),
            rightLabel = "Charity outflow",
            rightValue = formatMoney(summary.charityOutflow),
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            valueColor = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ProgressMetric(
    label: String,
    progress: Float,
    trailing: String,
    accent: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = trailing,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

@Composable
private fun InsightFeed(insights: List<com.rehanthedev.iftapp.domain.model.TrackerInsight>) {
    SectionCard(title = "Shariah-aware insights", subtitle = "Simple prompts you can turn into product rules later.") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            insights.forEach { insight ->
                val palette = insightPalette(insight.tone)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.background)
                        .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = insight.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.text,
                        )
                        Text(
                            text = insight.detail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.text.copy(alpha = 0.88f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountsSection(
    state: DashboardUiState,
    onSaveAccount: (AccountEditorInput) -> Unit,
    onDeleteAccount: (String) -> Unit,
) {
    var editor by remember { mutableStateOf(AccountEditorInput()) }

    SectionCard(
        title = "Accounts",
        subtitle = "Create, edit, and remove balances while keeping compliance status visible.",
    ) {
        CrudEditorCard(
            title = if (editor.isEditing) "Edit account" else "Add account",
            supportingText = "Changes write straight into the local tracker store and refresh the dashboard totals immediately.",
            saveLabel = if (editor.isEditing) "Update account" else "Create account",
            saveEnabled = editor.canSave,
            onSave = {
                onSaveAccount(editor)
                editor = AccountEditorInput()
            },
            onCancel = if (editor != AccountEditorInput()) {
                { editor = AccountEditorInput() }
            } else {
                null
            },
        ) {
            OutlinedTextField(
                value = editor.name,
                onValueChange = { editor = editor.copy(name = it) },
                label = { Text("Account name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = editor.balance,
                onValueChange = { editor = editor.copy(balance = it) },
                label = { Text("Balance") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            ChoiceChipRow(
                label = "Category",
                options = AccountCategory.entries,
                selected = editor.category,
                optionLabel = { it.displayLabel() },
                onSelected = { editor = editor.copy(category = it) },
            )
            ChoiceChipRow(
                label = "Shariah status",
                options = ShariahStatus.entries,
                selected = editor.shariahStatus,
                optionLabel = { it.displayLabel() },
                onSelected = { editor = editor.copy(shariahStatus = it) },
            )
            OutlinedTextField(
                value = editor.note,
                onValueChange = { editor = editor.copy(note = it) },
                label = { Text("Note") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

        if (state.accounts.isEmpty()) {
            EmptyCollectionHint("No accounts yet. Add one above to start tracking balances.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                state.accounts.forEach { account ->
                    AccountRow(
                        account = account,
                        onEdit = { editor = account.toEditorInput() },
                        onDelete = {
                            if (editor.id == account.id) editor = AccountEditorInput()
                            onDeleteAccount(account.id)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountRow(
    account: FinanceAccount,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = accountPalette(account.shariahStatus)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(96.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(palette.border),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = account.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = account.category.displayLabel(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ComplianceBadge(account.shariahStatus)
                }
                Text(
                    text = formatMoney(account.balance),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = account.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        EntityActionRow(onEdit = onEdit, onDelete = onDelete)
    }
}

@Composable
private fun ComplianceBadge(status: ShariahStatus) {
    val palette = accountPalette(status)
    Surface(
        color = palette.background,
        shape = RoundedCornerShape(99.dp),
    ) {
        Text(
            text = when (status) {
                ShariahStatus.HALAL -> "Halal"
                ShariahStatus.REVIEW -> "Review"
                ShariahStatus.ACTION_REQUIRED -> "Action"
            },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = palette.text,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun ActivitySection(
    state: DashboardUiState,
    onSaveTransaction: (TransactionEditorInput) -> Unit,
    onDeleteTransaction: (String) -> Unit,
) {
    var editor by remember { mutableStateOf(TransactionEditorInput()) }

    SectionCard(
        title = "Recent activity",
        subtitle = "Create, correct, or remove income, expense, charity, and transfer entries.",
    ) {
        CrudEditorCard(
            title = if (editor.isEditing) "Edit transaction" else "Add transaction",
            supportingText = "Amounts stay positive in storage. The transaction type controls whether the UI shows it as inflow or outflow.",
            saveLabel = if (editor.isEditing) "Update transaction" else "Create transaction",
            saveEnabled = editor.canSave,
            onSave = {
                onSaveTransaction(editor)
                editor = TransactionEditorInput()
            },
            onCancel = if (editor != TransactionEditorInput()) {
                { editor = TransactionEditorInput() }
            } else {
                null
            },
        ) {
            OutlinedTextField(
                value = editor.title,
                onValueChange = { editor = editor.copy(title = it) },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = editor.amount,
                onValueChange = { editor = editor.copy(amount = it) },
                label = { Text("Amount") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            ChoiceChipRow(
                label = "Type",
                options = TransactionType.entries,
                selected = editor.type,
                optionLabel = { it.displayLabel() },
                onSelected = { editor = editor.copy(type = it) },
            )
            OutlinedTextField(
                value = editor.categoryLabel,
                onValueChange = { editor = editor.copy(categoryLabel = it) },
                label = { Text("Category") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = editor.accountName,
                onValueChange = { editor = editor.copy(accountName = it) },
                label = { Text("Account name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = editor.dateLabel,
                onValueChange = { editor = editor.copy(dateLabel = it) },
                label = { Text("Date label") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

        if (state.transactions.isEmpty()) {
            EmptyCollectionHint("No activity yet. Add a transaction above to populate cash movement.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.transactions.forEach { transaction ->
                    TransactionRow(
                        transaction = transaction,
                        onEdit = { editor = transaction.toEditorInput() },
                        onDelete = {
                            if (editor.id == transaction.id) editor = TransactionEditorInput()
                            onDeleteTransaction(transaction.id)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(
    transaction: FinanceTransaction,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${transaction.dateLabel}  |  ${transaction.categoryLabel}  |  ${transaction.accountName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = transactionAmountLabel(transaction),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = transactionAmountColor(transaction.type),
            )
        }
        EntityActionRow(onEdit = onEdit, onDelete = onDelete)
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    }
}

@Composable
private fun GoalsSection(
    state: DashboardUiState,
    onSaveGoal: (GoalEditorInput) -> Unit,
    onDeleteGoal: (String) -> Unit,
) {
    var editor by remember { mutableStateOf(GoalEditorInput()) }

    SectionCard(
        title = "Goals",
        subtitle = "Create, adjust, or remove buckets for security, obligation, and long-term planning.",
    ) {
        CrudEditorCard(
            title = if (editor.isEditing) "Edit goal" else "Add goal",
            supportingText = "Goal progress bars update as soon as the saved and target amounts change.",
            saveLabel = if (editor.isEditing) "Update goal" else "Create goal",
            saveEnabled = editor.canSave,
            onSave = {
                onSaveGoal(editor)
                editor = GoalEditorInput()
            },
            onCancel = if (editor != GoalEditorInput()) {
                { editor = GoalEditorInput() }
            } else {
                null
            },
        ) {
            OutlinedTextField(
                value = editor.title,
                onValueChange = { editor = editor.copy(title = it) },
                label = { Text("Goal title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = editor.targetAmount,
                onValueChange = { editor = editor.copy(targetAmount = it) },
                label = { Text("Target amount") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = editor.currentAmount,
                onValueChange = { editor = editor.copy(currentAmount = it) },
                label = { Text("Current amount") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = editor.deadlineLabel,
                onValueChange = { editor = editor.copy(deadlineLabel = it) },
                label = { Text("Deadline label") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = editor.purpose,
                onValueChange = { editor = editor.copy(purpose = it) },
                label = { Text("Purpose") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

        if (state.goals.isEmpty()) {
            EmptyCollectionHint("No goals yet. Add one above to keep savings targets visible.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                state.goals.forEach { goal ->
                    GoalRow(
                        goal = goal,
                        onEdit = { editor = goal.toEditorInput() },
                        onDelete = {
                            if (editor.id == goal.id) editor = GoalEditorInput()
                            onDeleteGoal(goal.id)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun GoalRow(
    goal: SavingsGoal,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = goal.purpose,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = goal.deadlineLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { goalProgress(goal) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Saved ${formatMoney(goal.currentAmount)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${percent(goalProgress(goal))} of ${formatMoney(goal.targetAmount)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        EntityActionRow(onEdit = onEdit, onDelete = onDelete)
    }
}

@Composable
private fun ProductRoadmapNote(roadmap: List<RoadmapStep>) {
    SectionCard(title = "Next build steps", subtitle = "What should become real product work after CRUD is in place.") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            roadmap.forEach { step ->
                RoadmapLine(step)
            }
        }
    }
}

@Composable
private fun RoadmapLine(step: RoadmapStep) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Text(
                text = step.index,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = step.text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            content()
        }
    }
}

@Composable
private fun CrudEditorCard(
    title: String,
    supportingText: String,
    saveLabel: String,
    saveEnabled: Boolean,
    onSave: () -> Unit,
    onCancel: (() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                content()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onSave,
                        enabled = saveEnabled,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(saveLabel)
                    }
                    if (onCancel != null) {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Clear")
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun EntityActionRow(
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onEdit) {
            Text("Edit")
        }
        TextButton(
            onClick = onDelete,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Text("Delete")
        }
    }
}

@Composable
private fun EmptyCollectionHint(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun <T> ChoiceChipRow(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                val selectedState = option == selected
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = if (selectedState) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        1.dp,
                        if (selectedState) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        },
                    ),
                    modifier = Modifier.clickable { onSelected(option) },
                ) {
                    Text(
                        text = optionLabel(option),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selectedState) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        }
    }
}

private data class AccentPalette(
    val background: Color,
    val border: Color,
    val text: Color,
)

@Composable
private fun accountPalette(status: ShariahStatus): AccentPalette = when (status) {
    ShariahStatus.HALAL -> AccentPalette(
        background = MaterialTheme.colorScheme.primaryContainer,
        border = MaterialTheme.colorScheme.primary,
        text = MaterialTheme.colorScheme.onPrimaryContainer,
    )
    ShariahStatus.REVIEW -> AccentPalette(
        background = MaterialTheme.colorScheme.secondaryContainer,
        border = MaterialTheme.colorScheme.secondary,
        text = MaterialTheme.colorScheme.onSecondaryContainer,
    )
    ShariahStatus.ACTION_REQUIRED -> AccentPalette(
        background = MaterialTheme.colorScheme.errorContainer,
        border = MaterialTheme.colorScheme.error,
        text = MaterialTheme.colorScheme.onErrorContainer,
    )
}

@Composable
private fun insightPalette(tone: InsightTone): AccentPalette = when (tone) {
    InsightTone.Stable -> AccentPalette(
        background = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
        border = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
        text = MaterialTheme.colorScheme.onPrimaryContainer,
    )
    InsightTone.Watch -> AccentPalette(
        background = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
        border = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
        text = MaterialTheme.colorScheme.onSecondaryContainer,
    )
    InsightTone.Action -> AccentPalette(
        background = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.78f),
        border = MaterialTheme.colorScheme.error.copy(alpha = 0.4f),
        text = MaterialTheme.colorScheme.onErrorContainer,
    )
}

@Composable
private fun transactionAmountColor(type: TransactionType): Color = when (type) {
    TransactionType.INCOME -> MaterialTheme.colorScheme.primary
    TransactionType.EXPENSE -> MaterialTheme.colorScheme.onSurface
    TransactionType.CHARITY -> MaterialTheme.colorScheme.tertiary
    TransactionType.TRANSFER -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun Enum<*>.displayLabel(): String = name
    .lowercase()
    .split('_')
    .joinToString(separator = " ") { part -> part.replaceFirstChar(Char::uppercase) }
