package net.liopyu.entityjs.actions;

import java.util.ArrayList;
import java.util.List;

public class PlaybackTest {
    public static void main(String[] args) {
        var trace = new ArrayList<Integer>();
        var timeline = new Timeline<List<Integer>>();
        timeline.add(3, 3, 1, t -> t.add(3));
        timeline.add(5, 5, 1, t -> t.add(5));
        timeline.cross(1, 5, trace);
        timeline.cross(5, 5, trace);
        assert trace.equals(List.of(3, 5));
        trace.clear();
        timeline.cross(4, 6, trace);
        assert trace.equals(List.of(5));
        System.out.println("PASS crossed marks once, skipped elapsed marks");
    }
}
