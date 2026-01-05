package engine;

public class Order {
    public final long orderId;
    public final OrderSide side;
    public final double price;
    public long quantity;
    public final long timestamp;

    public Order(long orderId, OrderSide side, double price, long quantity) {
        this.orderId = orderId;
        this.side = side;
        this.price = price;
        this.quantity = quantity;
        this.timestamp = System.nanoTime(); // price-time priority
    }
}
