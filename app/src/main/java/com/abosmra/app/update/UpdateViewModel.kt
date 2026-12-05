package com.abosmra.app.update

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abosmra.app.BuildConfig
import kotlinx.coroutines.flow.StateFlow
import java.io.File

/** يربط [UpdateEngine] بدورة حياة الشاشة. يبقى حيًّا طوال بقاء النشاط فلا يضيع التنزيل بالتنقل بين الشاشات. */
class UpdateViewModel(app: Application) : AndroidViewModel(app), UpdateController {

    private val engine = UpdateEngine(
        scope = viewModelScope,
        repo = UpdateRepository(),
        updatesDir = File(app.cacheDir, "updates"),
        current = Version.parse(BuildConfig.VERSION_NAME) ?: Version.of(0),
        verify = { file -> ApkVerifier.check(app, file) },
    )

    init {
        engine.cleanup()
    }

    override val state: StateFlow<UpdateState> get() = engine.state
    override fun check() = engine.check()
    override fun download() = engine.download()
    override fun cancel() = engine.cancel()
}
