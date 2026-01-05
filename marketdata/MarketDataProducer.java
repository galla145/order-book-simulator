package marketdata;

import engine.OrderSide;

import java.util.Random;
import java.util.concurrent.BlockingQueue;

public class MarketDataProducer implements Runnable {

    private final BlockingQueue<OrderEvent> queue;
    private final Random random = new Random();

    public MarketDataProducer(BlockingQueue<OrderEvent> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        long id = 0;
        try {
            while (true) {
                OrderEvent event = new OrderEvent(
                        id++,
                        random.nextBoolean() ? OrderSide.BUY : OrderSide.SELL,
                        100 + random.nextInt(10),
                        random.nextInt(100) + 1
                );
                queue.put(event);
            }
        } catch (InterruptedException ignored) {}
    }
}
