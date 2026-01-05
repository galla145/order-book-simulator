# Low-Latency Order Book & Matching Engine Simulator

## Overview
This project implements a low-latency **limit order book and matching engine** similar to the core components used in electronic trading systems.  
The focus is on **correctness, deterministic behavior, and predictable latency** under high message throughput.

The system supports:
- Add, cancel, and match limit orders
- Price-time priority matching
- Multi-threaded market data ingestion with a single-writer matching engine
- Performance benchmarking for throughput and tail latency

---

## Architecture

**Design Principle:**  
> *Optimize the critical execution path while preserving correctness.*


### Key Architectural Decisions
- **Single-writer matching engine** to eliminate lock contention on the hot path
- **Multi-threaded producers** to simulate high market data rates
- Clear separation between ingestion, matching, and storage

---

## Core Components

### Order Book
- Bid and ask sides are stored using `TreeMap`:
  - Bids: descending price order
  - Asks: ascending price order
- Each price level maintains a FIFO queue (`ArrayDeque`) to enforce **time priority**
- Orders are indexed by ID using a hash map to allow **O(1) cancellation**

**Complexity**
- Add order: `O(log N)`
- Cancel order: `O(1)` lookup + queue removal
- Best bid / ask lookup: `O(log N)`

---

### Matching Engine
- Implements **price-time priority**
- Aggressive orders match against the best available price levels
- Matching occurs in a tight loop optimized for:
  - Minimal allocations
  - Predictable branching
  - Cache-friendly access patterns

**Correctness Guarantees**
- Deterministic execution order
- Partial fills handled correctly
- No order reordering within a price level

---

### Concurrency Model
- Market data producers run in parallel
- Matching engine processes events sequentially
- This avoids:
  - Locks in the matching path
  - Race conditions in order state
  - Latency spikes from contention

---

## Performance Considerations

### Latency Optimizations
- Single-threaded matching avoids synchronization overhead
- Reduced object allocation in hot paths
- Cache-friendly data structures (`ArrayDeque` over linked lists)
- Minimal abstraction layers in critical loops

### Garbage Collection Awareness
- Order objects are reused where possible
- Avoids excessive short-lived allocations
- Predictable allocation patterns reduce GC pauses

---

## Benchmarking

### Throughput
- Simulated high-frequency order flow
- Measured orders processed per second

### Latency
- End-to-end processing time measured using `System.nanoTime()`
- Focus on **tail latency (p99)** rather than averages

Benchmarks are located in the `benchmark/` package.

---

## Limitations & Future Improvements
This simulator prioritizes clarity and correctness over full exchange complexity.

Planned enhancements:
- Lock-free ring buffer (e.g., Disruptor pattern)
- Object pooling for order reuse
- Off-heap memory to further reduce GC impact
- Support for additional order types

---

## Why This Project
This project demonstrates:
- Strong understanding of **algorithms and data structures**
- Practical **systems and performance engineering**
- Ability to reason about **latency, contention, and correctness**
- Design patterns commonly used in **real-world trading systems**

---

## Build & Run
```bash
javac Main.java
java Main
