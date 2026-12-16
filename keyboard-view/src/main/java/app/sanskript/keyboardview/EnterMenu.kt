package app.sanskript.keyboardview

import app.sanskript.ime.EnterAction

/**
 * Actions offered by the Enter long-press menu (owner brief §4.5, docs/18 §8,
 * docs/11 §7). Only context-valid actions are ever shown.
 */
enum class EnterMenuItem {
    /** Insert a newline without submitting. */
    NEW_LINE,

    /** Execute the editor's configured action (send/submit/search/go). */
    SUBMIT,

    /** Complete input and advance (`IME_ACTION_DONE`-style editors). */
    DONE,

    /** Move focus to the next field. */
    NEXT_FIELD,

    /** Hide the keyboard. */
    DISMISS,
}

/**
 * Builds the Enter long-press menu for the active editor context
 * (owner brief §3: "Only show actions that are valid in the active input context").
 *
 * Invariants:
 * - NEW_LINE is always first (G07 acceptance: the menu must always offer New line);
 * - SUBMIT/DONE/NEXT_FIELD appear only when the editor actually configured that action;
 * - DISMISS is always last;
 * - no duplicates, no unsupported actions.
 */
object EnterMenuBuilder {
    /** Context-valid menu items for [action], in display order. */
    fun build(action: EnterAction): List<EnterMenuItem> {
        val items = mutableListOf(EnterMenuItem.NEW_LINE)
        when (action) {
            EnterAction.SEND, EnterAction.SEARCH, EnterAction.GO -> items.add(EnterMenuItem.SUBMIT)
            EnterAction.DONE -> {
                items.add(EnterMenuItem.SUBMIT)
                items.add(EnterMenuItem.DONE)
            }
            EnterAction.NEXT -> items.add(EnterMenuItem.NEXT_FIELD)
            EnterAction.NEWLINE, EnterAction.KEY_EVENT, EnterAction.PREVIOUS -> Unit
        }
        items.add(EnterMenuItem.DISMISS)
        return items
    }
}

/** The vertical Enter-menu gesture result when the finger slides off the Enter key. */
enum class EnterSwipe {
    /** Swipe up (≥ threshold, 48dp): insert a newline without submitting. */
    NEWLINE,

    /** Swipe down (≥ threshold, 48dp): done / hide the keyboard. */
    HIDE,
}

/** Holds a recognized Enter swipe until release, so ACTION_CANCEL has no host side effect. */
internal class PendingEnterSwipe {
    private var pending: EnterSwipe? = null

    fun capture(swipe: EnterSwipe): Boolean {
        if (pending != null) return false
        pending = swipe
        return true
    }

    fun consume(): EnterSwipe? = pending.also { pending = null }

    fun cancel() {
        pending = null
    }
}

/**
 * Resolves a vertical drag on the Enter key into a swipe action
 * (docs/01 §4.5: swipe up = new line, swipe down = done/hide keyboard, threshold 48dp).
 */
object EnterSwipeResolver {
    /**
     * @param dyPx Vertical displacement, positive downward.
     * @param thresholdPx Swipe threshold in pixels (48dp at the current density).
     */
    fun resolve(dyPx: Float, thresholdPx: Float): EnterSwipe? = when {
        dyPx <= -thresholdPx -> EnterSwipe.NEWLINE
        dyPx >= thresholdPx -> EnterSwipe.HIDE
        else -> null
    }
}
