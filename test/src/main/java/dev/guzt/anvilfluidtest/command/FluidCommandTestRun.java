package dev.guzt.anvilfluidtest.command;

import net.minecraft.commands.CommandSourceStack;

final class FluidCommandTestRun {
    private final FluidCommandTestFixture fixture;
    private final CommandSourceStack source;
    private int remainingTicks;

    FluidCommandTestRun(FluidCommandTestFixture fixture, CommandSourceStack source, int remainingTicks) {
        this.fixture = fixture;
        this.source = source;
        this.remainingTicks = remainingTicks;
    }

    FluidCommandTestFixture fixture() {
        return this.fixture;
    }

    CommandSourceStack source() {
        return this.source;
    }

    boolean tick() {
        this.remainingTicks--;
        return this.remainingTicks <= 0;
    }
}
