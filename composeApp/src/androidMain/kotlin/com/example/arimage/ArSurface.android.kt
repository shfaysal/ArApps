package com.example.arimage

import android.view.View
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.HandlerThread
import android.provider.MediaStore
import android.view.PixelCopy
import android.view.SurfaceView
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.google.android.filament.Engine
import com.google.ar.core.Anchor
import com.google.ar.core.Config
import com.google.ar.core.Frame
import io.github.sceneview.ar.ARScene
import io.github.sceneview.Scene
import io.github.sceneview.ar.arcore.createAnchorOrNull
import io.github.sceneview.ar.arcore.isValid
import io.github.sceneview.ar.node.AnchorNode
import io.github.sceneview.loaders.MaterialLoader
import io.github.sceneview.loaders.ModelLoader
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCollisionSystem
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberOnGestureListener
import io.github.sceneview.rememberView

@Composable
actual fun ArSurface(
    modifier: Modifier,
    selectedAssetKey: String,
    resetSignal: Int,
    removeLastSignal: Int,
    takePhotoSignal: Int
) {

    val context = LocalContext.current
    val rootView = LocalView.current
    val arSupport = rememberArSupportStatus()

    val engine = rememberEngine()
    val view = rememberView(engine)
    val modelLoader = rememberModelLoader(engine)
    val materialLoader = rememberMaterialLoader(engine)
    val collisionSystem = rememberCollisionSystem(view)

    //scene graph node(placed anchors live here)
    val childNodes = rememberNodes()

    var frame by remember { mutableStateOf<Frame?>(null) }
    var planeRenderer by remember { mutableStateOf(true) }

    LaunchedEffect(takePhotoSignal) {
        if (takePhotoSignal> 0){
            val surface = rootView.findFirstSurfaceView() ?: return@LaunchedEffect
            captureSurfaceViewToGallery(context, surface)
        }
    }

    // React to reset/remove signals from shared UI
    var lastReset by remember { mutableStateOf(resetSignal) }
    LaunchedEffect(resetSignal) {
        if (resetSignal != lastReset) {
            lastReset = resetSignal
            childNodes.clear()
            planeRenderer = true
        }
    }

    var lastRemove by remember { mutableStateOf(removeLastSignal) }
    LaunchedEffect(removeLastSignal) {
        if (removeLastSignal != lastRemove) {
            lastRemove = removeLastSignal
            if (childNodes.isNotEmpty()) childNodes.removeAt(childNodes.lastIndex)
        }
    }

    val modelFile = remember(selectedAssetKey) { "models/$selectedAssetKey.glb" }

    if (arSupport == ArSupportStatus.SUPPORTED) {
        ARScene(
            modifier = modifier,
            engine = engine,
            view = view,
            modelLoader = modelLoader,
            materialLoader = materialLoader,
            collisionSystem = collisionSystem,
            childNodes = childNodes,
            planeRenderer = planeRenderer,

            // ARCore session config (SceneView sample uses similar config knobs)
            sessionConfiguration = { session, config ->
                config.depthMode =
                    if (session.isDepthModeSupported(Config.DepthMode.AUTOMATIC))
                        Config.DepthMode.AUTOMATIC
                    else
                        Config.DepthMode.DISABLED

                config.instantPlacementMode = Config.InstantPlacementMode.LOCAL_Y_UP
                config.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
            },

            onSessionUpdated = { _, updatedFrame ->
                frame = updatedFrame
            },

            // Tap-to-place
            onGestureListener = rememberOnGestureListener(
                onSingleTapConfirmed = { motionEvent, tappedNode ->
                    // Only place when tapping empty space (not an existing node)
                    if (tappedNode != null) return@rememberOnGestureListener

                    val hit = frame
                        ?.hitTest(motionEvent.x, motionEvent.y)
                        ?.firstOrNull { it.isValid(depthPoint = false, point = false) }
                        ?: return@rememberOnGestureListener

                    val anchor = hit.createAnchorOrNull() ?: return@rememberOnGestureListener

                    // Optional: hide plane visualization after first placement
                    planeRenderer = false

                    childNodes += createAnchorNode(
                        engine = engine,
                        modelLoader = modelLoader,
                        materialLoader = materialLoader,
                        anchor = anchor,
                        assetFile = modelFile
                    )
                }
            )
        )
    } else {
        // Fallback to non-AR SceneView
        Scene(
            modifier = modifier,
            engine = engine,
            view = view,
            modelLoader = modelLoader,
            materialLoader = materialLoader,
            collisionSystem = collisionSystem,
            childNodes = childNodes,
            onGestureListener = rememberOnGestureListener(
                onSingleTapConfirmed = { _, tappedNode ->
                    if (tappedNode != null) return@rememberOnGestureListener
                    
                    // In non-AR, we just place at the origin or a fixed distance if hit test isn't available
                    childNodes += ModelNode(
                        modelInstance = modelLoader.createModelInstance(assetFileLocation = modelFile),
                        scaleToUnits = 0.5f
                    ).apply {
                        isEditable = true
                        editableScaleRange = 0.2f..1.0f
                    }
                }
            )
        )
    }
}

/**
 * Places a glb model on an ARCore anchor.
 *
 * This is the same overall pattern as SceneView’s AR compose sample:
 * hitTest -> createAnchorOrNull -> AnchorNode + ModelNode.:contentReference[oaicite:5]{index=5}
 */
private fun createAnchorNode(
    engine: Engine,
    modelLoader: ModelLoader,
    materialLoader: MaterialLoader,
    anchor: Anchor,
    assetFile: String
): AnchorNode {
    val anchorNode = AnchorNode(engine = engine, anchor = anchor)

    val modelNode = ModelNode(
        modelInstance = modelLoader.createModelInstance(assetFileLocation = assetFile),
        // scaleToUnits is in meters-ish; tweak per model size
        scaleToUnits = 0.5f
    ).apply {
        isEditable = true
        // optional: allow pinch-scale editing
        editableScaleRange = 0.2f..1.0f
    }

    anchorNode.addChildNode(modelNode)
    return anchorNode
}


private fun View.findFirstSurfaceView(): SurfaceView? {
    if (this is SurfaceView) return this

    val group = this as? ViewGroup ?: return null
    for (i in 0 until group.childCount) {
        val found = group.getChildAt(i).findFirstSurfaceView()
        if (found != null) return found
    }
    return null
}

private fun captureSurfaceViewToGallery(context: Context, surfaceView: SurfaceView){
    val bitmap = Bitmap.createBitmap(
        surfaceView.width,
        surfaceView.height,
        Bitmap.Config.ARGB_8888
    )

    val handlerThread = HandlerThread("PixelCopyThread").apply { start() }
    val handler = Handler(handlerThread.looper)

    PixelCopy.request(surfaceView, bitmap, { result ->
        try {
            if (result == PixelCopy.SUCCESS){
                saveBitmapToGallery(context, bitmap)
            }
        }finally {
            handlerThread.quitSafely()
        }
    }, handler)

}

private fun saveBitmapToGallery(context: Context, bitmap: Bitmap): Uri? {
    val filename = "AR_${System.currentTimeMillis()}.jpg"

    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ARImage")
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }

    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null

    resolver.openOutputStream(uri)?.use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
    }

    values.clear()
    values.put(MediaStore.Images.Media.IS_PENDING, 0)
    resolver.update(uri, values, null, null)

    return uri
}