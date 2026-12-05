package com.abosmra.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abosmra.app.data.AppDatabase
import com.abosmra.app.data.Backup
import com.abosmra.app.data.BackupException
import com.abosmra.app.data.Customer
import com.abosmra.app.data.CustomerPayment
import com.abosmra.app.data.Deleted
import com.abosmra.app.data.Factory
import com.abosmra.app.data.FactoryPayment
import com.abosmra.app.data.Prefs
import com.abosmra.app.data.Refill
import com.abosmra.app.data.Repository
import com.abosmra.app.data.Sale
import com.abosmra.app.data.Settings
import com.abosmra.app.data.ThemeMode
import com.abosmra.app.data.Trash
import com.abosmra.app.data.UiPrefs
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.buildState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ImportResult {
    data object Success : ImportResult
    data class Failure(val reason: BackupException.Reason) : ImportResult
}

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.get(app)
    val repo = Repository(db)
    val prefs = Prefs(app)

    val state: StateFlow<AppState> = repo.data
        .map { buildState(it.customers, it.sales, it.payments, it.factories, it.refills, it.factoryPayments, it.settings) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppState())

    val trash: StateFlow<Trash> = repo.trash.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Trash())
    val ui: StateFlow<UiPrefs> get() = prefs.state

    // ---------------------------------------------------------------- قفل التطبيق
    private val _locked = MutableStateFlow(prefs.state.value.lockEnabled)
    val locked: StateFlow<Boolean> = _locked.asStateFlow()

    fun lockIfEnabled() {
        if (prefs.state.value.lockEnabled) _locked.value = true
    }

    fun unlock() {
        _locked.value = false
    }

    fun tryPin(pin: String): Boolean = prefs.checkPin(pin).also { if (it) _locked.value = false }

    init {
        viewModelScope.launch { runCatching { repo.purgeTrash() } }
    }

    /** طلب من الرئيسية لفتح قائمة الزبائن على فلتر «المتأخرون» */
    val showOverdueRequest = MutableStateFlow(false)

    // ---------------------------------------------------------------- حفظ
    fun saveCustomer(c: Customer, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch { onDone(repo.saveCustomer(c)) }
    }

    fun saveFactory(f: Factory, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch { onDone(repo.saveFactory(f)) }
    }

    fun saveSale(s: Sale) {
        viewModelScope.launch { repo.saveSale(s) }
    }

    fun savePayment(p: CustomerPayment) {
        viewModelScope.launch { repo.savePayment(p) }
    }

    fun saveRefill(r: Refill) {
        viewModelScope.launch { repo.saveRefill(r) }
    }

    fun saveFactoryPayment(p: FactoryPayment) {
        viewModelScope.launch { repo.saveFactoryPayment(p) }
    }

    fun saveSettings(s: Settings) {
        viewModelScope.launch { repo.saveSettings(s) }
    }

    // ---------------------------------------------------------------- حذف ناعم مع تراجع
    fun deleteCustomer(id: Long, onDeleted: (Deleted) -> Unit) = launchDelete(onDeleted) { repo.deleteCustomer(id) }
    fun deleteFactory(id: Long, onDeleted: (Deleted) -> Unit) = launchDelete(onDeleted) { repo.deleteFactory(id) }
    fun deleteSale(id: Long, onDeleted: (Deleted) -> Unit) = launchDelete(onDeleted) { repo.deleteSale(id) }
    fun deletePayment(id: Long, onDeleted: (Deleted) -> Unit) = launchDelete(onDeleted) { repo.deletePayment(id) }
    fun deleteRefill(id: Long, onDeleted: (Deleted) -> Unit) = launchDelete(onDeleted) { repo.deleteRefill(id) }
    fun deleteFactoryPayment(id: Long, onDeleted: (Deleted) -> Unit) = launchDelete(onDeleted) { repo.deleteFactoryPayment(id) }

    private fun launchDelete(onDeleted: (Deleted) -> Unit, block: suspend () -> Deleted) {
        viewModelScope.launch { onDeleted(block()) }
    }

    fun restore(item: Deleted) {
        viewModelScope.launch { repo.restore(item) }
    }

    fun purge(item: Deleted) {
        viewModelScope.launch { repo.purge(item) }
    }

    fun emptyTrash() {
        viewModelScope.launch { repo.purgeTrash(days = 0) }
    }

    // ---------------------------------------------------------------- نسخ احتياطي
    suspend fun exportJson(): String = withContext(Dispatchers.Default) { Backup.toJson(repo.snapshot()) }

    suspend fun importJson(text: String): ImportResult = withContext(Dispatchers.Default) {
        try {
            repo.replaceAll(Backup.fromJson(text))
            ImportResult.Success
        } catch (e: BackupException) {
            ImportResult.Failure(e.reason)
        } catch (e: Exception) {
            ImportResult.Failure(BackupException.Reason.CORRUPT)
        }
    }

    fun markBackedUp() = prefs.setLastBackup(System.currentTimeMillis())

    // ---------------------------------------------------------------- المظهر
    fun setTheme(m: ThemeMode) = prefs.setThemeMode(m)
}
