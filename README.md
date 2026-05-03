# DePaul Stock Exchange

A stock exchange simulator built with Java as part of the 
Object-Oriented Programming course at DePaul University.

## About
Simulates a real-time stock market with multiple trading 
products and users. Supports order placement, quote management, 
automatic trade matching, and live market data distribution.

## Features
- Two-sided Order Book (BUY/SELL) with automatic trade matching
- Full and partial order fills with proportional volume distribution
- Quote management with instant replacement on update
- Real-time market data (bid/ask/spread) via Observer pattern
- Per-user market subscriptions — users receive updates only 
  for their products

## Design Patterns
- **Singleton** — ProductManager, UserManager, CurrentMarketPublisher
- **Observer** — real-time market updates to subscribed users
- **Flyweight** — thread-safe Price object cache via ConcurrentHashMap

## Tech Stack
Java 21 · OOP · Collections (TreeMap, HashMap) · 
Custom Exceptions · Design Patterns

## How to Run
Open in IntelliJ IDEA and run `Main` file.
