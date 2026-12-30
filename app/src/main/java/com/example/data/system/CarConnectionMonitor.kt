package com.example.data.system

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.car.app.connection.CarConnection
import androidx.lifecycle.Observer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn

enum class CarConnectionStatus(
    val labelVi: String,
    val descriptionVi: String,
    val isConnected: Boolean
) {
    NOT_CONNECTED(
        labelVi = "Chưa kết nối Android Auto",
        descriptionVi = "Cắm cáp USB dữ liệu hoặc kết nối không dây để đưa ứng dụng lên màn hình xe.",
        isConnected = false
    ),
    PROJECTION(
        labelVi = "Đang kết nối Android Auto",
        descriptionVi = "Cầu nối đã sẵn sàng. Các ứng dụng an toàn đang đồng bộ lên màn hình ô tô.",
        isConnected = true
    ),
    NATIVE(
        labelVi = "Android Automotive OS",
        descriptionVi = "Thiết bị đang chạy hệ điều hành tích hợp trực tiếp trên màn hình ô tô.",
        isConnected = true
    ),
    UNKNOWN(
        labelVi = "Đang kiểm tra kết nối",
        descriptionVi = "Đang chờ phản hồi trạng thái từ hệ thống Android Auto.",
        isConnected = false
    )
}

class CarConnectionMonitor(private val context: Context) {
    private fun hasCarConnectionProvider(): Boolean {
        val pm = context.packageManager
        val provider = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.resolveContentProvider(
                    CAR_CONNECTION_AUTHORITY,
                    PackageManager.ComponentInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                pm.resolveContentProvider(CAR_CONNECTION_AUTHORITY, 0)
            }
        }.getOrNull()
        return provider != null
    }

    private fun readFallbackUiModeStatus(): CarConnectionStatus {
        val uiModeManager = context.getSystemService(UiModeManager::class.java)
        return if (uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_CAR) {
            CarConnectionStatus.PROJECTION
        } else {
            CarConnectionStatus.NOT_CONNECTED
        }
    }

    fun observeStatus(): Flow<CarConnectionStatus> = callbackFlow {
        // Guard against ActivityThread logging "Failed to find provider info for androidx.car.app.connection"
        // on devices/emulators where Android Auto host is not installed.
        if (!hasCarConnectionProvider()) {
            trySend(readFallbackUiModeStatus())
            awaitClose { }
            return@callbackFlow
        }

        val liveData = runCatching { CarConnection(context.applicationContext).type }.getOrNull()
        if (liveData == null) {
            trySend(readFallbackUiModeStatus())
            awaitClose { }
            return@callbackFlow
        }

        val observer = Observer<Int> { state ->
            val mapped = when (state) {
                CarConnection.CONNECTION_TYPE_PROJECTION -> CarConnectionStatus.PROJECTION
                CarConnection.CONNECTION_TYPE_NATIVE -> CarConnectionStatus.NATIVE
                CarConnection.CONNECTION_TYPE_NOT_CONNECTED -> CarConnectionStatus.NOT_CONNECTED
                else -> CarConnectionStatus.UNKNOWN
            }
            trySend(mapped)
        }
        liveData.observeForever(observer)
        awaitClose {
            liveData.removeObserver(observer)
        }
    }.flowOn(Dispatchers.Main.immediate).distinctUntilChanged()

    companion object {
        private const val CAR_CONNECTION_AUTHORITY = "androidx.car.app.connection"
    }
}
