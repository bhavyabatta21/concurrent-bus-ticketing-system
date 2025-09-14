# Concurrent Bus Ticketing System

A **simple, serializable-based approach** to building a concurrency-safe bus depot.  
All operations (issue, board, transfer, use, expire) run as atomic transactions, so the system is easy to reason about, correct by construction, and naturally extensible to more advanced concurrency models later.

---

## 🚀 Key Benefits
- **Correctness first** – a serializable baseline makes it easy to prove safety and consistency.  
- **Atomic multi-ticket ops** – no partial results; either all updates succeed or none do.  
- **Predictable behavior** – linearizable commit points ensure actions are intuitive even under concurrency.  
- **Audit logging** – complete history to reconstruct state and debug issues.  
- **Capacity enforcement** – no over-boarding or invalid ticket states.  

---

## ⚙️ Technical Highlights
- Implemented in **Java** with clear concurrency control primitives.  
- Straightforward **serializable-style design** before exploring finer-grained or lock-free approaches.  
- Includes **unit tests** to validate correctness under heavy concurrency.  

---

## 🧪 Demo Scenarios
- **Concurrent boarding**: multiple threads boarding tickets without race conditions.  
- **Atomic transfer**: ticket always removed from source bus before being added to destination.  
- **Audit replay**: reconstruct the state of tickets and buses at any point.  

---

## 📊 Why Start Simple
This design uses a **serializable approach** (coarse-grained lock + atomic transactions):  
- Easier to **prove correctness** and maintain invariants.  
- Provides a **baseline** to compare against future refinements (async workers, lock-free).  
- Reduces **mental overhead** for debugging and onboarding new engineers.  

---

## 🔮 Next Steps
Future directions for deeper concurrency:  
- **Fine-grained locks** for better parallelism.  
- **Async APIs** with per-bus workers (actor-style model).  
- **Lock-free variants** using CAS for scalability under contention.  