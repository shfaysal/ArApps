package com.example.arimage

class ArExperienceRouter(
    private val capability: ArCapability,
    private val native: NativeArExperience,
    private val surface: SurfaceArExperience
) {
    suspend fun start(){
        val support = capability.checkSupport()
        if (support.isNativeArSupported){
            try {
                native.start()
            }catch (e: Throwable){
                // runtime fallback: services missing or unavailable
                surface.start()
            }
        }else{
            surface.start()
        }
    }
}
