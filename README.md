# DePaul Stock Exchange

A stock trading system simulation built in Java as part of CS350 (Software Systems) at DePaul University.

## Overview

Simulates core mechanics of a real exchange: users place orders and quotes, the system automatically matches them, executes trades, and notifies subscribers of market updates — all in real time.

## Features

- **Two-sided Order Book** — maintains BUY and SELL sides per trading instrument; BUY orders sorted descending by price, SELL ascending
- **Automatic trade matching** — when a new order or quote arrives, the system checks for crossable prices and executes trades immediately
- **Proportional partial fills** — if volume at the best price is split across multiple orders, each gets filled proportionally
- **Full order lifecycle** — place → partial fill → full fill / cancel, with volume tracking at every step (`originalVolume`, `remainingVolume`, `filledVolume`, `cancelledVolume`)
- **Market data notifications** — users subscribe to specific symbols and receive live bid/ask/spread updates via Observer pattern
- **Quote management** — a user's existing quote is automatically replaced when they submit a new one for the same symbol

## Design Patterns

| Pattern | Where used |
|---|---|
| **Singleton** | `ProductManager`, `UserManager`, `CurrentMarketPublisher`, `CurrentMarketTracker` |
| **Observer** | `CurrentMarketPublisher` → `CurrentMarketObserver` (users subscribe per symbol) |
| **Flyweight** | `PriceFactory` caches `Price` objects in `ConcurrentHashMap` to avoid duplicate instances |
| **DTO** | `TradableDTO` (Java Record) for safe, immutable state transfer |


## How It Works

```java
// 1. Register products and users
ProductManager.getInstance().addProduct("WMT");
UserManager.getInstance().init(new String[]{"ANA", "BOB", "COD"});

// 2. Subscribe users to market updates
CurrentMarketPublisher.getInstance().subscribeCurrentMarket("WMT", user);

// 3. Add quotes and orders — matching happens automatically
ProductManager.getInstance().addQuote(new Quote("WMT", buyPrice, buyVol, sellPrice, sellVol, "ANA"));
ProductManager.getInstance().addTradable(new Order("BOB", "WMT", price, volume, BookSide.BUY));

// 4. Cancel orders or quotes
ProductManager.getInstance().cancel(tradableDTO);
ProductManager.getInstance().cancelQuote("WMT", "ANA");
```

## Tech Stack

- **Java** (no external libraries)
- **IntelliJ IDEA**

## Course

CS350 — Software Systems, DePaul University, 2025
