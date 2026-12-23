package dev.guzt.anvilfluid.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

final class FluidNetworkState {
    private final Set<BlockPos> pipes = new HashSet<>();
    private final Map<BlockPos, FluidEndpoint> endpoints = new HashMap<>();
    private final Map<BlockPos, FluidPump> pumps = new HashMap<>();
    private List<FluidNetworkGraph> networks = List.of();
    private boolean dirty = true;

    void registerPipe(BlockPos position) {
        if (this.pipes.add(position.immutable())) {
            this.dirty = true;
        }
    }

    void unregisterPipe(BlockPos position) {
        if (this.pipes.remove(position)) {
            this.dirty = true;
        }
    }

    void registerEndpoint(FluidEndpoint endpoint) {
        this.endpoints.put(endpoint.position().immutable(), endpoint);
        this.dirty = true;
    }

    void unregisterEndpoint(BlockPos position) {
        if (this.endpoints.remove(position) != null) {
            this.dirty = true;
        }
    }

    void registerPump(FluidPump pump) {
        this.pumps.put(pump.position(), pump);
        this.dirty = true;
    }

    void updatePump(BlockPos position, Direction outputDirection, boolean active) {
        FluidPump pump = this.pumps.get(position);
        if (pump == null) {
            this.pumps.put(position.immutable(), new FluidPump(position, outputDirection, active));
            this.dirty = true;
            return;
        }
        pump.update(outputDirection, active);
    }

    void unregisterPump(BlockPos position) {
        if (this.pumps.remove(position) != null) {
            this.dirty = true;
        }
    }

    void markDirty() {
        this.dirty = true;
    }

    void tick() {
        if (this.dirty) {
            this.rebuild();
        }
        for (FluidNetworkGraph network : this.networks) {
            network.tick();
        }
    }

    int networkCount() {
        return this.networks.size();
    }

    int pipeCount() {
        return this.pipes.size();
    }

    int endpointCount() {
        return this.endpoints.size();
    }

    int activePumpCount() {
        int count = 0;
        for (FluidPump pump : this.pumps.values()) {
            if (pump.active()) {
                count++;
            }
        }
        return count;
    }

    int gasAmount() {
        int amount = 0;
        for (FluidNetworkGraph network : this.networks) {
            amount += network.gasAmount();
        }
        return amount;
    }

    private void rebuild() {
        Set<BlockPos> remaining = new HashSet<>(this.pipes);
        List<FluidNetworkGraph> rebuilt = new ArrayList<>();
        while (!remaining.isEmpty()) {
            BlockPos start = remaining.iterator().next();
            Set<BlockPos> component = this.collectComponent(start, remaining);
            List<FluidEndpoint> connectedEndpoints = this.findEndpoints(component);
            List<FluidPump> connectedPumps = this.findPumps(component);
            rebuilt.add(new FluidNetworkGraph(component, connectedEndpoints, connectedPumps));
        }
        this.networks = List.copyOf(rebuilt);
        this.dirty = false;
    }

    private Set<BlockPos> collectComponent(BlockPos start, Set<BlockPos> remaining) {
        Set<BlockPos> component = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        remaining.remove(start);
        while (!queue.isEmpty()) {
            BlockPos current = queue.remove();
            component.add(current);
            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                if (remaining.remove(next)) {
                    queue.add(next);
                }
            }
        }
        return component;
    }

    private List<FluidEndpoint> findEndpoints(Set<BlockPos> component) {
        List<FluidEndpoint> connected = new ArrayList<>();
        for (FluidEndpoint endpoint : this.endpoints.values()) {
            for (Direction direction : Direction.values()) {
                if (component.contains(endpoint.position().relative(direction))) {
                    connected.add(endpoint);
                    break;
                }
            }
        }
        return connected;
    }

    private List<FluidPump> findPumps(Set<BlockPos> component) {
        List<FluidPump> connected = new ArrayList<>();
        for (FluidPump pump : this.pumps.values()) {
            if (component.contains(pump.position())) {
                connected.add(pump);
            }
        }
        return connected;
    }
}
