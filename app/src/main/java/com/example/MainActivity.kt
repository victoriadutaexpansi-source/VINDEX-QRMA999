package com.example

import android.content.Intent
import android.hardware.usb.UsbManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.ScanRepository
import com.example.data.local.VitaScanDatabase
import com.example.data.usb.QrmaUsbManager
import com.example.ui.VitaScanApp
import com.example.ui.VitaScanViewModel
import com.example.ui.theme.VitaScanTheme

class MainActivity : ComponentActivity() {
    private var usbManager: QrmaUsbManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        val database = VitaScanDatabase.getInstance(applicationContext)
        val repository = ScanRepository(database.scanDao())
        val qrmaUsb = QrmaUsbManager(applicationContext)
        usbManager = qrmaUsb

        val viewModel = ViewModelProvider(
            this,
            VitaScanViewModel.Factory(repository, qrmaUsb),
        )[VitaScanViewModel::class.java]

        setContent {
            VitaScanTheme {
                VitaScanApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == UsbManager.ACTION_USB_DEVICE_ATTACHED) {
            usbManager?.requestConnect()
        }
    }
}
