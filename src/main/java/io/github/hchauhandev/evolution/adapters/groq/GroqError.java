package io.github.hchauhandev.evolution.adapters.groq;

/** What Groq sends in place of an answer when it refuses a question or gives up on one. */
record GroqError(Details error) {

    /** Groq threw away what the model wrote, because it does not fit the schema. Reaching the output limit does this. */
    private static final String ANSWER_DOES_NOT_FIT = "json_validate_failed";

    boolean meansTheAnswerDidNotFit() {
        return error != null && ANSWER_DOES_NOT_FIT.equals(error.code());
    }

    record Details(String code) {}
}
