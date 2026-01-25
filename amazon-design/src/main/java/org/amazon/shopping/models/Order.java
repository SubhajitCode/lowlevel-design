package org.amazon.shopping.models;

import java.util.List;

public record Order(User user, List<ProductDetails> items, OrderStatus orderStatus) {
}
