//! Small, platform-independent behaviour core for Somewhere.
//! Android UI and persistence stay in Kotlin; deterministic state transitions live here.

const OPEN: i32 = 0;
const READY: i32 = 1;
const DELETE_PENDING: i32 = 2;
const DONE: i32 = 3;
const DELETE_REQUESTED: i32 = 4;

const SWIPE_LEFT: i32 = -1;
const SWIPE_RIGHT: i32 = 1;

/// Apply one horizontal task gesture to the task's current interaction state.
///
/// 0 = open, 1 = ready, 2 = delete pending, 3 = done. The special output
/// 4 means the UI should open its existing delete-confirmation dialog.
pub fn task_transition(state: i32, gesture: i32) -> i32 {
    match (state, gesture) {
        (OPEN, SWIPE_RIGHT) => READY,
        (READY, SWIPE_RIGHT) => DONE,
        (OPEN, SWIPE_LEFT) | (READY, SWIPE_LEFT) => DELETE_PENDING,
        (DELETE_PENDING, SWIPE_LEFT) => DELETE_REQUESTED,
        (DELETE_PENDING, SWIPE_RIGHT) => OPEN,
        (DONE, _) => DONE,
        (known_state, _) if (OPEN..=DONE).contains(&known_state) => known_state,
        _ => OPEN,
    }
}

// JNI export for app.somewhere.personal.core.SomewhereRust.nativeTaskTransition.
// This API uses only primitive values, so no JNI object/string APIs are needed.
#[allow(non_snake_case)]
#[no_mangle]
pub extern "system" fn Java_app_somewhere_personal_core_SomewhereRust_nativeTaskTransition(
    _env: *mut core::ffi::c_void,
    _receiver: *mut core::ffi::c_void,
    state: i32,
    gesture: i32,
) -> i32 {
    task_transition(state, gesture)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn right_swipes_prepare_then_complete() {
        assert_eq!(task_transition(OPEN, SWIPE_RIGHT), READY);
        assert_eq!(task_transition(READY, SWIPE_RIGHT), DONE);
    }

    #[test]
    fn left_swipes_mark_then_request_delete() {
        assert_eq!(task_transition(OPEN, SWIPE_LEFT), DELETE_PENDING);
        assert_eq!(
            task_transition(DELETE_PENDING, SWIPE_LEFT),
            DELETE_REQUESTED
        );
    }

    #[test]
    fn right_swipe_cancels_pending_delete() {
        assert_eq!(task_transition(DELETE_PENDING, SWIPE_RIGHT), OPEN);
    }

    #[test]
    fn completed_tasks_cannot_be_swiped_into_another_state() {
        assert_eq!(task_transition(DONE, SWIPE_LEFT), DONE);
        assert_eq!(task_transition(DONE, SWIPE_RIGHT), DONE);
    }

    #[test]
    fn unknown_state_falls_back_safely() {
        assert_eq!(task_transition(99, SWIPE_LEFT), OPEN);
    }
}
