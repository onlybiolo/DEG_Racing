package org.example.server.physics;

/** Tasti premuti interpretati per la fisica: throttle = W, brake = S, left = A, right = D. */
public record CarInput(boolean throttle, boolean brake, boolean left, boolean right) {
    public static final CarInput NEUTRAL = new CarInput(false, false, false, false);
}
