package engine;

import java.util.*;

public class OrderBook {

    // Best bid = highest price → descending order
    private final TreeMap<Double, Deque<Order>> bids =
            new TreeMap<>(Collections.reverseOrder());

    // Best ask = lowest price → ascending order
    private final TreeMap<Double, Deque<Order>> asks =
            new TreeMap<>();

    // O(1) cancel
    private final HashMap<Long, Order> orderIndex = new HashMap<>();

    public void addOrder(Order order) {
        TreeMap<Double, Deque<Order>> book =
                order.side == OrderSide.BUY ? bids : asks;

        book.computeIfAbsent(order.price, p -> new ArrayDeque<>())
            .addLast(order);

        orderIndex.put(order.orderId, order);
    }

    public void removeOrder(long orderId) {
        Order order = orderIndex.remove(orderId);
        if (order == null) return;

        TreeMap<Double, Deque<Order>> book =
                order.side == OrderSide.BUY ? bids : asks;

        Deque<Order> queue = book.get(order.price);
        if (queue != null) {
            queue.remove(order);
            if (queue.isEmpty()) {
                book.remove(order.price);
            }
        }
    }

    public Map.Entry<Double, Deque<Order>> bestBid() {
        return bids.firstEntry();
    }

    public Map.Entry<Double, Deque<Order>> bestAsk() {
        return asks.firstEntry();
    }
}
