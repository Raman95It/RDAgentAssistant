package com.rdagent.assistant

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rdagent.assistant.navigation.AppNav
import com.rdagent.assistant.ui.account.RdAccountDetailScreen
import com.rdagent.assistant.ui.collection.AddPaymentModeScreen
import com.rdagent.assistant.ui.collection.CollectionCustomerPickerScreen
import com.rdagent.assistant.ui.collection.CollectionDetailScreen
import com.rdagent.assistant.ui.collection.CollectionHistoryScreen
import com.rdagent.assistant.ui.collection.CorrectCollectionScreen
import com.rdagent.assistant.ui.collection.DailyCollectionSummaryScreen
import com.rdagent.assistant.ui.collection.OutstandingCollectionsScreen
import com.rdagent.assistant.ui.collection.RecordCollectionScreen
import com.rdagent.assistant.ui.fund.AgentFundCustomerPickerScreen
import com.rdagent.assistant.ui.fund.AgentFundHistoryScreen
import com.rdagent.assistant.ui.fund.AgentFundSummaryScreen
import com.rdagent.assistant.ui.fund.CorrectFundingScreen
import com.rdagent.assistant.ui.fund.CorrectRecoveryScreen
import com.rdagent.assistant.ui.fund.FundingDetailScreen
import com.rdagent.assistant.ui.fund.OutstandingFundingsScreen
import com.rdagent.assistant.ui.fund.RecordFundingScreen
import com.rdagent.assistant.ui.fund.RecordRecoveryScreen
import com.rdagent.assistant.ui.fund.RecoveryDetailScreen
import com.rdagent.assistant.ui.account.RdAccountEditorScreen
import com.rdagent.assistant.ui.account.RdAccountListScreen
import com.rdagent.assistant.ui.installment.AccountInstallmentHistoryScreen
import com.rdagent.assistant.ui.installment.BulkInstallmentScreen
import com.rdagent.assistant.ui.installment.CorrectInstallmentScreen
import com.rdagent.assistant.ui.installment.GenerateInstallmentsScreen
import com.rdagent.assistant.ui.installment.InstallmentDetailScreen
import com.rdagent.assistant.ui.installment.InstallmentListScreen
import com.rdagent.assistant.ui.customer.CustomerEditorScreen
import com.rdagent.assistant.ui.customer.CustomerListScreen
import com.rdagent.assistant.ui.customer.CustomerProfileScreen
import com.rdagent.assistant.ui.home.HomeScreen
import com.rdagent.assistant.ui.lock.LockScreen
import com.rdagent.assistant.ui.theme.RDAgentAssistantTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RDAgentAssistantTheme {
                FoundationNavHost()
            }
        }
    }
}

