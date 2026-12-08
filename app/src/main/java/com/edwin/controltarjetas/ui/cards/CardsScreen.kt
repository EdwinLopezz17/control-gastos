package com.edwin.controltarjetas.ui.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edwin.controltarjetas.domain.model.CardOverview
import com.edwin.controltarjetas.ui.account.AccountDialog
import com.edwin.controltarjetas.notifications.AlertScheduler
import com.edwin.controltarjetas.ui.common.asDayMonth
import com.edwin.controltarjetas.ui.common.asMoney
import com.edwin.controltarjetas.ui.common.asMonthTitle
import com.edwin.controltarjetas.ui.common.asRelativeDays
import com.edwin.controltarjetas.ui.common.daysFrom
import com.edwin.controltarjetas.ui.components.CardFooterValue
import com.edwin.controltarjetas.ui.components.CreditCardVisual
import com.edwin.controltarjetas.ui.components.GlassBadge
import com.edwin.controltarjetas.ui.components.SectionHeader
import com.edwin.controltarjetas.ui.theme.CardTone
import com.edwin.controltarjetas.ui.theme.Champagne
import com.edwin.controltarjetas.ui.theme.AlertRed
import com.edwin.controltarjetas.ui.theme.Coral
import com.edwin.controltarjetas.ui.theme.Emerald
import com.edwin.controltarjetas.ui.theme.Ink
import com.edwin.controltarjetas.ui.theme.Midnight
import kotlinx.coroutines.launch
import java.time.LocalDate

private const val URGENT_THRESHOLD_DAYS = 3

@Composable
fun CardsScreen(
    onAddCard: () -> Unit,
    onOpenCard: (String) -> Unit,
    onCheckAlerts: () -> Unit,
    updateAvailable: Boolean,
    onCheckUpdates: () -> Unit,
    viewModel: CardsViewModel = viewModel(factory = CardsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    var showAccount by remember { mutableStateOf(false) }

    if (showAccount) AccountDialog(onDismiss = { showAccount = false })

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (!state.isEmpty) {
                ExtendedFloatingActionButton(
                    onClick = onAddCard,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Nueva tarjeta") },
                    containerColor = Ink,
                    contentColor = Champagne,
                )
            }
        },
    ) { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
            }
            state.isEmpty -> EmptyWallet(onAddCard, onOpenAccount = { showAccount = true }, Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "header") {
                    Header(
                        state = state,
                        onCheckAlerts = {
                            onCheckAlerts()
                            scope.launch { snackbarHostState.showSnackbar("Revisando vencimientos y consumos…") }
                        },
                        updateAvailable = updateAvailable,
                        onCheckUpdates = onCheckUpdates,
                        onOpenAccount = { showAccount = true },
                    )
                }

                val onToggleUsed: (CardOverview) -> Unit = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    scope.launch {
                        viewModel.toggleUsed(it).join()
                        AlertScheduler.clearResolvedAlerts(context)
                    }
                }
                val onTogglePaid: (CardOverview) -> Unit = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    scope.launch {
                        viewModel.togglePaid(it).join()
                        AlertScheduler.clearResolvedAlerts(context)
                    }
                }

                cardSection(
                    key = "pending",
                    title = "Por consumir",
                    subtitle = "Úsalas antes de su fecha de corte",
                    accent = AlertRed,
                    cards = state.pending,
                    today = state.today,
                    onOpenCard = onOpenCard,
                    onToggleUsed = onToggleUsed,
                    onTogglePaid = onTogglePaid,
                )
                cardSection(
                    key = "consumed",
                    title = "Consumidas",
                    subtitle = "Ya cumplieron su consumo este mes",
                    accent = Emerald,
                    cards = state.consumed,
                    today = state.today,
                    onOpenCard = onOpenCard,
                    onToggleUsed = onToggleUsed,
                    onTogglePaid = onTogglePaid,
                )
                cardSection(
                    key = "optional",
                    title = "Sin consumo obligatorio",
                    subtitle = "No necesitan movimiento mensual",
                    accent = Midnight,
                    cards = state.optional,
                    today = state.today,
                    onOpenCard = onOpenCard,
                    onToggleUsed = onToggleUsed,
                    onTogglePaid = onTogglePaid,
                )
            }
        }
    }
}

