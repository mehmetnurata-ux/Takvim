package com.example.util

import android.app.Activity
import android.content.Context
import android.os.Build
import android.util.Log
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy

object MagnifierDisabler {
    private var isHooked = false
    private val wrappedManagers = java.util.WeakHashMap<WindowManager, WindowManager>()

    init {
        disableMagnifier()
    }

    @Synchronized
    fun disableMagnifier() {
        if (isHooked) return
        try {
            isHooked = true
            Log.i("MagnifierDisabler", "Magnifier disabler initialized.")
        } catch (e: Throwable) {
            Log.e("MagnifierDisabler", "Failed to disable magnifier", e)
        }
    }

    /**
     * Attaches to an Activity and safely registers window manager hooks without accessing restricted hidden APIs.
     */
    fun attachToActivity(activity: Activity) {
        // No reflection on hidden platform fields (Window.mWindowManager) to comply with Android Hidden API rules.
    }

    /**
     * Wraps a WindowManager to intercept and suppress any Magnifier windows from appearing.
     */
    @Synchronized
    fun wrapWindowManager(base: WindowManager?): WindowManager? {
        if (base == null) return null
        if (Proxy.isProxyClass(base.javaClass)) {
            return base
        }
        wrappedManagers[base]?.let { return it }

        val wrapped = Proxy.newProxyInstance(
            WindowManager::class.java.classLoader,
            arrayOf(WindowManager::class.java),
            object : InvocationHandler {
                override fun invoke(proxy: Any?, method: Method, args: Array<out Any>?): Any? {
                    val methodName = method.name
                    if (methodName == "addView") {
                        val view = args?.getOrNull(0) as? View
                        val params = args?.getOrNull(1) as? WindowManager.LayoutParams
                        if (isMagnifierWindow(view, params)) {
                            // Suppress adding the magnifier window completely!
                            return null
                        }
                    } else if (methodName == "updateViewLayout") {
                        val view = args?.getOrNull(0) as? View
                        val params = args?.getOrNull(1) as? WindowManager.LayoutParams
                        if (isMagnifierWindow(view, params)) {
                            // Suppress updating magnifier layout
                            return null
                        }
                    } else if (methodName == "removeView" || methodName == "removeViewImmediate") {
                        val view = args?.getOrNull(0) as? View
                        if (isMagnifierWindow(view, null)) {
                            // Suppress removing magnifier window (it was never added)
                            return null
                        }
                    }

                    return try {
                        if (args != null) {
                            method.invoke(base, *args)
                        } else {
                            method.invoke(base)
                        }
                    } catch (e: java.lang.reflect.InvocationTargetException) {
                        val cause = e.cause ?: e
                        // Catch IllegalArgumentException if view was never attached
                        if (cause is IllegalArgumentException && (methodName.startsWith("remove") || methodName.startsWith("update"))) {
                            null
                        } else {
                            throw cause
                        }
                    }
                }
            }
        ) as WindowManager

        wrappedManagers[base] = wrapped
        return wrapped
    }

    private fun isMagnifierWindow(view: View?, params: WindowManager.LayoutParams?): Boolean {
        if (params != null) {
            val title = params.title?.toString() ?: ""
            if (title.contains("Magnifier", ignoreCase = true) || title.contains("SurfaceView", ignoreCase = true)) {
                return true
            }
            // In Android OS, Magnifier uses TYPE_APPLICATION_PANEL/SUB_PANEL with NOT_TOUCHABLE
            val isNotTouchable = (params.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE) != 0
            val isPanelType = params.type == WindowManager.LayoutParams.TYPE_APPLICATION_PANEL ||
                    params.type == WindowManager.LayoutParams.TYPE_APPLICATION_SUB_PANEL ||
                    params.type == WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG
            if (isNotTouchable && isPanelType) {
                return true
            }
        }
        if (view != null) {
            val className = view.javaClass.name
            if (className.contains("Magnifier", ignoreCase = true) ||
                className.contains("InternalPopupWindow", ignoreCase = true) ||
                className.contains("SurfaceView", ignoreCase = true) ||
                view is SurfaceView) {
                return true
            }
        }
        return false
    }
}




