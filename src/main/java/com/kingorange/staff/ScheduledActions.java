package com.kingorange.staff;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

public final class ScheduledActions {
    private static final Queue<ScheduledAction> ACTIONS = new ConcurrentLinkedQueue<>();

    private record ScheduledAction(int executeTick, Runnable action) {}

    private ScheduledActions() {}

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(ScheduledActions::tick);
    }

    public static void schedule(MinecraftServer server, int delayTicks, Runnable action) {
        ACTIONS.add(new ScheduledAction(server.getTickCount() + delayTicks, action));
    }

    private static void tick(MinecraftServer server) {
        int now = server.getTickCount();
        ScheduledAction action;
        while ((action = ACTIONS.peek()) != null && action.executeTick <= now) {
            ACTIONS.poll();
            server.execute(action.action);
        }
    }
}
