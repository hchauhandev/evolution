package io.github.hchauhandev.evolution.application.ai;

/** Why a language model stopped writing. */
public enum StopReason {

    /** The model finished its answer. */
    FINISHED,

    /** The model reached the output limit, so the answer is incomplete even if it looks whole. */
    CUT_OFF,

    /** Any reason we do not handle by name. Treat the answer as unusable. */
    OTHER
}
