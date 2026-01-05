import engine.MatchingEngine;
import marketdata.*;

import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) {
        BlockingQueue<OrderEvent> queue = new LinkedBlockingQueue<>(100_000);
        MatchingEngine engine = new MatchingEngine();

        ExecutorService producers = Executors.newFixedThreadPool(2);
        producers.submit(new MarketDataProducer(queue));
        producers.submit(new MarketDataProducer(queue));

        while (true) {
            try {
                engine.process(queue.take().toOrder());
            } catch (InterruptedException ignored) {}
        }
    }
}
