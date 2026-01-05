package engine;

import java.util.Deque;
import java.util.Map;

public class MatchingEngine {

    private final OrderBook orderBook = new OrderBook();

    // Single-writer model → predictable latency
    public void process(Order incoming) {
        if (incoming.side == OrderSide.BUY) {
            matchBuy(incoming);
        } else {
            matchSell(incoming);
        }

        if (incoming.quantity > 0) {
            orderBook.addOrder(incoming);
        }
    }

    private void matchBuy(Order buy) {
        while (buy.quantity > 0) {
            Map.Entry<Double, Deque<Order>> bestAsk = orderBook.bestAsk();
            if (bestAsk == null || bestAsk.getKey() > buy.price) break;

            matchOrders(buy, bestAsk.getValue());
        }
    }

    private void matchSell(Order sell) {
        while (sell.quantity > 0) {
            Map.Entry<Double, Deque<Order>> bestBid = orderBook.bestBid();
            if (bestBid == null || bestBid.getKey() < sell.price) break;

            matchOrders(sell, bestBid.getValue());
        }
    }

    private void matchOrders(Order aggressive, Deque<Order> restingOrders) {
        Order resting = restingOrders.peekFirst();
        if (resting == null) return;

        long executedQty = Math.min(aggressive.quantity, resting.quantity);

        aggressive.quantity -= executedQty;
        resting.quantity -= executedQty;

        if (resting.quantity == 0) {
            restingOrders.pollFirst();
        }
    }
}
