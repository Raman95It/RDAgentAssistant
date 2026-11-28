package com.rdagent.assistant.di

import android.content.Context
import androidx.room.Room
import com.rdagent.assistant.data.customer.CustomerPhotoStore
import com.rdagent.assistant.data.customer.RoomCustomerRepository
import com.rdagent.assistant.data.db.AppDatabase
import com.rdagent.assistant.data.db.CustomerDao
import com.rdagent.assistant.data.db.FoundationMarkerDao
import com.rdagent.assistant.data.db.MIGRATION_1_2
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
        ).addMigrations(MIGRATION_1_2).build()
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
