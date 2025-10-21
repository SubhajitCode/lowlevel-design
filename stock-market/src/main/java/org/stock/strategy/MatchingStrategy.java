package org.stock.strategy;

import org.stock.models.Order;

public interface MatchingStrategy {
    public Order match(Order order);
}
