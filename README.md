# Concurrent Bus Ticketing System

A concurrency-safe ticketing system that simulates a bus depot. The system supports issuing tickets, boarding groups, transferring tickets across buses, using/expiring tickets, and maintaining an audit log of all operations. All actions are atomic and respect strict capacity constraints.

---

## 🚀 Key Features
- **Thread-safe operations** – prevents race conditions under heavy concurrency.  
- **Atomic multi-ticket ops** – either all succeed or none (no partial results).  
- **Audit logging** – reconstructs the current state of buses and tickets.  
- **Capacity enforcement** – prevents over-boarding and invalid transfers.  
- **Linearizability** – clear commit points ensure correctness in concurrent execution.  

---

## ⚙️ Technical Highlights
- Implemented in **Java** with fine-grained concurrency control.  
- Uses well-defined **linearization points** for safety and correctness.  
- Applies **design patterns** for atomic multi-object updates.  
- Includes **unit tests** to validate correctness under contention.  

---

## 🧪 Demo Scenarios
- **Concurrent boarding**: multiple threads boarding tickets simultaneously without violating capacity.  
- **Atomic transfer**: ticket is always removed from source bus *before* added to destination bus.  
- **Audit replay**: reconstruct bus + ticket state from logs at any point in time.  

---

## 📊 Why It’s Interesting
This project demonstrates:  
- Designing **thread-safe systems** from scratch.  
- Ensuring **atomicity, consistency, and recoverability** in concurrent environments.  
- Applying **systems-level thinking** around linearizability, fairness, and deadlock avoidance.  

---