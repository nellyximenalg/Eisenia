package com.example.eisenia.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.eisenia.ui.components.LocalMainNav
import com.example.eisenia.ui.components.MainNavActions
import com.example.eisenia.ui.screens.*

@Composable
fun AppNavigation() {
    val nav = rememberNavController()

    // Destinos de la barra inferior (disponibles en todas las pantallas que la usan)
    val mainNav = MainNavActions(
        onAlerts = {
            nav.navigate(Routes.ALERTS) {
                popUpTo(Routes.DASHBOARD)
                launchSingleTop = true
            }
        },
        onLog = {
            nav.navigate(Routes.LOG) {
                popUpTo(Routes.DASHBOARD)
                launchSingleTop = true
            }
        },
        onProfile = {
            nav.navigate(Routes.PROFILE) {
                popUpTo(Routes.DASHBOARD)
                launchSingleTop = true
            }
        }
    )

    // Cerrar sesión / eliminar cuenta: vuelve a la bienvenida y limpia la pila
    val goToLanding = {
        nav.navigate(Routes.LANDING) { popUpTo(0) { inclusive = true } }
    }

    // Si te quedas sin internet mientras monitoreas, mostramos "Sin conexión" (una vez por corte)
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val online = NetworkMonitor.isOnline
    var offlineShown by remember { mutableStateOf(false) }
    LaunchedEffect(online, currentRoute) {
        if (online) {
            offlineShown = false
        } else if (!offlineShown &&
            (currentRoute == Routes.DASHBOARD || currentRoute == Routes.STATUS || currentRoute == Routes.MONITOR)
        ) {
            offlineShown = true
            nav.navigate(Routes.OFFLINE) { launchSingleTop = true }
        }
    }

    CompositionLocalProvider(LocalMainNav provides mainNav) {
        NavHost(navController = nav, startDestination = Routes.SPLASH) {

            composable(Routes.SPLASH) {
                SplashScreen(onFinished = {
                    // Con sesión: directo a la app (o a la pantalla de desbloqueo si activaste PIN/huella)
                    val destination = when {
                        !AuthManager.isSignedIn -> Routes.ONBOARDING
                        AppLock.anyEnabled -> Routes.LOGIN
                        else -> Routes.DASHBOARD
                    }
                    nav.navigate(destination) { popUpTo(Routes.SPLASH) { inclusive = true } }
                })
            }

            composable(Routes.ONBOARDING) {
                OnboardingScreen(onStart = {
                    nav.navigate(Routes.LANDING) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                })
            }

            composable(Routes.LANDING) {
                LandingScreen(
                    onRegister = { nav.navigate(Routes.TERMS) },
                    onLogin = { nav.navigate(Routes.LOGIN) },
                    onTerms = { nav.navigate(Routes.TERMS) }
                )
            }

            composable(Routes.TERMS) {
                TermsScreen(
                    onBack = { nav.popBackStack() },
                    onContinue = { nav.navigate(Routes.REGISTER) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    onBack = { nav.popBackStack() },
                    onRegister = { nav.navigate(Routes.REGISTER_SUCCESS) },
                    onGoLogin = { nav.navigate(Routes.LOGIN) },
                    onTerms = { nav.navigate(Routes.TERMS) }
                )
            }

            composable(Routes.REGISTER_SUCCESS) {
                RegisterSuccessScreen(onContinue = {
                    nav.navigate(Routes.PERMISSIONS) { popUpTo(Routes.LANDING) }
                })
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    onBack = { if (nav.previousBackStackEntry != null) nav.popBackStack() },
                    onLogin = {
                        nav.navigate(Routes.DASHBOARD) { popUpTo(0) { inclusive = true } }
                    },
                    onForgot = { nav.navigate(Routes.FORGOT) },
                    onGoRegister = { nav.navigate(Routes.TERMS) },
                    onFingerprint = { nav.navigate(Routes.FINGERPRINT) },
                    onPin = { nav.navigate(Routes.PIN) }
                )
            }

            composable(Routes.FINGERPRINT) {
                FingerprintScreen(
                    onBack = { nav.popBackStack() },
                    onSuccess = {
                        nav.navigate(Routes.DASHBOARD) { popUpTo(0) { inclusive = true } }
                    },
                    onUsePin = { nav.navigate(Routes.PIN) }
                )
            }

            composable(Routes.PIN) {
                PinScreen(
                    onBack = { nav.popBackStack() },
                    onSuccess = {
                        nav.navigate(Routes.DASHBOARD) { popUpTo(0) { inclusive = true } }
                    }
                )
            }

            composable(Routes.FORGOT) {
                ForgotPasswordScreen(
                    onBack = { nav.popBackStack() },
                    onSend = { nav.popBackStack() },       // el correo de recuperación lo envía Firebase
                    onBackToLogin = { nav.popBackStack() }
                )
            }

            composable(Routes.NEW_PASSWORD) {
                NewPasswordScreen(
                    onBack = { nav.popBackStack() },
                    onChanged = {
                        nav.navigate(Routes.LOGIN) { popUpTo(Routes.LOGIN) { inclusive = true } }
                    },
                    onCancel = {
                        nav.navigate(Routes.LOGIN) { popUpTo(Routes.LOGIN) { inclusive = true } }
                    }
                )
            }

            composable(Routes.PERMISSIONS) {
                PermissionsScreen(
                    onBack = { nav.popBackStack() },
                    onContinue = {
                        nav.navigate(Routes.DASHBOARD) { popUpTo(0) { inclusive = true } }
                    }
                )
            }

            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    onNewBatch = { nav.navigate(Routes.NEW_BATCH) },
                    onOpenCompost = { id -> nav.navigate(Routes.status(id)) },
                    onOpenMonitor = { id -> nav.navigate(Routes.monitor(id)) },
                    onOpenRecommendations = { id ->
                        nav.navigate(Routes.recommend(findComposta(id).method.id))
                    },
                    onOpenCommunity = { nav.navigate(Routes.COMMUNITY) },      // <-- NUEVO
                    onOpenGuide = { id -> nav.navigate(Routes.guide(findComposta(id).method.id, id)) }
                )
            }

            // <-- NUEVO: pantalla de Comunidad
            composable(Routes.COMMUNITY) {
                CommunityScreen(
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onOpenPost = { id -> nav.navigate(Routes.thread(id)) }
                )
            }

            composable(
                Routes.THREAD,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                ThreadScreen(
                    postId = entry.arguments?.getString("id").orEmpty(),
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) }
                )
            }

            composable(
                Routes.STATUS,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val composta = findComposta(entry.arguments?.getString("id"))
                StatusScreen(
                    composta = composta,
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onViewDetails = { nav.navigate(Routes.monitor(composta.id)) },
                    onOpenGuide = { nav.navigate(Routes.guide(composta.method.id, composta.id)) },
                    onAddNote = { nav.navigate(Routes.noteForm(compostaId = composta.id)) },
                    onDeleted = { nav.popBackStack(Routes.DASHBOARD, false) }
                )
            }

            composable(
                Routes.MONITOR,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val composta = findComposta(entry.arguments?.getString("id"))
                MonitorScreen(
                    composta = composta,
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onSensorHelp = { nav.navigate(Routes.sensor(composta.id)) }
                )
            }

            // ───────── Bitácora ─────────
            composable(Routes.LOG) {
                LogScreen(
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onNewNote = { nav.navigate(Routes.noteForm()) },
                    onEditNote = { id -> nav.navigate(Routes.noteForm(noteId = id)) }
                )
            }
            composable(
                Routes.NOTE_FORM,
                arguments = listOf(
                    navArgument("noteId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("compostaId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("type") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { entry ->
                NoteFormScreen(
                    noteId = entry.arguments?.getString("noteId"),
                    compostaId = entry.arguments?.getString("compostaId"),
                    presetType = entry.arguments?.getString("type"),
                    onBack = { nav.popBackStack() }
                )
            }

            // ───────── Perfil ─────────
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onInfo = { nav.navigate(Routes.PROFILE_INFO) },
                    onSecurity = { nav.navigate(Routes.SECURITY) },
                    onNotifications = { nav.navigate(Routes.NOTIF_PREFS) },
                    onAchievements = { nav.navigate(Routes.ACHIEVEMENTS) },
                    onPreferences = { nav.navigate(Routes.PREFERENCES) },
                    onHelp = { nav.navigate(Routes.HELP) },
                    onRateApp = { nav.navigate(Routes.RATE_APP) },
                    onLogout = { AuthManager.signOut(); goToLanding() }
                )
            }
            composable(Routes.PROFILE_INFO) { PersonalInfoScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.SECURITY) {
                SecurityScreen(
                    onBack = { nav.popBackStack() },
                    onChangePassword = { nav.navigate(Routes.CHANGE_PASSWORD) },
                    onSetupPin = { nav.navigate(Routes.PIN_SETUP) },
                    onAccountDeleted = { goToLanding() }
                )
            }
            composable(Routes.PIN_SETUP) {
                PinScreen(
                    mode = PinMode.CREATE,
                    onBack = { nav.popBackStack() },
                    onSuccess = { nav.popBackStack() }
                )
            }
            composable(Routes.CHANGE_PASSWORD) {
                ChangePasswordScreen(
                    onBack = { nav.popBackStack() },
                    onChanged = { nav.popBackStack() }
                )
            }
            composable(Routes.NOTIF_PREFS) { NotificationPrefsScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.ACHIEVEMENTS) { AchievementsScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.PREFERENCES) { PreferencesScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.HELP) { HelpScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.RATE_APP) { RateAppScreen(onBack = { nav.popBackStack() }) }

            // ───────── Alertas ─────────
            composable(Routes.ALERTS) {
                AlertsScreen(
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onOpenAlert = { id -> nav.navigate(Routes.alertDetail(id)) }
                )
            }

            composable(
                Routes.ALERT_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                AlertDetailScreen(
                    alertId = entry.arguments?.getString("id").orEmpty(),
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onOpenCompost = { id -> nav.navigate(Routes.status(id)) },
                    onOpenRange = { id -> nav.navigate(Routes.rangeAlert(id)) }
                )
            }

            // ───────── Alerta de rango / Sensor / Sin conexión ─────────
            composable(
                Routes.RANGE_ALERT,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                RangeAlertScreen(
                    compostaId = entry.arguments?.getString("id").orEmpty(),
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onOpenMonitor = { id -> nav.navigate(Routes.monitor(id)) },
                    onNotifications = { nav.navigate(Routes.NOTIF_PREFS) },
                    onHelp = { nav.navigate(Routes.HELP) }
                )
            }
            composable(
                Routes.SENSOR,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                SensorStatusScreen(
                    compostaId = entry.arguments?.getString("id").orEmpty(),
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) }
                )
            }
            composable(Routes.OFFLINE) {
                OfflineScreen(
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) }
                )
            }

            composable(Routes.NEW_BATCH) {
                NewBatchScreen(
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onContinue = { method -> nav.navigate(Routes.config(method.id)) }
                )
            }

            composable(
                Routes.CONFIG,
                arguments = listOf(navArgument("method") { type = NavType.StringType })
            ) { entry ->
                val method = CompostMethod.fromId(entry.arguments?.getString("method"))
                ConfigScreen(
                    method = method,
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onFinish = { name, startMillis, location ->
                        // Se crea la composta y vuelves al Dashboard: ahí aparece y desde ahí abres su guía
                        CompostStore.create(name, method, startMillis, location)
                        nav.popBackStack(Routes.DASHBOARD, false)
                    },
                    onDiscard = { nav.popBackStack(Routes.DASHBOARD, false) }
                )
            }

            composable(
                Routes.GUIDE,
                arguments = listOf(
                    navArgument("method") { type = NavType.StringType },
                    navArgument("key") { type = NavType.StringType }
                )
            ) { entry ->
                val method = CompostMethod.fromId(entry.arguments?.getString("method"))
                val key = entry.arguments?.getString("key") ?: method.id
                // Si es una composta del Dashboard arranca en su paso de ejemplo; si es nueva, en el paso 1
                val defaultStep = CompostStore.find(key)?.initialStep ?: 0
                GuideScreen(
                    method = method,
                    progressKey = key,
                    defaultStep = defaultStep,
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onFinish = {
                        // 100%: pantalla "Composta Lista" (y la guía sale de la pila)
                        nav.navigate(Routes.ready(method.id)) {
                            popUpTo(Routes.GUIDE) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                Routes.READY,
                arguments = listOf(navArgument("method") { type = NavType.StringType })
            ) { entry ->
                val method = CompostMethod.fromId(entry.arguments?.getString("method"))
                ReadyScreen(
                    method = method,
                    onBack = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onRecommendations = { nav.navigate(Routes.recommend(method.id)) },
                    onCloseCycle = { nav.popBackStack(Routes.DASHBOARD, false) }
                )
            }

            // ───────── Recomendaciones Huerto ─────────
            composable(
                Routes.RECOMMEND,
                arguments = listOf(navArgument("method") { type = NavType.StringType })
            ) { entry ->
                val method = CompostMethod.fromId(entry.arguments?.getString("method"))
                RecommendationsScreen(
                    method = method,
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onOpenApply = { nav.navigate(Routes.applyDirect(method.id)) },
                    onOpenBenefits = { nav.navigate(Routes.benefits(method.id)) },
                    onOpenFrequency = { nav.navigate(Routes.frequency(method.id)) },
                    onLog = {
                        // Registrar la aplicación del abono: nota de tipo "Aplicación" de la composta de este método
                        nav.navigate(
                            Routes.noteForm(
                                compostaId = CompostStore.all.firstOrNull { it.method == method }?.id,
                                type = NoteType.APPLICATION.name
                            )
                        )
                    }
                )
            }

            composable(
                Routes.APPLY,
                arguments = listOf(navArgument("method") { type = NavType.StringType })
            ) { entry ->
                val method = CompostMethod.fromId(entry.arguments?.getString("method"))
                ApplyScreen(
                    method = method,
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onFullGuide = { nav.popBackStack() }   // regresa a la lista de guías
                )
            }

            composable(
                Routes.BENEFITS,
                arguments = listOf(navArgument("method") { type = NavType.StringType })
            ) { entry ->
                val method = CompostMethod.fromId(entry.arguments?.getString("method"))
                BenefitsScreen(
                    method = method,
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) },
                    onStart = { nav.navigate(Routes.applyDirect(method.id)) },
                    onFrequency = { nav.navigate(Routes.frequency(method.id)) }
                )
            }

            composable(
                Routes.FREQUENCY,
                arguments = listOf(navArgument("method") { type = NavType.StringType })
            ) { entry ->
                val method = CompostMethod.fromId(entry.arguments?.getString("method"))
                FrequencyScreen(
                    method = method,
                    onBack = { nav.popBackStack() },
                    onDashboard = { nav.popBackStack(Routes.DASHBOARD, false) }
                )
            }
        }
    }
}