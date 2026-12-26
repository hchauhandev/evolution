package io.github.hchauhandev.evolution.application;

/** The person has no such plan. */
public class PlanNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PlanNotFoundException() {
        super("You have no plan with this id.");
    }
}
