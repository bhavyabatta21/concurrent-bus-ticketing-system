package edu.uic.cs454.s25.a1.solution;

import edu.uic.cs454.s25.a1.Ticket;

public class TicketSol implements Ticket {
    private final int id;
    private Status status;

    public TicketSol(int id) {
        this.id = id;
        this.status = Status.ISSUED;
    }

    public synchronized Status getStatus() {
        return status;
    }

    public synchronized void setStatus(Status newStatus) {
        if (status == Status.USED || status == Status.EXPIRED) {
            throw new IllegalStateException("Ticket cannot change status once used or expired.");
        }
        this.status = newStatus;
    }

    @Override
    public synchronized boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        TicketSol other = (TicketSol) obj;
        return id == other.id;
    }

    @Override
    public synchronized int hashCode() {
        return Integer.hashCode(id);
    }

    public int getId() {
        return id;
    }
}