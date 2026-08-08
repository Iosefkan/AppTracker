package com.iosefka.app_tracker.tracking

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.iosefka.app_tracker.R

/**
 * Shows/hides the full-screen block overlay via [WindowManager]. Requires the
 * "display over other apps" permission. Built with classic Views so it can live in a
 * window without a Compose lifecycle owner. Enforcement actions (going home) are
 * delegated back to the caller, since only the accessibility service can perform them.
 */
class BlockController(context: Context) {

    private val appContext = context.applicationContext
    private val windowManager =
        appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var overlay: View? = null

    @Volatile
    var shownForPackage: String? = null
        private set

    val isShowing: Boolean get() = overlay != null

    fun show(appLabel: String, packageName: String, onGoHome: () -> Unit) {
        if (overlay != null) {
            shownForPackage = packageName
            return
        }
        val view = buildView(appLabel, onGoHome)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            PixelFormat.OPAQUE,
        )
        try {
            windowManager.addView(view, params)
            overlay = view
            shownForPackage = packageName
        } catch (_: Exception) {
            // Overlay permission missing or window state invalid; fail silently.
        }
    }

    fun hide() {
        val view = overlay ?: return
        try {
            windowManager.removeView(view)
        } catch (_: Exception) {
            // Already detached.
        }
        overlay = null
        shownForPackage = null
    }

    private fun buildView(appLabel: String, onGoHome: () -> Unit): View {
        val root = FrameLayout(appContext).apply {
            setBackgroundColor(Color.parseColor("#0A0A0A"))
            isFocusableInTouchMode = true
            setOnKeyListener { _, keyCode, event ->
                // Swallow BACK so the user can't slip back into the blocked app.
                if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                    onGoHome()
                    true
                } else {
                    false
                }
            }
        }

        val heavy = try {
            ResourcesCompat.getFont(appContext, R.font.saira_condensed_black)
        } catch (_: Exception) {
            android.graphics.Typeface.DEFAULT_BOLD
        }
        val italicHeavy = android.graphics.Typeface.create(heavy, android.graphics.Typeface.ITALIC)

        val column = LinearLayout(appContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            val pad = dp(32)
            setPadding(pad, pad, pad, pad)
        }

        // Red danger accent bar (P5 keeps red for alerts).
        column.addView(android.view.View(appContext).apply {
            setBackgroundColor(Color.parseColor("#FF3B30"))
            layoutParams = LinearLayout.LayoutParams(dp(64), dp(6))
        })

        column.addView(TextView(appContext).apply {
            text = appContext.getString(R.string.block_title).uppercase()
            setTextColor(Color.parseColor("#15E062"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 40f)
            typeface = italicHeavy
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, 0)
        })

        column.addView(TextView(appContext).apply {
            text = appContext.getString(R.string.block_message, appLabel)
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, 0)
        })

        column.addView(TextView(appContext).apply {
            text = appContext.getString(R.string.block_until_tomorrow)
            setTextColor(Color.parseColor("#B4FF36"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        })

        column.addView(Button(appContext).apply {
            text = appContext.getString(R.string.action_go_home).uppercase()
            isAllCaps = true
            setTextColor(Color.parseColor("#0A0A0A"))
            setBackgroundColor(Color.parseColor("#15E062"))
            typeface = italicHeavy
            setOnClickListener { onGoHome() }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(56),
            ).apply { topMargin = dp(32) }
            layoutParams = lp
        })

        root.addView(
            column,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER,
            ),
        )
        return root
    }

    private fun dp(value: Int): Int =
        (value * appContext.resources.displayMetrics.density).toInt()
}
