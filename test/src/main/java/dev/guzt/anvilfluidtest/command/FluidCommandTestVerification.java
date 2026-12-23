package dev.guzt.anvilfluidtest.command;

final class FluidCommandTestVerification {
    private final boolean passed;
    private final String message;

    FluidCommandTestVerification(boolean passed, String message) {
        this.passed = passed;
        this.message = message;
    }

    boolean passed() {
        return this.passed;
    }

    String message() {
        return this.message;
    }
}
