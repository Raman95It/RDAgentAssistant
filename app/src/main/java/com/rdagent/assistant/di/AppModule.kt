package com.rdagent.assistant.di

import android.content.Context
import androidx.room.Room
import com.rdagent.assistant.data.customer.CustomerPhotoStore
import com.rdagent.assistant.data.customer.RoomCustomerRepository
import com.rdagent.assistant.data.db.AppDatabase
import com.rdagent.assistant.data.db.CustomerDao
import com.rdagent.assistant.data.db.FoundationMarkerDao
import com.rdagent.assistant.data.account.RoomRdAccountRepository
import com.rdagent.assistant.data.db.InstallmentDao
import com.rdagent.assistant.data.db.BulkInstallmentRunDao
import com.rdagent.assistant.data.db.MIGRATION_1_2
import com.rdagent.assistant.data.db.MIGRATION_2_3
import com.rdagent.assistant.data.db.MIGRATION_3_4
import com.rdagent.assistant.data.collection.RoomCustomerCollectionRepository
import com.rdagent.assistant.data.db.CustomerCollectionDao
import com.rdagent.assistant.data.db.MIGRATION_4_5
import com.rdagent.assistant.data.db.MIGRATION_5_6
import com.rdagent.assistant.data.db.MIGRATION_6_7
import com.rdagent.assistant.data.fund.RoomAgentFundRepository
import com.rdagent.assistant.data.db.AgentFundDao
import com.rdagent.assistant.domain.collection.AddPaymentModeUseCase
import com.rdagent.assistant.domain.collection.CorrectCustomerCollectionUseCase
import com.rdagent.assistant.domain.collection.CustomerCollectionRepository
import com.rdagent.assistant.domain.collection.DailyCollectionSummaryUseCase
import com.rdagent.assistant.domain.collection.GetCustomerCollectionUseCase
import com.rdagent.assistant.domain.collection.ListCollectionAuditsUseCase
import com.rdagent.assistant.domain.collection.ListCustomerCollectionsUseCase
import com.rdagent.assistant.domain.collection.ListOutstandingInstallmentsUseCase
import com.rdagent.assistant.domain.collection.ListPaymentModesUseCase
import com.rdagent.assistant.domain.collection.RecordCustomerCollectionUseCase
import com.rdagent.assistant.domain.collection.ReverseCustomerCollectionUseCase
import com.rdagent.assistant.domain.fund.AgentFundRepository
import com.rdagent.assistant.domain.fund.AgentFundSummaryUseCase
import com.rdagent.assistant.domain.fund.CorrectAgentFundingUseCase
import com.rdagent.assistant.domain.fund.CorrectAgentRecoveryUseCase
import com.rdagent.assistant.domain.fund.GetAgentFundingUseCase
import com.rdagent.assistant.domain.fund.GetAgentRecoveryUseCase
import com.rdagent.assistant.domain.fund.ListAgentFundHistoryUseCase
import com.rdagent.assistant.domain.fund.ListCustomerInstallmentsUseCase
import com.rdagent.assistant.domain.fund.ListFundingAuditsUseCase
import com.rdagent.assistant.domain.fund.ListOutstandingFundingsUseCase
import com.rdagent.assistant.domain.fund.ListRecoveryAuditsUseCase
import com.rdagent.assistant.domain.fund.RecordAgentFundingUseCase
import com.rdagent.assistant.domain.fund.RecordAgentRecoveryUseCase
import com.rdagent.assistant.domain.fund.ReverseAgentFundingUseCase
import com.rdagent.assistant.domain.fund.ReverseAgentRecoveryUseCase
import com.rdagent.assistant.data.db.RdAccountDao
import com.rdagent.assistant.data.installment.RoomBulkInstallmentRunRepository
import com.rdagent.assistant.data.installment.RoomInstallmentRepository
import com.rdagent.assistant.domain.installment.BulkInstallmentRunRepository
import com.rdagent.assistant.domain.installment.CorrectInstallmentUseCase
import com.rdagent.assistant.domain.installment.PlaceBulkInstallmentRunUseCase
import com.rdagent.assistant.domain.installment.PreviewBulkInstallmentRunUseCase
import com.rdagent.assistant.domain.installment.GenerateInstallmentsUseCase
import com.rdagent.assistant.domain.installment.GetInstallmentUseCase
import com.rdagent.assistant.domain.installment.InstallmentRepository
import com.rdagent.assistant.domain.installment.ListInstallmentCorrectionsUseCase
import com.rdagent.assistant.domain.installment.ListInstallmentsForAccountUseCase
import com.rdagent.assistant.domain.installment.ListOverdueInstallmentsUseCase
import com.rdagent.assistant.domain.installment.ListUpcomingInstallmentsUseCase
import com.rdagent.assistant.domain.installment.NextInstallmentNumberUseCase
import com.rdagent.assistant.domain.account.GetRdAccountUseCase
import com.rdagent.assistant.domain.account.ListRdAccountsForCustomerUseCase
import com.rdagent.assistant.domain.account.RdAccountRepository
import com.rdagent.assistant.domain.account.SaveRdAccountUseCase
import com.rdagent.assistant.domain.account.SearchRdAccountsUseCase
import com.rdagent.assistant.domain.customer.CustomerRepository
import com.rdagent.assistant.domain.customer.GetCustomerUseCase
import com.rdagent.assistant.domain.customer.SaveCustomerUseCase
import com.rdagent.assistant.domain.customer.SearchCustomersUseCase
import com.rdagent.assistant.domain.customer.SetCustomerActiveUseCase
import java.io.File
import com.rdagent.assistant.data.lock.EncryptedPinStore
import com.rdagent.assistant.domain.lock.CheckPinUseCase
import com.rdagent.assistant.domain.lock.CreatePinUseCase
import com.rdagent.assistant.domain.lock.PinHasher
import com.rdagent.assistant.domain.lock.PinRepository
import com.rdagent.assistant.domain.lock.RecordBiometricUnlockUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "rd-agent-assistant.db",
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
            .addCallback(AppDatabase.seedModes)
            .build()
    }

    @Provides
    fun provideCustomerDao(database: AppDatabase): CustomerDao = database.customerDao()

    @Provides
    @Singleton
    fun provideCustomerPhotoStore(@ApplicationContext context: Context): CustomerPhotoStore {
        return CustomerPhotoStore(File(context.filesDir, "customer-photos"))
    }

    @Provides
    @Singleton
    fun provideCustomerRepository(repository: RoomCustomerRepository): CustomerRepository = repository

    @Provides
    fun provideSaveCustomerUseCase(repository: CustomerRepository): SaveCustomerUseCase {
        return SaveCustomerUseCase(repository)
    }

    @Provides
    fun provideSetCustomerActiveUseCase(repository: CustomerRepository): SetCustomerActiveUseCase {
        return SetCustomerActiveUseCase(repository)
    }

    @Provides
    fun provideGetCustomerUseCase(repository: CustomerRepository): GetCustomerUseCase {
        return GetCustomerUseCase(repository)
    }

    @Provides
    fun provideSearchCustomersUseCase(repository: CustomerRepository): SearchCustomersUseCase {
        return SearchCustomersUseCase(repository)
    }

    @Provides
    fun provideRdAccountDao(database: AppDatabase): RdAccountDao = database.rdAccountDao()

    @Provides
    @Singleton
    fun provideRdAccountRepository(repository: RoomRdAccountRepository): RdAccountRepository = repository

    @Provides
    fun provideSaveRdAccountUseCase(
        accounts: RdAccountRepository,
        customers: CustomerRepository,
    ): SaveRdAccountUseCase {
        return SaveRdAccountUseCase(accounts, customers)
    }

    @Provides
    fun provideGetRdAccountUseCase(accounts: RdAccountRepository): GetRdAccountUseCase {
        return GetRdAccountUseCase(accounts)
    }

    @Provides
    fun provideSearchRdAccountsUseCase(accounts: RdAccountRepository): SearchRdAccountsUseCase {
        return SearchRdAccountsUseCase(accounts)
    }

    @Provides
    fun provideListRdAccountsForCustomerUseCase(
        accounts: RdAccountRepository,
    ): ListRdAccountsForCustomerUseCase {
        return ListRdAccountsForCustomerUseCase(accounts)
    }

    @Provides
    fun provideInstallmentDao(database: AppDatabase): InstallmentDao = database.installmentDao()

    @Provides
    @Singleton
    fun provideInstallmentRepository(repository: RoomInstallmentRepository): InstallmentRepository = repository

    @Provides
    fun provideGenerateInstallmentsUseCase(
        installments: InstallmentRepository,
        accounts: RdAccountRepository,
    ): GenerateInstallmentsUseCase {
        return GenerateInstallmentsUseCase(installments, accounts)
    }

    @Provides
    fun provideCorrectInstallmentUseCase(
        installments: InstallmentRepository,
        collections: CustomerCollectionRepository,
    ): CorrectInstallmentUseCase {
        return CorrectInstallmentUseCase(installments, collections)
    }

    @Provides
    fun provideNextInstallmentNumberUseCase(installments: InstallmentRepository): NextInstallmentNumberUseCase {
        return NextInstallmentNumberUseCase(installments)
    }

    @Provides
    fun provideGetInstallmentUseCase(installments: InstallmentRepository): GetInstallmentUseCase {
        return GetInstallmentUseCase(installments)
    }

    @Provides
    fun provideListInstallmentCorrectionsUseCase(
        installments: InstallmentRepository,
    ): ListInstallmentCorrectionsUseCase {
        return ListInstallmentCorrectionsUseCase(installments)
    }

    @Provides
    fun provideListInstallmentsForAccountUseCase(
        installments: InstallmentRepository,
    ): ListInstallmentsForAccountUseCase {
        return ListInstallmentsForAccountUseCase(installments)
    }

    @Provides
    fun provideListUpcomingInstallmentsUseCase(
        installments: InstallmentRepository,
    ): ListUpcomingInstallmentsUseCase {
        return ListUpcomingInstallmentsUseCase(installments)
    }

    @Provides
    fun provideListOverdueInstallmentsUseCase(
        installments: InstallmentRepository,
    ): ListOverdueInstallmentsUseCase {
        return ListOverdueInstallmentsUseCase(installments)
    }

    @Provides
    fun provideBulkInstallmentRunDao(database: AppDatabase): BulkInstallmentRunDao {
        return database.bulkInstallmentRunDao()
    }

    @Provides
    @Singleton
    fun provideBulkInstallmentRunRepository(
        repository: RoomBulkInstallmentRunRepository,
    ): BulkInstallmentRunRepository = repository

    @Provides
    fun providePreviewBulkInstallmentRunUseCase(
        accounts: RdAccountRepository,
        installments: InstallmentRepository,
        runs: BulkInstallmentRunRepository,
    ): PreviewBulkInstallmentRunUseCase {
        return PreviewBulkInstallmentRunUseCase(accounts, installments, runs)
    }

    @Provides
    fun providePlaceBulkInstallmentRunUseCase(
        preview: PreviewBulkInstallmentRunUseCase,
        runs: BulkInstallmentRunRepository,
    ): PlaceBulkInstallmentRunUseCase {
        return PlaceBulkInstallmentRunUseCase(preview, runs)
    }

    @Provides
    fun provideCustomerCollectionDao(database: AppDatabase): CustomerCollectionDao {
        return database.customerCollectionDao()
    }

    @Provides
    @Singleton
    fun provideCustomerCollectionRepository(
        repository: RoomCustomerCollectionRepository,
    ): CustomerCollectionRepository = repository

    @Provides
    fun provideRecordCustomerCollectionUseCase(
        customers: CustomerRepository,
        accounts: RdAccountRepository,
        installments: InstallmentRepository,
        collections: CustomerCollectionRepository,
    ): RecordCustomerCollectionUseCase {
        return RecordCustomerCollectionUseCase(customers, accounts, installments, collections)
    }

    @Provides
    fun provideAddPaymentModeUseCase(collections: CustomerCollectionRepository): AddPaymentModeUseCase {
        return AddPaymentModeUseCase(collections)
    }

    @Provides
    fun provideCorrectCustomerCollectionUseCase(
        installments: InstallmentRepository,
        collections: CustomerCollectionRepository,
    ): CorrectCustomerCollectionUseCase {
        return CorrectCustomerCollectionUseCase(installments, collections)
    }

    @Provides
    fun provideReverseCustomerCollectionUseCase(
        collections: CustomerCollectionRepository,
    ): ReverseCustomerCollectionUseCase {
        return ReverseCustomerCollectionUseCase(collections)
    }

    @Provides
    fun provideListPaymentModesUseCase(collections: CustomerCollectionRepository): ListPaymentModesUseCase {
        return ListPaymentModesUseCase(collections)
    }

    @Provides
    fun provideGetCustomerCollectionUseCase(
        collections: CustomerCollectionRepository,
    ): GetCustomerCollectionUseCase {
        return GetCustomerCollectionUseCase(collections)
    }

    @Provides
    fun provideListCollectionAuditsUseCase(
        collections: CustomerCollectionRepository,
    ): ListCollectionAuditsUseCase {
        return ListCollectionAuditsUseCase(collections)
    }

    @Provides
    fun provideListOutstandingInstallmentsUseCase(
        collections: CustomerCollectionRepository,
    ): ListOutstandingInstallmentsUseCase {
        return ListOutstandingInstallmentsUseCase(collections)
    }

    @Provides
    fun provideListCustomerCollectionsUseCase(
        collections: CustomerCollectionRepository,
    ): ListCustomerCollectionsUseCase {
        return ListCustomerCollectionsUseCase(collections)
    }

    @Provides
    fun provideDailyCollectionSummaryUseCase(
        collections: CustomerCollectionRepository,
    ): DailyCollectionSummaryUseCase {
        return DailyCollectionSummaryUseCase(collections)
    }

    @Provides
    fun provideAgentFundDao(database: AppDatabase): AgentFundDao = database.agentFundDao()

    @Provides
    @Singleton
    fun provideAgentFundRepository(repository: RoomAgentFundRepository): AgentFundRepository = repository

    @Provides
    fun provideRecordAgentFundingUseCase(
        customers: CustomerRepository,
        accounts: RdAccountRepository,
        installments: InstallmentRepository,
        funds: AgentFundRepository,
    ): RecordAgentFundingUseCase {
        return RecordAgentFundingUseCase(customers, accounts, installments, funds)
    }

    @Provides
    fun provideRecordAgentRecoveryUseCase(
        customers: CustomerRepository,
        funds: AgentFundRepository,
    ): RecordAgentRecoveryUseCase {
        return RecordAgentRecoveryUseCase(customers, funds)
    }

    @Provides
    fun provideCorrectAgentFundingUseCase(funds: AgentFundRepository): CorrectAgentFundingUseCase {
        return CorrectAgentFundingUseCase(funds)
    }

    @Provides
    fun provideCorrectAgentRecoveryUseCase(funds: AgentFundRepository): CorrectAgentRecoveryUseCase {
        return CorrectAgentRecoveryUseCase(funds)
    }

    @Provides
    fun provideReverseAgentFundingUseCase(funds: AgentFundRepository): ReverseAgentFundingUseCase {
        return ReverseAgentFundingUseCase(funds)
    }

    @Provides
    fun provideReverseAgentRecoveryUseCase(funds: AgentFundRepository): ReverseAgentRecoveryUseCase {
        return ReverseAgentRecoveryUseCase(funds)
    }

    @Provides
    fun provideListOutstandingFundingsUseCase(funds: AgentFundRepository): ListOutstandingFundingsUseCase {
        return ListOutstandingFundingsUseCase(funds)
    }

    @Provides
    fun provideListAgentFundHistoryUseCase(funds: AgentFundRepository): ListAgentFundHistoryUseCase {
        return ListAgentFundHistoryUseCase(funds)
    }

    @Provides
    fun provideListCustomerInstallmentsUseCase(
        accounts: RdAccountRepository,
        installments: InstallmentRepository,
    ): ListCustomerInstallmentsUseCase {
        return ListCustomerInstallmentsUseCase(accounts, installments)
    }

    @Provides
    fun provideGetAgentFundingUseCase(funds: AgentFundRepository): GetAgentFundingUseCase {
        return GetAgentFundingUseCase(funds)
    }

    @Provides
    fun provideGetAgentRecoveryUseCase(funds: AgentFundRepository): GetAgentRecoveryUseCase {
        return GetAgentRecoveryUseCase(funds)
    }

    @Provides
    fun provideListFundingAuditsUseCase(funds: AgentFundRepository): ListFundingAuditsUseCase {
        return ListFundingAuditsUseCase(funds)
    }

    @Provides
    fun provideListRecoveryAuditsUseCase(funds: AgentFundRepository): ListRecoveryAuditsUseCase {
        return ListRecoveryAuditsUseCase(funds)
    }

    @Provides
    fun provideAgentFundSummaryUseCase(funds: AgentFundRepository): AgentFundSummaryUseCase {
        return AgentFundSummaryUseCase(funds)
    }

    @Provides
    fun provideFoundationMarkerDao(database: AppDatabase): FoundationMarkerDao {
        return database.foundationMarkerDao()
    }

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }

    @Provides
    @Singleton
    fun providePinHasher(): PinHasher = PinHasher()

    @Provides
    @Singleton
    fun providePinRepository(store: EncryptedPinStore): PinRepository = store

    @Provides
    fun provideCreatePinUseCase(repository: PinRepository): CreatePinUseCase {
        return CreatePinUseCase(repository)
    }

    @Provides
    fun provideCheckPinUseCase(repository: PinRepository): CheckPinUseCase {
        return CheckPinUseCase(repository)
    }

    @Provides
    fun provideRecordBiometricUnlockUseCase(repository: PinRepository): RecordBiometricUnlockUseCase {
        return RecordBiometricUnlockUseCase(repository)
    }
}
