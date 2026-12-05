package com.abosmra.app.update

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** حالات بطاقة «تحديث التطبيق» في الإعدادات */
sealed interface UpdateState {
    /** لم يضغط المستخدم شيئًا بعد */
    data object Idle : UpdateState

    data object Checking : UpdateState

    /** النسخة المثبّتة هي الأحدث */
    data object UpToDate : UpdateState

    /** يوجد إصدار أحدث لم يُنزَّل بعد */
    data class Available(val release: ReleaseInfo) : UpdateState

    /** [total] = -1 إن كان الحجم غير معروف */
    data class Downloading(val release: ReleaseInfo, val done: Long, val total: Long) : UpdateState

    /** نُزّل الملف وفُحص؛ ينتظر ضغط «تثبيت» */
    data class Ready(val release: ReleaseInfo, val file: File) : UpdateState

    /** فشلت خطوة؛ [release] غير فارغ إن كان الفشل أثناء/بعد معرفة الإصدار (تُعاد المحاولة من التنزيل) */
    data class Failed(val error: UpdateError, val release: ReleaseInfo? = null) : UpdateState
}

/** ما تحتاجه الواجهة من محرّك التحديث (يسهّل استبداله ببيانات تجريبية في لقطات الشاشة) */
interface UpdateController {
    val state: StateFlow<UpdateState>

    /** يسأل GitHub عن أحدث إصدار. يتجاهل الضغط إن كانت عملية جارية. */
    fun check()

    /** ينزّل الإصدار المعروض ويفحصه. */
    fun download()

    /** يوقف التحقق الجاري (يعود إلى البداية)، أو التنزيل الجاري، أو يتخلّى عن ملف جاهز (يعود إلى «يتوفر إصدار»). */
    fun cancel()
}

/**
 * آلة حالات التحديث. بلا اعتماد على أندرويد: الفاحص ([verify]) والمجلد والنسخة الحالية تُمرَّر من الخارج.
 *
 * الشبكة لا تُستعمل إلا داخل [check] و[download] — أي بعد ضغط المستخدم الزر صراحة.
 */
class UpdateEngine(
    private val scope: CoroutineScope,
    private val repo: UpdateRepository,
    private val updatesDir: File,
    private val current: Version,
    /** يفحص الملف المنزَّل (الحزمة والتوقيع والرقم). null = سليم. */
    private val verify: (File) -> UpdateError?,
) : UpdateController {

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    override val state: StateFlow<UpdateState> = _state.asStateFlow()

    private var job: Job? = null
    private var cleanupJob: Job? = null

    /** ينظّف بقايا تنزيلات سابقة (تُستدعى عند إنشاء المحرّك). التنزيل الجديد ينتظرها فلا يتصادمان على الملفات. */
    fun cleanup() {
        cleanupJob = scope.launch(Dispatchers.IO) { clearDir() }
    }

    override fun check() {
        if (job?.isActive == true) return
        if (_state.value is UpdateState.Ready) return
        job = scope.launch {
            _state.value = UpdateState.Checking
            _state.value = try {
                val info = repo.latest()
                if (info.version > current) UpdateState.Available(info) else UpdateState.UpToDate
            } catch (e: CancellationException) {
                throw e
            } catch (e: UpdateException) {
                UpdateState.Failed(e.error)
            } catch (e: Exception) {
                UpdateState.Failed(UpdateError.UNKNOWN)
            }
        }
    }

    override fun download() {
        if (job?.isActive == true) return
        val release = when (val s = _state.value) {
            is UpdateState.Available -> s.release
            is UpdateState.Failed -> s.release ?: return
            else -> return
        }
        // تنزيل ملغى قبل لحظات قد لا يكون أنهى تنظيف ملفاته: ننتظره حتى لا يحذف ملف التنزيل الجديد
        val earlier = listOfNotNull(cleanupJob, job)
        job = scope.launch {
            earlier.forEach { it.join() }
            _state.value = UpdateState.Downloading(release, 0L, release.sizeBytes ?: -1L)
            val dest = File(updatesDir, "AboSmra-${release.displayVersion}.apk")
            try {
                withContext(Dispatchers.IO) { clearDir() }
                repo.download(release, dest) { done, total ->
                    _state.update { if (it is UpdateState.Downloading) it.copy(done = done, total = total) else it }
                }
                val problem = withContext(Dispatchers.IO) { verify(dest) }
                if (problem != null) {
                    withContext(Dispatchers.IO) { dest.delete() }
                    _state.value = UpdateState.Failed(problem, release)
                } else {
                    _state.value = UpdateState.Ready(release, dest)
                }
            } catch (e: CancellationException) {
                dest.delete()
                throw e
            } catch (e: UpdateException) {
                dest.delete()
                // إن ألغى المستخدم في اللحظة نفسها فلا نكتب فوق حالة الإلغاء
                if (isActive) _state.value = UpdateState.Failed(e.error, release)
            } catch (e: Exception) {
                dest.delete()
                if (isActive) _state.value = UpdateState.Failed(UpdateError.UNKNOWN, release)
            }
        }
    }

    override fun cancel() {
        val release: ReleaseInfo
        val ready: File?
        when (val s = _state.value) {
            UpdateState.Checking -> {
                job?.cancel()
                _state.value = UpdateState.Idle
                return
            }
            is UpdateState.Downloading -> {
                release = s.release
                ready = null
            }
            is UpdateState.Ready -> {
                release = s.release
                ready = s.file
            }
            else -> return
        }
        // الملف الجزئي يحذفه التنزيل الملغى نفسه؛ الملف الجاهز نحذفه هنا (عملية سريعة)
        job?.cancel()
        ready?.delete()
        _state.value = UpdateState.Available(release)
    }

    private fun clearDir() {
        updatesDir.listFiles()?.forEach { it.delete() }
    }
}
