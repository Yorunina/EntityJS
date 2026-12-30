package net.liopyu.entityjs.actions;

import java.util.ArrayList;
import java.util.List;

public class ActionRulesTest {
    public static void main(String[] args) {
        var timeline = new Timeline<List<String>>();
        timeline.add(1, 6, 2, out -> out.add("pulse"));
        timeline.add(3, 3, 1, out -> out.add("hit"));
        var a = new ArrayList<String>();
        var b = new ArrayList<String>();
        for (int i = 1; i <= 6; i++) {
            timeline.fire(i, a, () -> true);
            timeline.fire(i, b, b::isEmpty);
        }
        assert a.equals(List.of("pulse", "pulse", "hit", "pulse"));
        assert b.equals(List.of("pulse"));
        try {
            timeline.add(1, 5, 0, out -> {});
            throw new AssertionError("zero interval");
        } catch (IllegalArgumentException expected) {}
        var disk = new Sector(2.5, 1.9, 360);
        assert disk.contains(2.5, 0);
        assert !disk.contains(2.5, 2);
        assert !disk.contains(-2, 0);
        var sweep = new Sector(0, 3.8, 150);
        assert sweep.contains(3.8, 0);
        assert !sweep.contains(0, 2);
        assert !sweep.contains(-1, 0);
        assert !sweep.contains(4, 0);
        System.out.println("timeline, cancellation, disk and arc passed");
    }
}
