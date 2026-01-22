import java.util.ArrayList;
import java.util.List;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class Windows {
    public static void main(String[] args) {
        List<List<Integer>> windowsFixed = Stream.of(1, 2, 3, 4, 5, 6, 7, 8)
            .gather(fixedWindow(3))
            .toList();
        System.out.println(windowsFixed);

        List<List<Integer>> windowsSliding = Stream.of(1, 2, 3, 4, 5, 6, 7, 8)
            .gather(slidingWindow(5))
            .toList();
        System.out.println(windowsSliding);
    }

    public static Gatherer<Integer, List<Integer>, List<Integer>> fixedWindow(int size) {
        return Gatherer.of(
            // initializer
            () -> new ArrayList<>(),

            // integrator
            (state, element, downstream) -> {
                state.addLast(element);
                if (state.size() == size) {
                    downstream.push(new ArrayList<>(state));
                    state.clear();
                }
                return true;
            },

            // combiner
            (state1, state2) -> {
                state1.addAll(state2);
                return state1;
            },

            // finisher
            (state, downstream) -> {
                if (!state.isEmpty()) {
                    downstream.push(new ArrayList<>(state));
                }
            }
        );
    }

    public static Gatherer<Integer, List<Integer>, List<Integer>> slidingWindow(int size) {
        return Gatherer.of(
            // initializer
            () -> new ArrayList<>(),

            // integrator
            (state, element, downstream) -> {
                state.add(element);
                if (state.size() == size) {
                    downstream.push(List.copyOf(state));
                    state.remove(0);
                }
                return true;
            },

            // combiner
            (state1, state2) -> {
                state1.addAll(state2);
                while (state1.size() > size) {
                    state1.remove(0);
                }
                return state1;
            },

            // finisher
            // (state, downstream) -> {
            //     if (!state.isEmpty()) {
            //         downstream.push(List.copyOf(state));
            //     }
            // }
            (state, downstream) -> { }
        );
    }
}
