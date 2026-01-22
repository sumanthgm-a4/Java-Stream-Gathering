import java.util.List;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class StatelessOperations {
    public static void main(String[] args) {
        List<String> strings = Stream.of("Abc", "def", "  ", "ghi", "    ", "jkl")
            .gather(toUpperCaseNonEmpty())
            .toList();

        System.out.println(strings);
    }

    public static Gatherer<String, Void, String> toUpperCaseNonEmpty() {

        return Gatherer.of(
            // Integrator
            (state, upstream, downstream) -> {
                if (!upstream.isBlank()) {
                    downstream.push(upstream.toUpperCase());
                }

                return true;
            }
        );
    }
}
