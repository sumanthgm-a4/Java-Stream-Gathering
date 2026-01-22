import java.util.List;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

public class GatherersBuiltInOperations {
    public static void main(String[] args) {
        
        // 1. fold()
        Integer sum = Stream.of(1, 2, 3, 4)
            .gather(Gatherers.fold(() -> 0, (a, b) -> a + b))
            .findAny()
            .orElse(0);
        System.out.println(sum);

        // 2. scan()
        List<Integer> transactions = List.of(+1000, -200, -500, +200, -300);
        List<Integer> balanceHistory = transactions.stream()
            .gather(Gatherers.scan(() -> 0, Integer::sum))
            .toList();
        System.out.println(balanceHistory);

        // 3. windowFixed()
        List<List<Integer>> fixedWindows = Stream.of(1, 2, 3, 4, 5, 6)
            .gather(Gatherers.windowFixed(3))
            .toList();
        System.out.println(fixedWindows);

        // 4. windowSliding()
        List<List<Integer>> slidingWindows = Stream.of(1, 2, 3, 4, 5, 6, 7)
            .gather(Gatherers.windowSliding(5))
            .toList();
        System.out.println(slidingWindows);

        // 5. mapConcurrent() - for concurrent processing
    }
}