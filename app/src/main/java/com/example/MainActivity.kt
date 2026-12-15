package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.finance.RentixDestination
import com.example.finance.RentixMainState
import com.example.finance.RentixViewModel
import com.example.ui.components.HelpGuideDialog
import com.example.ui.components.RentixLogoBadge
import com.example.ui.screens.AiSolverScreen
import com.example.ui.screens.AnexoFactorsScreen
import com.example.ui.screens.IdeaAnalyzerScreen
import com.example.ui.screens.U10RiskScreen
import com.example.ui.screens.U4RatesScreen
import com.example.ui.screens.U5AmortizationScreen
import com.example.ui.screens.U6DeterministicScreen
import com.example.ui.screens.U7IndustrialScreen
import com.example.ui.screens.U8ReplaceBcScreen
import com.example.ui.screens.U9AlternativesScreen
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Navy900
import com.example.ui.theme.RentixTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before Compose UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            RentixTheme {
                RentixApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentixApp(viewModel: RentixViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    if (state.currentDestination != RentixDestination.AI_SOLVER) {
        BackHandler {
            viewModel.navigateTo(RentixDestination.AI_SOLVER)
        }
    }

    state.helpModalDestination?.let { helpDest ->
        HelpGuideDialog(
            guide = viewModel.buildHelpGuide(helpDest),
            onDismiss = { viewModel.closeHelpModal() }
        )
    }

    val shareReport = {
        val text = viewModel.buildShareReportText()
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Rentix — ${state.currentDestination.title}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Compartir reporte Rentix"))
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Navy900,
                drawerContentColor = Color.White,
                modifier = Modifier.width(300.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RentixLogoBadge(size = 42.dp)
                    Column {
                        Text(
                            text = "RENTIX",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald500
                        )
                    }
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    RentixDestination.entries.forEach { dest ->
                        val selected = state.currentDestination == dest
                        NavigationDrawerItem(
                            label = {
                                Column {
                                    Text(dest.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(dest.subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            },
                            icon = {
                                Icon(iconForDestination(dest), contentDescription = null)
                            },
                            badge = {
                                Text(
                                    text = dest.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Navy900 else Emerald500,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) Emerald500 else Color.White.copy(alpha = 0.08f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            },
                            selected = selected,
                            onClick = {
                                viewModel.navigateTo(dest)
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = Emerald500.copy(alpha = 0.22f),
                                selectedIconColor = Emerald500,
                                selectedTextColor = Color.White,
                                unselectedContainerColor = Color.Transparent,
                                unselectedIconColor = Color(0xFFCBD5E1),
                                unselectedTextColor = Color(0xFFE2E8F0)
                            )
                        )
                    }
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 700.dp

            Scaffold(
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.size(48.dp).testTag("open_drawer_button")
                            ) {
                                Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.cd_open_drawer))
                            }
                        },
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RentixLogoBadge(size = 32.dp)
                                Column {
                                    Text(
                                        text = state.currentDestination.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "RENTIX · ${state.currentDestination.badge}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.openHelpModal() },
                                modifier = Modifier.size(48.dp).testTag("topbar_help_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.HelpOutline,
                                    contentDescription = stringResource(R.string.cd_help_formula),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                            IconButton(
                                onClick = shareReport,
                                modifier = Modifier.size(48.dp).testTag("share_report_button")
                            ) {
                                Icon(
                                    Icons.Default.Share,
                                    contentDescription = stringResource(R.string.cd_share_report),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isWide) {
                        NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                            val primaryTabs = listOf(
                                Triple(RentixDestination.AI_SOLVER, "Solver IA", Icons.Default.AutoAwesome),
                                Triple(RentixDestination.IDEA_ANALYZER, "Mi Idea", Icons.Default.Lightbulb),
                                Triple(RentixDestination.U6_DETERMINISTIC, "VAN/TIR", Icons.Default.ShowChart),
                                Triple(RentixDestination.U10_RISK, "Riesgo", Icons.Default.Analytics)
                            )
                            primaryTabs.forEach { (dest, label, icon) ->
                                NavigationBarItem(
                                    selected = state.currentDestination == dest,
                                    onClick = { viewModel.navigateTo(dest) },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1) }
                                )
                            }
                            NavigationBarItem(
                                selected = state.currentDestination !in listOf(
                                    RentixDestination.AI_SOLVER,
                                    RentixDestination.IDEA_ANALYZER,
                                    RentixDestination.U6_DETERMINISTIC,
                                    RentixDestination.U10_RISK
                                ),
                                onClick = { scope.launch { drawerState.open() } },
                                icon = { Icon(Icons.Default.GridView, contentDescription = "Unidades") },
                                label = { Text("Módulos", maxLines = 1) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWide) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(Modifier.height(8.dp))
                            listOf(
                                RentixDestination.AI_SOLVER,
                                RentixDestination.IDEA_ANALYZER,
                                RentixDestination.U6_DETERMINISTIC,
                                RentixDestination.U7_INDUSTRIAL,
                                RentixDestination.U10_RISK
                            ).forEach { dest ->
                                NavigationRailItem(
                                    selected = state.currentDestination == dest,
                                    onClick = { viewModel.navigateTo(dest) },
                                    icon = { Icon(iconForDestination(dest), contentDescription = dest.title) },
                                    label = { Text(dest.badge) }
                                )
                            }
                            NavigationRailItem(
                                selected = false,
                                onClick = { scope.launch { drawerState.open() } },
                                icon = { Icon(Icons.Default.GridView, contentDescription = "Más") },
                                label = { Text("Más") }
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = 840.dp)
                                .fillMaxWidth()
                        ) {
                            RentixDestinationHost(state = state, viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RentixDestinationHost(
    state: RentixMainState,
    viewModel: RentixViewModel
) {
    when (state.currentDestination) {
        RentixDestination.AI_SOLVER -> AiSolverScreen(
            state = state,
            onPromptChange = viewModel::updateAiPrompt,
            onBitmapSelected = viewModel::setSelectedBitmap,
            onFillSample = viewModel::fillAiSample,
            onSolve = viewModel::solveWithAi,
            onApplyParams = viewModel::applyAiExtractedParams,
            onOpenHelp = { viewModel.openHelpModal(RentixDestination.AI_SOLVER) }
        )

        RentixDestination.IDEA_ANALYZER -> IdeaAnalyzerScreen(
            input = state.ideaInput,
            result = state.ideaResult,
            onUpdateInput = viewModel::updateIdea,
            onPresetClick = { viewModel.loadPreset(RentixDestination.IDEA_ANALYZER) },
            onHelpClick = { viewModel.openHelpModal(RentixDestination.IDEA_ANALYZER) },
            onAskAiOpinion = viewModel::askAiOpinionOnCurrentIdea
        )

        RentixDestination.U4_RATES -> U4RatesScreen(
            input = state.u4Input,
            result = state.u4Result,
            onUpdate = viewModel::updateU4,
            onPreset = { viewModel.loadPreset(RentixDestination.U4_RATES) },
            onHelp = { viewModel.openHelpModal(RentixDestination.U4_RATES) }
        )

        RentixDestination.U5_AMORTIZATION -> U5AmortizationScreen(
            input = state.u5Input,
            result = state.u5Result,
            onUpdate = viewModel::updateU5,
            onPreset = { viewModel.loadPreset(RentixDestination.U5_AMORTIZATION) },
            onHelp = { viewModel.openHelpModal(RentixDestination.U5_AMORTIZATION) }
        )

        RentixDestination.U6_DETERMINISTIC -> U6DeterministicScreen(
            input = state.u6Input,
            result = state.u6Result,
            onUpdate = viewModel::updateU6,
            onApplyTmar = viewModel::applyEstimatedTmar,
            onAskAiOpinion = viewModel::askAiOpinionOnU6Project,
            onPreset = { viewModel.loadPreset(RentixDestination.U6_DETERMINISTIC) },
            onHelp = { viewModel.openHelpModal(RentixDestination.U6_DETERMINISTIC) }
        )

        RentixDestination.U7_INDUSTRIAL -> U7IndustrialScreen(
            input = state.u7Input,
            result = state.u7Result,
            onUpdate = viewModel::updateU7,
            onPreset = { viewModel.loadPreset(RentixDestination.U7_INDUSTRIAL) },
            onHelp = { viewModel.openHelpModal(RentixDestination.U7_INDUSTRIAL) }
        )

        RentixDestination.U8_REPLACE_BC -> U8ReplaceBcScreen(
            input = state.u8Input,
            result = state.u8Result,
            onUpdate = viewModel::updateU8,
            onPreset = { viewModel.loadPreset(RentixDestination.U8_REPLACE_BC) },
            onHelp = { viewModel.openHelpModal(RentixDestination.U8_REPLACE_BC) }
        )

        RentixDestination.U9_ALTERNATIVES -> U9AlternativesScreen(
            input = state.u9Input,
            result = state.u9Result,
            onUpdate = viewModel::updateU9,
            onAddAlt = viewModel::addU9Alternative,
            onRemoveAlt = viewModel::removeU9Alternative,
            onUpdateAlt = viewModel::updateU9Alternative,
            onPreset = { viewModel.loadPreset(RentixDestination.U9_ALTERNATIVES) },
            onHelp = { viewModel.openHelpModal(RentixDestination.U9_ALTERNATIVES) }
        )

        RentixDestination.U10_RISK -> U10RiskScreen(
            input = state.u10Input,
            result = state.u10Result,
            onUpdate = viewModel::updateU10,
            onRerunMonteCarlo = viewModel::rerunMonteCarlo,
            onPreset = { viewModel.loadPreset(RentixDestination.U10_RISK) },
            onHelp = { viewModel.openHelpModal(RentixDestination.U10_RISK) }
        )

        RentixDestination.ANEXO_FACTORS -> AnexoFactorsScreen(
            input = state.anexoInput,
            result = state.anexoResult,
            onUpdate = viewModel::updateAnexo,
            onHelp = { viewModel.openHelpModal(RentixDestination.ANEXO_FACTORS) }
        )
    }
}

private fun iconForDestination(dest: RentixDestination): ImageVector = when (dest) {
    RentixDestination.AI_SOLVER -> Icons.Default.AutoAwesome
    RentixDestination.IDEA_ANALYZER -> Icons.Default.Lightbulb
    RentixDestination.U4_RATES -> Icons.Default.Percent
    RentixDestination.U5_AMORTIZATION -> Icons.Default.AccountBalance
    RentixDestination.U6_DETERMINISTIC -> Icons.Default.ShowChart
    RentixDestination.U7_INDUSTRIAL -> Icons.Default.Factory
    RentixDestination.U8_REPLACE_BC -> Icons.Default.CompareArrows
    RentixDestination.U9_ALTERNATIVES -> Icons.Default.Calculate
    RentixDestination.U10_RISK -> Icons.Default.Analytics
    RentixDestination.ANEXO_FACTORS -> Icons.Default.TableChart
}
