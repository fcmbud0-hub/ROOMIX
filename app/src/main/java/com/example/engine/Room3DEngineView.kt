package com.example.engine

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.CameraPreset
import org.json.JSONObject

class Room3DController {
    internal var webView: WebView? = null
    internal var isReady: Boolean = false
    private var pendingSceneJson: String? = null
    private var pendingSelectedId: String? = null
    private var pendingOptions: Triple<Boolean, Boolean, Float>? = null

    fun syncScene(sceneJson: String) {
        pendingSceneJson = sceneJson
        if (isReady) {
            evaluate("window.RoomixApp && window.RoomixApp.updateScene(${JSONObject.quote(sceneJson)});")
        }
    }

    fun setSelectedId(id: String?) {
        val safe = id.orEmpty()
        pendingSelectedId = safe
        if (isReady) {
            evaluate("window.RoomixApp && window.RoomixApp.setSelectedId(${JSONObject.quote(safe)});")
        }
    }

    fun setOptions(showGrid: Boolean, snapToGrid: Boolean, pixelRatioCap: Float) {
        pendingOptions = Triple(showGrid, snapToGrid, pixelRatioCap)
        if (isReady) {
            evaluate("window.RoomixApp && window.RoomixApp.setOptions($showGrid, $snapToGrid, $pixelRatioCap);")
        }
    }

    fun applyCameraPreset(preset: CameraPreset) {
        evaluate("window.RoomixApp && window.RoomixApp.setCameraPreset(${preset.yawDeg}, ${preset.pitchDeg}, ${preset.zoom});")
    }

    fun resetCamera() {
        evaluate("window.RoomixApp && window.RoomixApp.resetCamera();")
    }

    fun zoomIn() {
        evaluate("window.RoomixApp && window.RoomixApp.zoomBy(0.84);")
    }

    fun zoomOut() {
        evaluate("window.RoomixApp && window.RoomixApp.zoomBy(1.18);")
    }

    fun captureScreenshot() {
        evaluate("window.RoomixApp && window.RoomixApp.captureScreenshot();")
    }

    internal fun flushPending() {
        pendingOptions?.let { (g, s, p) ->
            evaluate("window.RoomixApp && window.RoomixApp.setOptions($g, $s, $p);")
        }
        pendingSceneJson?.let { json ->
            evaluate("window.RoomixApp && window.RoomixApp.updateScene(${JSONObject.quote(json)});")
        }
        pendingSelectedId?.let { id ->
            evaluate("window.RoomixApp && window.RoomixApp.setSelectedId(${JSONObject.quote(id)});")
        }
    }

    private fun evaluate(script: String) {
        val wv = webView ?: return
        wv.post { wv.evaluateJavascript(script, null) }
    }
}

private class RoomixJsBridge(
    private val mainHandler: Handler,
    private val onReady: () -> Unit,
    private val onFurnitureSelected: (String) -> Unit,
    private val onFurnitureMoved: (String, Float, Float) -> Unit,
    private val onScreenshotCaptured: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    @JavascriptInterface
    fun onEngineReady() {
        mainHandler.post { onReady() }
    }

    @JavascriptInterface
    fun onFurnitureSelected(id: String) {
        mainHandler.post { onFurnitureSelected(id) }
    }

    @JavascriptInterface
    fun onFurnitureMoved(id: String, x: Float, z: Float) {
        mainHandler.post { onFurnitureMoved(id, x, z) }
    }

    @JavascriptInterface
    fun onScreenshotCaptured(dataUrl: String) {
        mainHandler.post { onScreenshotCaptured(dataUrl) }
    }

    @JavascriptInterface
    fun onEngineError(message: String) {
        mainHandler.post { onError(message) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun Room3DEngineView(
    controller: Room3DController,
    sceneJson: String,
    selectedId: String?,
    showGrid: Boolean,
    snapToGrid: Boolean,
    pixelRatioCap: Float,
    onEngineReady: () -> Unit,
    onFurnitureSelected: (String) -> Unit,
    onFurnitureMoved: (String, Float, Float) -> Unit,
    onScreenshotCaptured: (String) -> Unit,
    onEngineError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(sceneJson) {
        controller.syncScene(sceneJson)
    }

    LaunchedEffect(selectedId) {
        controller.setSelectedId(selectedId)
    }

    LaunchedEffect(showGrid, snapToGrid, pixelRatioCap) {
        controller.setOptions(showGrid, snapToGrid, pixelRatioCap)
    }

    DisposableEffect(Unit) {
        onDispose {
            controller.isReady = false
            controller.webView = null
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(Color.parseColor("#09090D"))
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    allowFileAccess = true
                    cacheMode = WebSettings.LOAD_NO_CACHE
                    useWideViewPort = true
                    loadWithOverviewMode = true
                }
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        controller.isReady = true
                        controller.flushPending()
                        onEngineReady()
                    }
                }
                addJavascriptInterface(
                    RoomixJsBridge(
                        mainHandler = mainHandler,
                        onReady = {
                            controller.isReady = true
                            controller.flushPending()
                            onEngineReady()
                        },
                        onFurnitureSelected = onFurnitureSelected,
                        onFurnitureMoved = onFurnitureMoved,
                        onScreenshotCaptured = onScreenshotCaptured,
                        onError = onEngineError
                    ),
                    "RoomixBridge"
                )
                controller.webView = this
                webViewRef = this
                loadUrl("file:///android_asset/roomix_3d.html")
            }
        }
    )
}