private fun LazyListScope.cardSection(
    key: String,
    title: String,
    subtitle: String,
    accent: Color,
    cards: List<CardOverview>,
    today: LocalDate,
    onOpenCard: (String) -> Unit,
    onToggleUsed: (CardOverview) -> Unit,
    onTogglePaid: (CardOverview) -> Unit,
) {
    if (cards.isEmpty()) return
    item(key = "section-$key") {
        SectionHeader(title, subtitle, accent, cards.size, Modifier.animateItem())
    }
    items(cards, key = { it.card.id }) { overview ->
        CardTile(
            overview = overview,
            today = today,
            onClick = { onOpenCard(overview.card.id) },
            onToggleUsed = { onToggleUsed(overview) },
            onTogglePaid = { onTogglePaid(overview) },
            modifier = Modifier.animateItem(),
        )
    }
}

@Composable
private fun Header(
    state: CardsUiState,
    onCheckAlerts: () -> Unit,
    updateAvailable: Boolean,
    onCheckUpdates: () -> Unit,
    onOpenAccount: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                text = state.month.asMonthTitle().uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text("Mis tarjetas", style = MaterialTheme.typography.headlineLarge)
            PendingLine(state)
        }
        FilledTonalIconButton(onClick = onCheckUpdates) {
            BadgedBox(badge = { if (updateAvailable) Badge(containerColor = AlertRed) }) {
                Icon(Icons.Outlined.SystemUpdate, contentDescription = "Buscar actualizaciones")
            }
        }
        Spacer(Modifier.size(8.dp))
        FilledTonalIconButton(onClick = onCheckAlerts) {
            Icon(Icons.Outlined.NotificationsActive, contentDescription = "Revisar alertas")
        }
        Spacer(Modifier.size(8.dp))
        FilledTonalIconButton(onClick = onOpenAccount) {
            Icon(Icons.Outlined.AccountCircle, contentDescription = "Mi cuenta")
        }
    }
}

@Composable
private fun PendingLine(state: CardsUiState) {
    val next = state.pending.firstOrNull()
    Text(
        text = if (next == null) "Todas tus tarjetas están al día"
        else "${state.pending.size} por consumir · ${next.card.alias} corta ${next.nextStatementDate.daysFrom(state.today).asRelativeDays()}",
        style = MaterialTheme.typography.bodySmall,
        color = if (next == null) Emerald else AlertRed,
    )
}

private fun CardOverview.tone(today: LocalDate): CardTone = when {
    usedThisMonth -> CardTone.Consumed
    !card.requiresMonthlyUse -> CardTone.Neutral
    nextStatementDate.daysFrom(today) <= maxOf(URGENT_THRESHOLD_DAYS, card.reminderDaysBefore) -> CardTone.Urgent
    else -> CardTone.Pending
}