@Composable
fun FoundationNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = AppNav.startDestination,
    ) {
        composable(AppNav.LOCK) {
            LockScreen(
                onUnlocked = {
                    navController.navigate(AppNav.HOME) {
                        popUpTo(AppNav.LOCK) {
                            inclusive = AppNav.removeLockFromBackStack
                        }
                    }
                },
            )
        }
        composable(AppNav.HOME) {
            HomeScreen(
                onOpenCustomers = { navController.navigate(AppNav.CUSTOMERS) },
                onOpenRdAccounts = { navController.navigate(AppNav.RD_ACCOUNTS) },
                onOpenInstallments = { navController.navigate(AppNav.INSTALLMENTS) },
                onOpenCollections = { navController.navigate(AppNav.COLLECTIONS) },
                onOpenAgentFunds = { navController.navigate(AppNav.AGENT_FUNDS) },
            )
        }
        composable(AppNav.CUSTOMERS) {
            CustomerListScreen(
                onBack = { navController.popBackStack() },
                onOpenCustomer = { id -> navController.navigate(AppNav.customerProfile(id)) },
                onCreate = { navController.navigate(AppNav.CUSTOMER_NEW) },
            )
        }
        composable(AppNav.CUSTOMER_NEW) {
            CustomerEditorScreen(
                onBack = { navController.popBackStack() },
                onSaved = { id ->
                    navController.navigate(AppNav.customerProfile(id)) {
                        popUpTo(AppNav.CUSTOMERS)
                    }
                },
            )
        }
        composable(
            route = AppNav.CUSTOMER_EDIT,
            arguments = listOf(navArgument("customerId") { type = NavType.LongType }),
        ) {
            CustomerEditorScreen(
                onBack = { navController.popBackStack() },
                onSaved = { id ->
                    navController.navigate(AppNav.customerProfile(id)) {
                        popUpTo(AppNav.CUSTOMERS)
                    }
                },
            )
        }
        composable(
            route = AppNav.CUSTOMER_PROFILE,
            arguments = listOf(navArgument("customerId") { type = NavType.LongType }),
        ) {
            CustomerProfileScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(AppNav.customerEdit(id)) },
                onAddAccount = { id -> navController.navigate(AppNav.rdAccountNewForCustomer(id)) },
                onOpenAccount = { id -> navController.navigate(AppNav.rdAccountDetail(id)) },
            )
        }
        composable(AppNav.RD_ACCOUNTS) {
            RdAccountListScreen(
                onBack = { navController.popBackStack() },
                onOpenAccount = { id -> navController.navigate(AppNav.rdAccountDetail(id)) },
                onCreate = { navController.navigate(AppNav.RD_ACCOUNT_NEW) },
            )
        }
        composable(AppNav.RD_ACCOUNT_NEW) {
            RdAccountEditorScreen(
                onBack = { navController.popBackStack() },
                onSaved = { id ->
                    navController.navigate(AppNav.rdAccountDetail(id)) {
                        popUpTo(AppNav.RD_ACCOUNT_NEW) { inclusive = true }
                    }
                },
            )
        }
        composable(
            route = AppNav.RD_ACCOUNT_NEW_FOR_CUSTOMER,
            arguments = listOf(navArgument("customerId") { type = NavType.LongType }),
        ) {
            RdAccountEditorScreen(
                onBack = { navController.popBackStack() },
                onSaved = { id ->
                    navController.navigate(AppNav.rdAccountDetail(id)) {
                        popUpTo(AppNav.RD_ACCOUNT_NEW_FOR_CUSTOMER) { inclusive = true }
                    }
                },
            )
        }
        composable(
            route = AppNav.RD_ACCOUNT_EDIT,
            arguments = listOf(navArgument("accountId") { type = NavType.LongType }),
        ) {
            RdAccountEditorScreen(
                onBack = { navController.popBackStack() },
                onSaved = { id ->
                    navController.navigate(AppNav.rdAccountDetail(id)) {
                        popUpTo(AppNav.RD_ACCOUNT_EDIT) { inclusive = true }
                    }
                },
            )
        }
        composable(
            route = AppNav.RD_ACCOUNT_DETAIL,
            arguments = listOf(navArgument("accountId") { type = NavType.LongType }),
        ) {
            RdAccountDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(AppNav.rdAccountEdit(id)) },
                onOpenHistory = { id -> navController.navigate(AppNav.installmentHistory(id)) },
                onGenerateInstallments = { id -> navController.navigate(AppNav.installmentGenerate(id)) },
            )
        }
        composable(AppNav.INSTALLMENTS) {
            InstallmentListScreen(
                onBack = { navController.popBackStack() },
                onOpenInstallment = { id -> navController.navigate(AppNav.installmentDetail(id)) },
                onOpenBulk = { navController.navigate(AppNav.INSTALLMENTS_BULK) },
            )
        }
        composable(AppNav.INSTALLMENTS_BULK) {
            BulkInstallmentScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = AppNav.INSTALLMENT_GENERATE,
            arguments = listOf(navArgument("accountId") { type = NavType.LongType }),
        ) {
            GenerateInstallmentsScreen(
                onBack = { navController.popBackStack() },
                onSaved = {
                    navController.popBackStack()
                },
            )
        }
        composable(
            route = AppNav.INSTALLMENT_HISTORY,
            arguments = listOf(navArgument("accountId") { type = NavType.LongType }),
        ) {
            AccountInstallmentHistoryScreen(
                onBack = { navController.popBackStack() },
                onOpenInstallment = { id -> navController.navigate(AppNav.installmentDetail(id)) },
            )
        }
        composable(
            route = AppNav.INSTALLMENT_CORRECT,
            arguments = listOf(navArgument("installmentId") { type = NavType.LongType }),
        ) {
            CorrectInstallmentScreen(
                onBack = { navController.popBackStack() },
                onSaved = { id ->
                    navController.navigate(AppNav.installmentDetail(id)) {
                        popUpTo(AppNav.INSTALLMENT_CORRECT) { inclusive = true }
                    }
                },
            )
        }
        composable(
            route = AppNav.INSTALLMENT_DETAIL,
            arguments = listOf(navArgument("installmentId") { type = NavType.LongType }),
        ) {
            InstallmentDetailScreen(
                onBack = { navController.popBackStack() },
                onCorrect = { id -> navController.navigate(AppNav.installmentCorrect(id)) },
            )
        }
        composable(AppNav.COLLECTIONS) {
            OutstandingCollectionsScreen(
                onBack = { navController.popBackStack() },
                onRecord = { navController.navigate(AppNav.COLLECTIONS_NEW) },
                onSummary = { navController.navigate(AppNav.COLLECTIONS_SUMMARY) },
                onAddMode = { navController.navigate(AppNav.COLLECTIONS_MODE_NEW) },
                onHistory = { navController.navigate(AppNav.COLLECTIONS_CUSTOMERS) },
            )
        }
        composable(AppNav.COLLECTIONS_NEW) {
            RecordCollectionScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(AppNav.COLLECTIONS_MODE_NEW) {
            AddPaymentModeScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(AppNav.COLLECTIONS_SUMMARY) {
            DailyCollectionSummaryScreen(onBack = { navController.popBackStack() })
        }
        composable(AppNav.COLLECTIONS_CUSTOMERS) {
            CollectionCustomerPickerScreen(
                onBack = { navController.popBackStack() },
                onOpenCustomer = { id -> navController.navigate(AppNav.collectionHistory(id)) },
            )
        }
        composable(
            route = AppNav.COLLECTIONS_HISTORY,
            arguments = listOf(navArgument("customerId") { type = NavType.LongType }),
        ) {
            CollectionHistoryScreen(
                onBack = { navController.popBackStack() },
                onOpenCollection = { id -> navController.navigate(AppNav.collectionDetail(id)) },
            )
        }
        composable(
            route = AppNav.COLLECTIONS_CORRECT,
            arguments = listOf(navArgument("collectionId") { type = NavType.LongType }),
        ) {
            CorrectCollectionScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = AppNav.COLLECTIONS_DETAIL,
            arguments = listOf(navArgument("collectionId") { type = NavType.LongType }),
        ) {
            CollectionDetailScreen(
                onBack = { navController.popBackStack() },
                onCorrect = { id -> navController.navigate(AppNav.collectionCorrect(id)) },
            )
        }
        composable(AppNav.AGENT_FUNDS) {
            OutstandingFundingsScreen(
                onBack = { navController.popBackStack() },
                onRecord = { navController.navigate(AppNav.AGENT_FUNDS_NEW) },
                onRecover = { navController.navigate(AppNav.AGENT_FUNDS_RECOVER) },
                onSummary = { navController.navigate(AppNav.AGENT_FUNDS_SUMMARY) },
                onHistory = { navController.navigate(AppNav.AGENT_FUNDS_CUSTOMERS) },
            )
        }
        composable(AppNav.AGENT_FUNDS_NEW) {
            RecordFundingScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(AppNav.AGENT_FUNDS_RECOVER) {
            RecordRecoveryScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(AppNav.AGENT_FUNDS_SUMMARY) {
            AgentFundSummaryScreen(onBack = { navController.popBackStack() })
        }
        composable(AppNav.AGENT_FUNDS_CUSTOMERS) {
            AgentFundCustomerPickerScreen(
                onBack = { navController.popBackStack() },
                onOpenCustomer = { id -> navController.navigate(AppNav.agentFundHistory(id)) },
            )
        }
        composable(
            route = AppNav.AGENT_FUNDS_HISTORY,
            arguments = listOf(navArgument("customerId") { type = NavType.LongType }),
        ) {
            AgentFundHistoryScreen(
                onBack = { navController.popBackStack() },
                onOpenFunding = { id -> navController.navigate(AppNav.agentFundDetail(id)) },
                onOpenRecovery = { id -> navController.navigate(AppNav.agentRecoveryDetail(id)) },
            )
        }
        composable(
            route = AppNav.AGENT_FUNDS_RECOVERY_CORRECT,
            arguments = listOf(navArgument("recoveryId") { type = NavType.LongType }),
        ) {
            CorrectRecoveryScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = AppNav.AGENT_FUNDS_RECOVERY_DETAIL,
            arguments = listOf(navArgument("recoveryId") { type = NavType.LongType }),
        ) {
            RecoveryDetailScreen(
                onBack = { navController.popBackStack() },
                onCorrect = { id -> navController.navigate(AppNav.agentRecoveryCorrect(id)) },
            )
        }
        composable(
            route = AppNav.AGENT_FUNDS_CORRECT,
            arguments = listOf(navArgument("fundingId") { type = NavType.LongType }),
        ) {
            CorrectFundingScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = AppNav.AGENT_FUNDS_DETAIL,
            arguments = listOf(navArgument("fundingId") { type = NavType.LongType }),
        ) {
            FundingDetailScreen(
                onBack = { navController.popBackStack() },
                onCorrect = { id -> navController.navigate(AppNav.agentFundCorrect(id)) },
            )
        }
    }
}
