package app.somewhere.personal.core

/**
 * JNI bridge to the Rust behaviour core. The Android presentation and platform
 * integrations remain in Kotlin; deterministic cross-platform logic lives in Rust.
 */
object SomewhereRust {
    const val STATE_OPEN = 0
    const val STATE_READY = 1
    const val STATE_DELETE_PENDING = 2
    const val STATE_DONE = 3
    const val STATE_DELETE_REQUESTED = 4

    const val SWIPE_LEFT = -1
    const val SWIPE_RIGHT = 1

    init {
        System.loadLibrary("somewhere_core")
    }

    external fun nativeTaskTransition(state: Int, gesture: Int): Int

    fun taskTransition(state: Int, gesture: Int): Int =
        nativeTaskTransition(state, gesture)
}
