import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Supplier;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class StatefulOperations {
    public static void main(String[] args) {
        Integer count = Stream.of(10, 20, 30, 40, 50)
            .gather(count())
            .findAny()
            .orElse(0);
        System.out.println("Count: " + count);

        List<Integer> limited = Stream.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)
            .gather(new Limiter(5))
            .toList();
        System.out.println("Limited to first 5 elements: " + limited);
    }

    // Count the no. of element (method implementation)
    public static Gatherer<Integer, AtomicInteger, Integer> count() {
        return Gatherer.of(
            // initializer
            AtomicInteger::new,

            // integrator
            (counter, element, downstream) -> {
                counter.incrementAndGet();
                return true;
            },

            // combiner
            (counter1, counter2) -> {
                counter1.addAndGet(counter2.get());
                return counter1;
            },

            // finisher
            (counter, downstream) -> {
                downstream.push(counter.get());
            }
        );
    }
}

// Limit to the first N elements (interface implementation)
class Limiter implements Gatherer<Integer, AtomicInteger, Integer> {
    private final int limit;

    public Limiter(int limit) {
        this.limit = limit;
    }

    @Override
    public Supplier<AtomicInteger> initializer() {
        return () -> new AtomicInteger(0);
    }

    @Override
    public Integrator<AtomicInteger, Integer, Integer> integrator() {
        return (state, element, downstream) -> {
            if (state.incrementAndGet() <= limit) {
                downstream.push(element);
                return true;
            }

            return false; // Stop gathering further elements
            
        };
    }

    @Override
    public BinaryOperator<AtomicInteger> combiner() {
        return (state1, state2) -> {
            state1.addAndGet(state2.get());
            return state1;
        };
    }

    @Override
    public BiConsumer<AtomicInteger, Downstream<? super Integer>> finisher() {
        // TODO Auto-generated method stub
        return Gatherer.super.finisher();
    }
}