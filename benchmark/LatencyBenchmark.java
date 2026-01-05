package benchmark;

import engine.MatchingEngine;
import marketdata.OrderEvent;

public class LatencyBenchmark {

    public static void main(String[] args) {
        MatchingEngine engine = new MatchingEngine();

        long start = System.nanoTime();

        for (int i = 0; i < 1_000_000; i++) {
            OrderEvent event =
                new OrderEvent(i, engine.OrderSide.BUY, 100, 10);
            engine.process(event.toOrder());
        }

        long end = System.nanoTime();
        System.out.println("Total time (ms): " + (end - start) / 1_000_000);
    }
}
