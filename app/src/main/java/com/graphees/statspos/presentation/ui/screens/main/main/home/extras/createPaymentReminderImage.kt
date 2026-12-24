package com.graphees.statspos.presentation.ui.screens.main.main.home.extras


import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.withFrameNanos
import com.graphees.statspos.domain.models.accounts.Accounts
import java.io.File
import java.io.FileOutputStream
import androidx.core.graphics.createBitmap

suspend fun createPaymentReminderImage(
    activity: Activity,
    account: Accounts
): File = withContext(Dispatchers.Main.immediate) {

    val decorView = activity.window.decorView as ViewGroup

    val widthPx = (360 * activity.resources.displayMetrics.density).toInt()

    val composeView = ComposeView(activity).apply {
        setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnDetachedFromWindow
        )

        setContent {
            MaterialTheme {
                PaymentReminderCard(account)
            }
        }
    }

    try {
        // Attach outside the visible screen.
        decorView.addView(
            composeView,
            FrameLayout.LayoutParams(
                widthPx,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP or
                        Gravity.START
            }
        )

        composeView.translationX =
            (decorView.width + widthPx).toFloat()

        // Allow Compose to render.
        withFrameNanos { }

        // Measure and layout the card.
        composeView.measure(
            View.MeasureSpec.makeMeasureSpec(
                widthPx,
                View.MeasureSpec.EXACTLY
            ),
            View.MeasureSpec.makeMeasureSpec(
                4000,
                View.MeasureSpec.AT_MOST
            )
        )

        composeView.layout(
            0,
            0,
            composeView.measuredWidth,
            composeView.measuredHeight
        )

        withFrameNanos { }

        val bitmap = createBitmap(composeView.measuredWidth, composeView.measuredHeight)

        composeView.draw(Canvas(bitmap))

        val directory = File(
            activity.cacheDir,
            "payment_reminders"
        ).apply {
            mkdirs()
        }

        val imageFile = File(
            directory,
            "payment_reminder_${System.currentTimeMillis()}.png"
        )

        FileOutputStream(imageFile).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }

        bitmap.recycle()

        imageFile
    } finally {
        decorView.removeView(composeView)
    }
}
