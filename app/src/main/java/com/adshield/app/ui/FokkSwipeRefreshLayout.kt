package com.adshield.app.ui

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewConfiguration
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import kotlin.math.abs

/**
 * SwipeRefreshLayout with a stricter vertical downward pull threshold (48dp + vertical-only cone)
 * so scrolling inner drawers, playlists, comments, or slightly slanted flicks never hijack into a page reload.
 */
class FokkSwipeRefreshLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : SwipeRefreshLayout(context, attrs) {

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val minPullDistancePx = 48f * resources.displayMetrics.density
    private var activePointerId = MotionEvent.INVALID_POINTER_ID
    private var downX = 0f
    private var downY = 0f
    private var gestureBlockedByAngle = false

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (!isEnabled || canChildScrollUp() || isRefreshing) {
            return false
        }

        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                activePointerId = ev.getPointerId(0)
                downX = ev.x
                downY = ev.y
                gestureBlockedByAngle = false
                return super.onInterceptTouchEvent(ev)
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                gestureBlockedByAngle = true
                return false
            }
            MotionEvent.ACTION_MOVE -> {
                if (gestureBlockedByAngle || ev.pointerCount > 1) return false
                val idx = ev.findPointerIndex(activePointerId)
                if (idx < 0) return false
                val x = ev.getX(idx)
                val y = ev.getY(idx)
                val dy = y - downY
                val dx = abs(x - downX)

                if (dy <= 0f) return false
                if (dx > touchSlop && dy < dx * 1.8f) {
                    gestureBlockedByAngle = true
                    return false
                }
                if (dy < minPullDistancePx || dy <= dx * 1.8f) {
                    return false
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                activePointerId = MotionEvent.INVALID_POINTER_ID
                gestureBlockedByAngle = false
            }
        }
        return super.onInterceptTouchEvent(ev)
    }
}
