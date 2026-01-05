package marketdata;

import engine.Order;
import engine.OrderSide;

public record OrderEvent(long id, OrderSide side, double price, long qty) {
    public Order toOrder() {
        return new Order(id, side, price, qty);
    }
}