@Composable
private fun CardTile(
    overview: CardOverview,
    today: LocalDate,
    onClick: () -> Unit,
    onToggleUsed: () -> Unit,
    onTogglePaid: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val card = overview.card
    val tone = overview.tone(today)
    val daysToStatement = overview.nextStatementDate.daysFrom(today)
    val daysToPayment = overview.nextPaymentDate.daysFrom(today)

    val tileShape = RoundedCornerShape(28.dp)
    val hasAura = tone == CardTone.Urgent || tone == CardTone.Pending

    Surface(
        onClick = onClick,
        shape = tileShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = if (hasAura) 0.dp else 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .alertAura(tone, tileShape),
    ) {
        Column(Modifier.padding(6.dp)) {
            CreditCardVisual(
                alias = card.alias,
                bank = card.bank,
                lastDigits = card.lastDigits,
                tone = tone,
                badge = {
                    when (tone) {
                        CardTone.Urgent -> GlassBadge("Corta ${daysToStatement.asRelativeDays()}", Icons.Default.ErrorOutline)
                        CardTone.Pending -> GlassBadge("Corta ${daysToStatement.asRelativeDays()}", Icons.Default.Schedule)
                        CardTone.Consumed -> GlassBadge("Consumida", Icons.Default.Check)
                        CardTone.Neutral -> GlassBadge("Opcional")
                    }
                },
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    CardFooterValue("Corte", overview.nextStatementDate.asDayMonth())
                    Spacer(Modifier.size(20.dp))
                    CardFooterValue("Pago", overview.nextPaymentDate.asDayMonth())
                    Spacer(Modifier.weight(1f))
                    CardFooterValue("Consumo", overview.spentThisMonth.asMoney(), alignEnd = true)
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusToggle(
                    checked = overview.usedThisMonth,
                    checkedLabel = "Consumida",
                    uncheckedLabel = "Marcar consumida",
                    accent = if (overview.usedThisMonth) Emerald else tone.accent,
                    onClick = onToggleUsed,
                    modifier = Modifier.weight(1f),
                )
                val paymentSoon = !overview.status.paid && daysToPayment <= card.reminderDaysBefore
                StatusToggle(
                    checked = overview.status.paid,
                    checkedLabel = "Pagada",
                    uncheckedLabel = if (paymentSoon) "Pagar ${daysToPayment.asRelativeDays()}" else "Marcar pagada",
                    accent = if (paymentSoon) Coral else Emerald,
                    onClick = onTogglePaid,
                    modifier = Modifier.weight(1f),
                )
            }
            overview.nextMembershipDate
                ?.takeIf { it.daysFrom(today) <= card.membershipReminderDays }
                ?.let { date -> MembershipNotice(card.bank, date.daysFrom(today), date) }
        }
    }
}

@Composable
private fun MembershipNotice(bank: String, daysLeft: Long, date: LocalDate) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 6.dp, bottom = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Coral.copy(alpha = 0.12f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Phone, contentDescription = null, tint = Coral, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(10.dp))
        Column {
            Text(
                "Membresía se cobra ${daysLeft.asRelativeDays()} (${date.asDayMonth()})",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                "Llama a ${bank.ifBlank { "tu banco" }} para confirmar o pedir la exoneración",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Modifier.alertAura(tone: CardTone, shape: Shape): Modifier {
    if (tone != CardTone.Urgent && tone != CardTone.Pending) return this
    val pulse = rememberInfiniteTransition(label = "aura")
    val urgentAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "auraAlpha",
    )
    val isUrgent = tone == CardTone.Urgent
    return dropShadow(
        shape = shape,
        shadow = Shadow(
            radius = if (isUrgent) 22.dp else 16.dp,
            spread = if (isUrgent) 3.dp else 1.dp,
            color = tone.accent.copy(alpha = if (isUrgent) urgentAlpha else 0.38f),
        ),
    )
}

@Composable
private fun StatusToggle(
    checked: Boolean,
    checkedLabel: String,
    uncheckedLabel: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val container = if (checked) accent.copy(alpha = 0.14f) else Color.Transparent
    val content = when {
        checked -> accent
        accent == Coral -> Coral
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = container,
        border = if (checked) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.height(40.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (checked) {
                Icon(Icons.Default.Check, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(6.dp))
            }
            Text(
                text = if (checked) checkedLabel else uncheckedLabel,
                style = MaterialTheme.typography.labelLarge,
                color = content,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun EmptyWallet(onAddCard: () -> Unit, onOpenAccount: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(112.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Ink, Midnight))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = Champagne, modifier = Modifier.size(52.dp))
        }
        Spacer(Modifier.height(28.dp))
        Text("Tu cartera está vacía", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Registra tus tarjetas y te avisaremos cuáles necesitan consumo antes del corte y cuándo pagarlas.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onAddCard,
            colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Champagne),
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Agregar mi primera tarjeta")
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onOpenAccount) {
            Icon(Icons.Outlined.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Mi cuenta")
        }
    }
}
