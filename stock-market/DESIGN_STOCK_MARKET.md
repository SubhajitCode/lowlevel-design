# Stock Market Matching Engine — Interview Design Prompt

Problem statement

Design a low-level system to implement a simplified stock market matching engine that accepts buy and sell orders for multiple stock symbols, matches compatible orders, executes trades, and maintains order books per symbol.

## 1.1 Functional Requirements

1. Each user must have an account with a cash balance and a portfolio of owned stocks.
2. Support trading of multiple stock symbols.
3. Allow users to place Limit and Market orders (buy or sell).
4. Allow users to cancel pending (unmatched) orders.
5. Users should be notified of status updates for their orders (e.g., OPEN -> FILLED).
6. Users should be able to subscribe to stock price updates and receive notifications when the price changes.
7. Before placing an order, the system must validate it (e.g., check for sufficient funds for a buy order or sufficient stock quantity for a sell order).
8. Orders may include an explicit expiry time: the system must accept an expiry timestamp on orders, automatically cancel (or partially cancel) orders when their expiry time is reached, and notify the order owner when an order is cancelled due to expiry.

## 1.2 Non-Functional Requirements

- Concurrency: The system must be thread-safe to handle concurrent requests from multiple users placing orders simultaneously.
- Modularity: The system should be designed using object-oriented principles, with clear separation of concerns between components like accounts, orders, and the matching engine.
- Extensibility: The design should be modular and easy to extend. For instance, adding new order types (e.g., Stop-Loss) or different notification channels (e.g., SMS, Email) should not require major refactoring.
- Simplicity: The system should provide a simple, high-level interface for clients to perform common actions like placing an order, without exposing the underlying complexity of the matching engine.

---
