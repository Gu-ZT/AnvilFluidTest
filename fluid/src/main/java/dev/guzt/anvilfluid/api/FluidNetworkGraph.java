package dev.guzt.anvilfluid.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.List;
import java.util.Set;

final class FluidNetworkGraph {
    private static final int PUMP_TRANSFER_RATE = 250;
    private final Set<BlockPos> pipes;
    private final List<FluidEndpoint> endpoints;
    private final List<FluidPump> pumps;

    FluidNetworkGraph(Set<BlockPos> pipes, List<FluidEndpoint> endpoints, List<FluidPump> pumps) {
        this.pipes = Set.copyOf(pipes);
        this.endpoints = List.copyOf(endpoints);
        this.pumps = List.copyOf(pumps);
    }

    void tick() {
        this.diffuseGases();
        for (FluidPump pump : this.pumps) {
            if (pump.active()) {
                this.transferWithPump(pump);
            }
        }
    }

    int pipeCount() {
        return this.pipes.size();
    }

    int endpointCount() {
        return this.endpoints.size();
    }

    int activePumpCount() {
        int count = 0;
        for (FluidPump pump : this.pumps) {
            if (pump.active()) {
                count++;
            }
        }
        return count;
    }

    int gasAmount() {
        int amount = 0;
        for (FluidEndpoint endpoint : this.endpoints) {
            for (var fluid : endpoint.storage().fluids()) {
                if (FluidPropertiesRegistry.isGas(fluid.getFluid())) {
                    amount += fluid.getAmount();
                }
            }
        }
        return amount;
    }

    private void diffuseGases() {
        for (var fluid : this.findGasTypes()) {
            int rounds = this.endpoints.size();
            for (int index = 0; index < rounds; index++) {
                FluidEndpoint source = this.findRichest(fluid);
                FluidEndpoint target = this.findMostEmpty(fluid);
                if (source == null || target == null || source == target) {
                    return;
                }
                int sourceAmount = source.storage().amountOf(fluid);
                int targetSpace = target.storage().freeCapacity();
                int rate = FluidPropertiesRegistry.diffusionRateOf(fluid);
                int amount = Math.min(rate, sourceAmount / 2);
                amount = Math.min(amount, targetSpace);
                if (amount <= 0) {
                    return;
                }
                this.move(fluid, source, target, amount);
            }
        }
    }

    private Set<net.minecraft.world.level.material.Fluid> findGasTypes() {
        Set<net.minecraft.world.level.material.Fluid> fluids = java.util.Collections.newSetFromMap(
            new java.util.IdentityHashMap<>()
        );
        for (FluidEndpoint endpoint : this.endpoints) {
            for (var fluid : endpoint.storage().fluids()) {
                if (FluidPropertiesRegistry.isGas(fluid.getFluid())) {
                    fluids.add(fluid.getFluid());
                }
            }
        }
        return fluids;
    }

    private FluidEndpoint findRichest(net.minecraft.world.level.material.Fluid fluid) {
        FluidEndpoint richest = null;
        int amount = 0;
        for (FluidEndpoint endpoint : this.endpoints) {
            int stored = endpoint.storage().amountOf(fluid);
            if (stored > amount) {
                richest = endpoint;
                amount = stored;
            }
        }
        return richest;
    }

    private FluidEndpoint findMostEmpty(net.minecraft.world.level.material.Fluid fluid) {
        FluidEndpoint target = null;
        int amount = Integer.MAX_VALUE;
        for (FluidEndpoint endpoint : this.endpoints) {
            int stored = endpoint.storage().amountOf(fluid);
            if (endpoint.storage().freeCapacity() > 0 && stored < amount) {
                target = endpoint;
                amount = stored;
            }
        }
        return target;
    }

    private void transferWithPump(FluidPump pump) {
        FluidEndpoint source = this.findEndpointOnSide(pump, pump.outputDirection().getOpposite());
        FluidEndpoint target = this.findEndpointOnSide(pump, pump.outputDirection());
        if (source == null || target == null || source == target) {
            return;
        }
        var fluid = source.storage().extractAny(PUMP_TRANSFER_RATE);
        if (fluid.isEmpty()) {
            return;
        }
        this.move(fluid, source, target);
    }

    private FluidEndpoint findEndpointOnSide(FluidPump pump, Direction direction) {
        BlockPos current = pump.position().relative(direction);
        for (int step = 0; step < 64; step++) {
            if (!this.pipes.contains(current)) {
                return this.findEndpoint(current);
            }
            current = current.relative(direction);
        }
        return null;
    }

    private FluidEndpoint findEndpoint(BlockPos position) {
        for (FluidEndpoint endpoint : this.endpoints) {
            if (endpoint.position().equals(position)) {
                return endpoint;
            }
        }
        return null;
    }

    private void move(net.minecraft.world.level.material.Fluid fluid, FluidEndpoint source, FluidEndpoint target, int amount) {
        var extracted = source.storage().extract(fluid, amount);
        if (extracted.isEmpty()) {
            return;
        }
        this.move(extracted, source, target);
    }

    private void move(net.neoforged.neoforge.fluids.FluidStack extracted, FluidEndpoint source, FluidEndpoint target) {
        int inserted = target.storage().insert(extracted);
        int remainder = extracted.getAmount() - inserted;
        if (remainder > 0) {
            source.storage().insert(extracted.copyWithAmount(remainder));
        }
    }
}
