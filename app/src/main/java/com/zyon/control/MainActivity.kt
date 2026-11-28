
package com.zyon.control

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var layout: LinearLayout
    private lateinit var status: TextView

    private val screenRequestCode = 4101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showRoleSelection()
    }

    private fun showRoleSelection() {
        layout = createLayout()

        addTitle("ZYON CONTROL")
        addText("اختر طريقة استخدام التطبيق")

        addButton("الهاتف الأول - المتحكّم") {
            showController()
        }

        addButton("الهاتف الثاني - المستقبِل") {
            showReceiver()
        }

        addText("يجب تثبيت التطبيق نفسه على الهاتفين.")
        setContentView(layout)
    }

    private fun showController() {
        layout = createLayout()

        addTitle("وضع المتحكّم")
        addText(
            "هذا الهاتف سيكون مسؤولاً عن طلب الاتصال " +
            "بالهاتف الآخر."
        )

        addText(
            "حالة الاتصال: غير متصل\n\n" +
            "سيتم إعداد الربط بين الهاتفين في الخطوة التالية."
        )

        addButton("العودة لاختيار الدور") {
            showRoleSelection()
        }

        setContentView(layout)
    }

    private fun showReceiver() {
        layout = createLayout()

        addTitle("وضع المستقبِل")

        val battery = getSystemService(
            Context.BATTERY_SERVICE
        ) as BatteryManager

        val batteryLevel = battery.getIntProperty(
            BatteryManager.BATTERY_PROPERTY_CAPACITY
        )

        addText(
            "الجهاز: ${Build.MODEL}\n" +
            "Android: ${Build.VERSION.RELEASE}\n" +
            "البطارية: ${if (batteryLevel >= 0) "$batteryLevel%" else "غير متاحة"}"
        )

        status = TextView(this).apply {
            text = "مشاركة الشاشة: لم تبدأ"
            textSize = 17f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(12, 24, 12, 24)
        }
        layout.addView(status)

        addButton("السماح بمشاركة الشاشة") {
            requestScreenPermission()
        }

        addButton("إعداد إمكانية الوصول") {
            try {
                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            } catch (e: Exception) {
                showMessage("تعذر فتح الإعدادات")
            }
        }

        addButton("العودة لاختيار الدور") {
            showRoleSelection()
        }

        setContentView(layout)
    }

    private fun requestScreenPermission() {
        try {
            val manager = getSystemService(
                Context.MEDIA_PROJECTION_SERVICE
            ) as MediaProjectionManager

            startActivityForResult(
                manager.createScreenCaptureIntent(),
                screenRequestCode
            )
        } catch (e: Exception) {
            showMessage("تعذر طلب إذن مشاركة الشاشة")
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == screenRequestCode) {
            if (resultCode == RESULT_OK && data != null) {
                status.text =
                    "تم منح إذن مشاركة الشاشة لهذه الجلسة.\n" +
                    "لم يبدأ البث إلى الهاتف الآخر بعد."
            } else {
                status.text = "لم تتم الموافقة على مشاركة الشاشة."
            }
        }
    }

    private fun createLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(32, 48, 32, 32)
            setBackgroundColor(Color.WHITE)
        }
    }

    private fun addTitle(value: String) {
        val title = TextView(this).apply {
            text = value
            textSize = 27f
            setTextColor(Color.rgb(36, 87, 197))
            gravity = Gravity.CENTER
            setPadding(8, 20, 8, 24)
        }
        layout.addView(title)
    }

    private fun addText(value: String) {
        val text = TextView(this).apply {
            this.text = value
            textSize = 17f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(12, 16, 12, 20)
        }
        layout.addView(text)
    }

    private fun addButton(
        value: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = value
            textSize = 16f
            isAllCaps = false
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.bottomMargin = 14
        layout.addView(button, params)
    }

    private fun showMessage(value: String) {
        Toast.makeText(
            this,
            value,
            Toast.LENGTH_LONG
        ).show()
    }
}
