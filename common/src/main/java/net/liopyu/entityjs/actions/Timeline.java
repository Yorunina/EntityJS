package net.liopyu.entityjs.actions;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

final class Timeline<T> {
    private record Slot<T>(int start, int end, int interval, Consumer<T> run) {}
    private final List<Slot<T>> slots = new ArrayList<>();

    void add(int start, int end, int interval, Consumer<T> run) {
        if (start < 1 || end < start || interval < 1) throw new IllegalArgumentException("Invalid action timing");
        slots.add(new Slot<>(start, end, interval, Objects.requireNonNull(run)));
    }

    void validate(int duration) {
        for (var slot : slots) {
            if (slot.start > duration || (slot.end != Integer.MAX_VALUE && slot.end > duration)) {
                throw new IllegalArgumentException("Action timing exceeds duration");
            }
        }
    }

    void cross(int previous, int tick, T context) {
        for (var slot : slots) {
            if (previous < slot.start && slot.start <= tick) slot.run.accept(context);
        }
    }

    void fire(int tick, T context, BooleanSupplier running) {
        for (var slot : slots) {
            if (tick >= slot.start && tick <= slot.end && (tick - slot.start) % slot.interval == 0) {
                if (!running.getAsBoolean()) return;
                slot.run.accept(context);
            }
        }
    }
}
