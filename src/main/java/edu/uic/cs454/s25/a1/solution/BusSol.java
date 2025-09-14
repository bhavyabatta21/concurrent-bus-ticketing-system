package edu.uic.cs454.s25.a1.solution;

import edu.uic.cs454.s25.a1.Bus;
import edu.uic.cs454.s25.a1.Ticket;

import java.util.HashSet;
import java.util.Set;

public class BusSol implements Bus {
    private final int capacity;
    private final Set<TicketSol> tickets;

    public BusSol(int capacity) {
        this.capacity = capacity;
        this.tickets = new HashSet<>();
    }


    public synchronized boolean boardBus(Set<TicketSol> newTickets) {
        if (tickets.size() + newTickets.size() > capacity) {
            return false;
        }

        for (TicketSol ticket : newTickets) {
            if (tickets.contains(ticket)) {
                return false; // Prevent duplicate addition
            }
            if (ticket.getStatus() != Ticket.Status.ISSUED && ticket.getStatus() != Ticket.Status.IN_CIRCULATION) {
                return false;
            }
        }

        tickets.addAll(newTickets);

        for (TicketSol ticket : newTickets) {
            ticket.setStatus(Ticket.Status.IN_CIRCULATION);
        }

        return true;
    }


    public synchronized boolean removeTickets(Set<TicketSol> ticketsToRemove) {
        if (!tickets.containsAll(ticketsToRemove)) {
            return false;
        }
        tickets.removeAll(ticketsToRemove);
        return true;
    }

    public synchronized Set<TicketSol> getTickets() {
        return new HashSet<>(tickets);
    }

    public int getCapacity() {
        return this.capacity;
    }
}