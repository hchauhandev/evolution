package io.github.hchauhandev.evolution.adapters.database;

/** How a question to a language model ended. It does not say whether the answer was any good. */
public enum ModelCallOutcome {

    /** The model is still thinking, or the app stopped before the answer came. */
    STARTED,

    /** The model finished its answer. */
    FINISHED,

    /** The answer was cut off at the output limit. */
    CUT_OFF,

    /** The model stopped for a reason we do not handle by name. */
    OTHER,

    /** The provider threw the answer away, because it was cut off or did not fit the schema. */
    UNUSABLE,

    /** No answer came. */
    UNAVAILABLE
}
