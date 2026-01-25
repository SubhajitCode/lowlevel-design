# Online Shopping System (Amazon-like) — Requirements

Document purpose

- This document captures the functional and non-functional requirements for a minimal Online Shopping System (Amazon-like) based on the candidate Q&A. It is intended for a low-level design exercise focused on the customer-facing side (product browsing, cart, ordering, payment integration stub, and inventory tracking across multiple sellers).

Scope

- Focus: Customer-facing features only. Assume seller onboarding and listing population already exist.
- Out of scope (for this version): seller dashboards, product reviews/ratings, wishlists, shipment/tracking, returns, and promotions.

Assumptions

- Payments are handled externally and are assumed always successful for this version (but the system must be built to support multiple payment strategies in the future).
- Product catalog is pre-populated by sellers.
- The system must perform real-time inventory validation during checkout and update stock immediately on successful order placement.
- No reviews/ratings or seller-specific features are required in this iteration.

Actors

- Customer (Buyer): Browses products, manages cart, places orders, views past orders.
- System: Catalog, Cart, Order, Inventory, Payment adapter (external), and persistence layers.

Glossary

- Product: An item listed on the platform. Multiple sellers can offer the same product (marketplace model).
- SKU: Stock Keeping Unit, representing a seller-specific offer (price, stock, shipping options).
- Cart: Temporary collection of items a customer intends to purchase.
- Order: Finalized purchase created from cart items after payment/validation.

Functional Requirements (FR)

- FR-1: Product Browsing and Search
  - Users can search products by name or keywords.
  - Users can filter products by category.
  - Acceptance criteria: Search returns relevant results; filters reduce result set by category.

- FR-2: Product Details
  - Users can view product details: title, description, price, availability, and seller-specific SKU information when applicable.
  - Acceptance criteria: Product detail page shows at least one seller offer (SKU) and its current available stock.

- FR-3: Cart Management
  - Users can add an item (SKU) to cart, update quantity, and remove items.
  - Cart persists per-user session and is retrievable across sessions (authenticated users).
  - Acceptance criteria: Cart API supports add, update, remove, and fetch operations and correctly reflects quantities and line-item totals.

- FR-4: Order Placement
  - Users can place an order from items in their cart.
  - The system validates inventory for each SKU before confirming the order.
  - On successful order, inventory is decremented atomically to avoid overselling.
  - Acceptance criteria: Order creation fails if inventory is insufficient; otherwise order is created and inventory updated.

- FR-5: Payment Integration (Stubbed)
  - The system integrates with an external payment gateway adapter; for this version, payments are assumed successful.
  - The design should allow plugging different payment strategies later (credit card, wallet, third-party gateways).
  - Acceptance criteria: Payment adapter abstraction exists; order moves to confirmed state after a successful (simulated) payment.

- FR-6: Order History
  - Users can view a list of their past orders with order status and details.
  - Acceptance criteria: API returns paginated order history for authenticated users.

- FR-7: Inventory Tracking across Multiple Sellers
  - Inventory is tracked at SKU level per seller. The platform must be able to choose seller offers when creating the order (simple strategy: first-available or lowest-price by default).
  - Acceptance criteria: Order line items reference SKU and seller; inventory decrements affect the correct seller SKU.

Non-Functional Requirements (NFR)

- NFR-1: Modularity
  - System must be built with well-separated components (Catalog, Cart, Order, Inventory, Payment Adapter).

- NFR-2: Extensibility
  - Design must allow adding seller dashboards, reviews, wishlists, and shipment tracking with minimal changes.

- NFR-3: Consistency
  - Inventory checks and order placement must be transactionally consistent to avoid overselling. Consider optimistic/pessimistic locking strategies.

- NFR-4: Maintainability
  - Code should be organized, testable, and documented.

- NFR-5: Scalability
  - System should be designed so hot paths (product search, product detail, cart updates, checkout) can be scaled horizontally. Use caching where appropriate.

