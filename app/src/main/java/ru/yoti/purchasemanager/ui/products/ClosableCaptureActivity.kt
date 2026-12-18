package ru.yoti.purchasemanager.ui.products

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import com.journeyapps.barcodescanner.CaptureActivity
import ru.yoti.purchasemanager.R

/**
 * Экран сканирования с отдельной видимой кнопкой закрытия.
 */
class ClosableCaptureActivity : CaptureActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val content = findViewById<ViewGroup>(android.R.id.content)
        val closeButton = Button(this).apply {
            text = getString(R.string.close_scanner)
            contentDescription = getString(R.string.close_scanner_description)
            setOnClickListener {
                setResult(Activity.RESULT_CANCELED)
                finish()
            }
        }

        val params = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.END
        ).apply {
            setMargins(12, 12, 12, 0)
        }

        content.addView(closeButton, params)
    }
}
