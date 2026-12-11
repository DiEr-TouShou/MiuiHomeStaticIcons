package io.github.diertoushou.miuihomestaticicons

import android.app.Application
import io.github.libxposed.service.XposedService
import io.github.libxposed.service.XposedServiceHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class App : Application(), XposedServiceHelper.OnServiceListener {

    companion object {
        private val _service = MutableStateFlow<XposedService?>(null)
        val service: StateFlow<XposedService?> = _service.asStateFlow()
    }

    override fun onCreate() {
        super.onCreate()
        // Direct Boot safe: do not touch credential-encrypted storage here
        XposedServiceHelper.registerListener(this)
    }

    override fun onServiceBind(service: XposedService) {
        _service.value = service
    }

    override fun onServiceDied(service: XposedService) {
        if (_service.value === service) {
            _service.value = null
        }
    }
}