- NFR-6: Availability and Resilience
  - The system should gracefully handle transient failures from external services (e.g., payment gateways) and retry where appropriate.

Core Entities (high-level)

- Product
  - id, title, description, categoryId, metadata

- SKU (SellerOffer)
  - skuId, productId, sellerId, price, currency, availableQuantity, shippingOptions

- Cart
  - cartId, userId, createdAt, updatedAt, items[] (skuId, quantity, priceAtAdd)

- Order
  - orderId, userId, items[] (skuId, sellerId, quantity, unitPrice), subtotal, tax, shipping, total, status (PENDING, CONFIRMED, CANCELLED), createdAt, updatedAt

- Inventory (per SKU)
  - skuId, sellerId, availableQuantity, reservedQuantity (optional for concurrency)

- PaymentRecord
  - paymentId, orderId, amount, currency, paymentMethod, status

APIs / Contracts (minimal, suggested shapes)

- Search Products
  - Input: query, categoryId?, page, size
  - Output: list of Product summaries (productId, title, priceRange, topSellerOffer)
  - Errors: 400 for invalid params, 500 for server errors

- Get Product Details
  - Input: productId
  - Output: Product full data + list of seller SKUs (skuId, sellerId, price, availableQuantity)

- Cart APIs
  - Add to Cart: POST /carts/{userId}/items { skuId, quantity }
  - Update Cart Item: PUT /carts/{userId}/items/{skuId} { quantity }
  - Remove Cart Item: DELETE /carts/{userId}/items/{skuId}
  - Get Cart: GET /carts/{userId}

- Place Order
  - POST /orders { userId, cartId, paymentMethod? }
  - Behavior: Validate inventory for all cart SKUs -> reserve/decrement inventory -> call payment adapter -> create order record -> return orderId and status
  - Errors: 409 for inventory conflicts, 400 for invalid request

- Get Order History
  - GET /orders?userId=&page=&size=

Edge Cases and Failure Modes

- Inventory Race Conditions: Two concurrent checkouts trying to buy the last unit. Mitigation: transactional inventory decrement (DB locks, optimistic concurrency with retries, or distributed locks).
- Partial Fulfillment: Seller-specific stock shortages leading to partial order failures. Strategy: prefer single-seller fulfillment per line item; reject order if any item cannot be fulfilled in this version.
- Cart Staleness: Items in cart may become out-of-stock before checkout. Mitigation: re-validate inventory during checkout.
- Payment Failures: External payment gateway failures — in this version assume success; design should allow rollback or compensating actions for failed payments in future iterations.

Performance Considerations (brief)

- Cache product summaries and hot product detail pages in a read cache (e.g., Redis, CDN for static assets).
- Use asynchronous processing for non-blocking tasks (notifications, analytics).
- Design database schema to support partitioning/sharding for large catalogs.

Acceptance Criteria / Success Metrics

- Correctness: No overselling — inventory consistency guaranteed under concurrent checkouts in typical load.
- Functionality: Search, product details, cart management, checkout flow (with inventory validation) and order history work end-to-end.
- Extensibility: Payment adapter interface exists and can be swapped without modifying order core logic.

Deliverables for Implementation (suggested minimal MVP)

- Service boundaries: Catalog service (search & product details), Cart service, Order service (checkout + payment adapter), Inventory service/data store.
- Database schemas for Product, SKU, Cart, Order, Inventory.
- Minimal API definitions and a small README describing how to run the services locally (out of scope for this doc; to be produced in implementation phase).

Open Questions / Next Steps

- Should we support guest checkout (cart persisted without userId)? Not specified — recommend one-off decision depending on auth strategy.
- What is the desired fulfillment strategy (single-seller vs multi-seller split for one line item)? For MVP, prefer simple single-seller per line item.
- Payment rollback and refund flow design is required when payment is non-ideal — plan as a follow-up.

Contact / Credits

- Extracted from candidate Q&A: "Design Online Shopping System like Amazon" (Ashish Pratap Singh) — transformed into a requirements specification for low-level design.



