package com.abosmra.app.screenshots

import com.abosmra.app.update.UpdateController
import com.abosmra.app.update.UpdateState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** محرّك تحديث ثابت للقطات الشاشة: يعرض الحالة المطلوبة بلا شبكة */
class FakeUpdateController(initial: UpdateState = UpdateState.Idle) : UpdateController {
    override val state: StateFlow<UpdateState> = MutableStateFlow(initial)
    override fun check() {}
    override fun download() {}
    override fun cancel() {}
}
