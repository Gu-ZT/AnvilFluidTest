package dev.guzt.anvilfluid.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

final class FluidNetworkGraph {
    private static final int PUMP_TRANSFER_RATE = 250;
    private final Set<BlockPos> pipes;
    private final List<FluidEndpoint> endpoints;
    private final Map<BlockPos, FluidEndpoint> endpointsByPosition;
    private final List<FluidPump> pumps;

    FluidNetworkGraph(Set<BlockPos> pipes, List<FluidEndpoint> endpoints, List<FluidPump> pumps) {
        this.pipes = Set.copyOf(pipes);
        this.endpoints = List.copyOf(endpoints);
        this.endpointsByPosition = this.indexEndpoints(endpoints);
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
        for (Fluid fluid : this.findGasTypes()) {
            int rounds = this.endpoints.size();
            for (int index = 0; index < rounds; index++) {
                FluidEndpoint source = this.findRichest(fluid);
                FluidEndpoint target = this.findMostEmpty(fluid);
                if (source == null || target == null || source == target) {
                    break;
                }
                int sourceAmount = source.storage().amountOf(fluid);
                int targetSpace = target.storage().freeCapacity();
                int rate = FluidPropertiesRegistry.diffusionRateOf(fluid);
                int amount = Math.min(rate, sourceAmount / 2);
                amount = Math.min(amount, targetSpace);
                if (amount <= 0) {
                    break;
                }
                this.move(fluid, source, target, amount);
            }
        }
    }

    private Set<Fluid> findGasTypes() {
        Set<Fluid> fluids = Collections.newSetFromMap(new IdentityHashMap<>());
        for (FluidEndpoint endpoint : this.endpoints) {
            for (FluidStack fluid : endpoint.storage().fluids()) {
                if (FluidPropertiesRegistry.isGas(fluid.getFluid())) {
                    fluids.add(fluid.getFluid());
                }
            }
        }
        return fluids;
    }

    private FluidEndpoint findRichest(Fluid fluid) {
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

    private FluidEndpoint findMostEmpty(Fluid fluid) {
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
        BlockPos start = pump.position().relative(direction);
        FluidEndpoint directEndpoint = this.endpointsByPosition.get(start);
        if (directEndpoint != null) {
            return directEndpoint;
        }
        if (!this.pipes.contains(start)) {
            return null;
        }
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        visited.add(pump.position());
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            BlockPos current = queue.remove();
            FluidEndpoint endpoint = this.findAdjacentEndpoint(current);
            if (endpoint != null) {
                return endpoint;
            }
            for (Direction nextDirection : Direction.values()) {
                BlockPos next = current.relative(nextDirection);
                if (visited.contains(next) || !this.pipes.contains(next)) {
                    continue;
                }
                visited.add(next);
                queue.add(next);
            }
        }
        return null;
    }

    private FluidEndpoint findAdjacentEndpoint(BlockPos position) {
        for (Direction direction : Direction.values()) {
            FluidEndpoint endpoint = this.endpointsByPosition.get(position.relative(direction));
            if (endpoint != null) {
                return endpoint;
            }
        }
        return null;
    }

    private Map<BlockPos, FluidEndpoint> indexEndpoints(List<FluidEndpoint> source) {
        Map<BlockPos, FluidEndpoint> indexed = new java.util.HashMap<>();
        for (FluidEndpoint endpoint : source) {
            indexed.put(endpoint.position().immutable(), endpoint);
        }
        return Map.copyOf(indexed);
    }

    private void move(Fluid fluid, FluidEndpoint source, FluidEndpoint target, int amount) {
        FluidStack extracted = source.storage().extract(fluid, amount);
        if (extracted.isEmpty()) {
            return;
        }
        this.move(extracted, source, target);
    }

    private void move(FluidStack extracted, FluidEndpoint source, FluidEndpoint target) {
        int inserted = target.storage().insert(extracted);
        int remainder = extracted.getAmount() - inserted;
        if (remainder > 0) {
            source.storage().insert(extracted.copyWithAmount(remainder));
        }
    }
}
