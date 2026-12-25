package com.tourisain.weijian.presentation.navigation

import android.app.Activity
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import androidx.navigation.compose.currentBackStackEntryAsState
import com.tourisain.weijian.presentation.common.ErrorBoundary
import com.tourisain.weijian.presentation.common.ReadableWidth
import com.tourisain.weijian.presentation.common.popBackToHome

sealed class Screen(val route: String) {
    object Settings : Screen("settings")
    object ComplianceCenter : Screen("compliance_center")
    object ComplianceDocument : Screen("compliance_document/{documentId}") {
        fun createRoute(documentId: String) = "compliance_document/$documentId"
    }
    object PrivacyPassword : Screen("privacy_password")
    object PrivateNotes : Screen("private_notes")
    object BackupSettings : Screen("backup_settings")
    object ImportWizard : Screen("import_wizard")
    object LanguageSettings : Screen("language_settings")
    object Graph : Screen("graph")
    object NotebookView : Screen("notebook_view?tab={tab}&openNote={noteId}&openBlock={blockId}")
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalFoundationApi::class)
@Composable
fun AppNavigation(
    routeTo: String? = null,
    /** 分享进来的文本（ACTION_SEND）：非空时直接建一篇笔记 */
    sharedText: String? = null,
    onExitRequested: () -> Unit = {}
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val activity = context as? Activity
    val createType = activity?.intent?.getStringExtra("create_type")

    // 外部深链（桌面小组件点某条笔记 / 第三方 App）：route_to 形如 "notebook_view?openNote=xxx"。
    // 此前这个参数只有声明没有消费（死参数），这里补上真正的导航。
    LaunchedEffect(routeTo) {
        val target = routeTo?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        runCatching { navController.navigate(target) }
    }

    ErrorBoundary {
        val startDestination = Screen.NotebookView.route

        BackHandler(enabled = currentRoute == Screen.NotebookView.route && navController.previousBackStackEntry == null) {
            onExitRequested()
        }

        // 二级页面按系统返回：正常情况按层级回上一页；
        // 但若栈里只剩当前页（深链直接进来的），pop 掉就等于退出应用 —— 这时先回首页。
        BackHandler(
            enabled = currentRoute != null &&
                currentRoute != Screen.NotebookView.route &&
                navController.previousBackStackEntry == null
        ) {
            navController.popBackToHome()
        }

        NavHost(
            navController = navController,
            startDestination = startDestination,
            // 页面过渡：柔和 300ms FastOutSlowIn + 侧滑 + 淡入淡出（暖纸同底色，衔接更丝滑）
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing))
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(300, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing))
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(300, easing = FastOutSlowInEasing))
            }
        ) {
            composable(
                route = Screen.NotebookView.route,
                arguments = listOf(
                    navArgument("tab") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("noteId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("blockId") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStackEntry ->
                ErrorBoundary {
                    val tab = backStackEntry.arguments?.getString("tab")
                    val noteId = backStackEntry.arguments?.getString("noteId")
                    val blockId = backStackEntry.arguments?.getString("blockId")
                    com.tourisain.weijian.presentation.notebook.NotebookView(
                        navController = navController,
                        initialTab = tab,
                        initialNoteId = noteId,
                        initialCreateType = createType,
                        initialBlockId = blockId,
                        sharedText = sharedText
                    )
                }
            }

            composable(Screen.Settings.route) {
                ErrorBoundary { ReadableWidth { com.tourisain.weijian.presentation.settings.SettingsScreen(navController) } }
            }

            composable(Screen.ComplianceCenter.route) {
                ErrorBoundary { ReadableWidth { com.tourisain.weijian.presentation.privacy.ComplianceCenterScreen(navController) } }
            }

            composable(Screen.PrivacyPassword.route) {
                ErrorBoundary { ReadableWidth { com.tourisain.weijian.presentation.privacy.PrivacyPasswordScreen(navController) } }
            }

            composable(Screen.PrivateNotes.route) {
                ErrorBoundary { ReadableWidth { com.tourisain.weijian.presentation.privacy.PrivateNotesScreen(navController) } }
            }

            composable(Screen.BackupSettings.route) {
                ErrorBoundary { ReadableWidth { com.tourisain.weijian.presentation.settings.BackupSettingsScreen(navController) } }
            }

            composable(Screen.ImportWizard.route) {
                ErrorBoundary { ReadableWidth { com.tourisain.weijian.presentation.settings.ImportWizardScreen(navController) } }
            }

            composable(Screen.LanguageSettings.route) {
                ErrorBoundary { ReadableWidth { com.tourisain.weijian.presentation.settings.LanguageSettingsScreen(navController) } }
            }

            composable(Screen.Graph.route) {
                ErrorBoundary {
                    val graphViewModel: com.tourisain.weijian.presentation.notebook.GraphViewModel = hiltViewModel()
                    val graph by graphViewModel.graph.collectAsStateWithLifecycle()
                    val graphLoading by graphViewModel.isLoading.collectAsStateWithLifecycle()
                    com.tourisain.weijian.presentation.notebook.GraphScreen(
                        graph = graph,
                        isLoading = graphLoading,
                        onBack = { navController.popBackStack() },
                        onOpenNote = { noteId, blockId ->
                            // 打开目标笔记：弹掉关系图页，回列表页并带上笔记 id（块节点另带块 id 用于定位）
                            val target = if (blockId != null) {
                                "notebook_view?openNote=$noteId&openBlock=$blockId"
                            } else {
                                "notebook_view?openNote=$noteId"
                            }
                            navController.navigate(target) {
                                popUpTo(Screen.Graph.route) { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(
                route = Screen.ComplianceDocument.route,
                arguments = listOf(navArgument("documentId") { type = NavType.StringType })
            ) { backStackEntry ->
                ErrorBoundary {
                    com.tourisain.weijian.presentation.privacy.ComplianceDocumentScreen(
                        navController = navController,
                        documentId = backStackEntry.arguments?.getString("documentId") ?: "privacy"
                    )
                }
            }
        }
    }
}
