package edu.uic.cs454.s25.a1.solution;

import edu.uic.cs454.s25.a1.Action;
import edu.uic.cs454.s25.a1.Depot;
import edu.uic.cs454.s25.a1.Ticket;

import java.util.*;
import java.util.stream.Collectors;

public class DepotSol extends Depot<BusSol, TicketSol> {
    private final Set<BusSol> buses = new HashSet<>();
    private final Map<Integer, TicketSol> tickets = new HashMap<>();
    private final Map<BusSol, List<Action<TicketSol>>> ticketAudits = new HashMap<>();
    private final Map<TicketSol, List<Action<BusSol>>> busAudits = new HashMap<>();

    @Override
    public BusSol createBus(int capacity) {
        BusSol bus = new BusSol(capacity);
        buses.add(bus);
        ticketAudits.put(bus, new ArrayList<>());
        return bus;
    }

    @Override
    public TicketSol issueTicket(int id) {
        if (tickets.containsKey(id)) {
            throw new IllegalArgumentException("Ticket ID must be unique.");
        }
        TicketSol ticket = new TicketSol(id);
        tickets.put(id, ticket);
        busAudits.put(ticket, new ArrayList<>());
        return ticket;
    }

    @Override
    public synchronized boolean boardBus(BusSol bus, Set<TicketSol> ticketsToBoard) {
        synchronized (bus) {
            for (TicketSol ticket : ticketsToBoard) {
                if (ticket.getStatus() == Ticket.Status.USED || ticket.getStatus() == Ticket.Status.EXPIRED) {
                    return false;
                }

                synchronized (this) {
                    for (BusSol b : buses) {
                        synchronized (b) {
                            if (b.getTickets().contains(ticket)) {
                                return false;
                            }
                        }
                    }
                }
            }

            boolean boarded = bus.boardBus(ticketsToBoard);
            if (boarded) {
                for (TicketSol ticket : ticketsToBoard) {
                    ticketAudits.get(bus).add(new Action<>(Action.Direction.IN_CIRCULATION, ticket));
                    busAudits.get(ticket).add(new Action<>(Action.Direction.IN_CIRCULATION, bus));
                }
            }

            return boarded;
        }
    }


    @Override
    public boolean transferTickets(BusSol from, BusSol to, Set<TicketSol> ticketsToTransfer) {
        Object firstLock = System.identityHashCode(from) < System.identityHashCode(to) ? from : to;
        Object secondLock = System.identityHashCode(from) < System.identityHashCode(to) ? to : from;

        synchronized (firstLock) {
            synchronized (secondLock) {
                return transferTicketsInternal(from, to, ticketsToTransfer);
            }
        }
    }

    private boolean transferTicketsInternal(BusSol from, BusSol to, Set<TicketSol> ticketsToTransfer) {
        if (!from.getTickets().containsAll(ticketsToTransfer)) {
            return false;
        }
        if (to.getTickets().size() + ticketsToTransfer.size() > to.getCapacity()) {
            return false;
        }
        for (TicketSol ticket : ticketsToTransfer) {
            ticketAudits.get(from).add(new Action<>(Action.Direction.MOVED_OUT, ticket));
            busAudits.get(ticket).add(new Action<>(Action.Direction.MOVED_OUT, from));
        }
        from.removeTickets(ticketsToTransfer);
        boolean success = to.boardBus(ticketsToTransfer);
        if (success) {
            for (TicketSol ticket : ticketsToTransfer) {
                ticketAudits.get(to).add(new Action<>(Action.Direction.MOVED_IN, ticket));
                busAudits.get(ticket).add(new Action<>(Action.Direction.MOVED_IN, to));
            }
        }
        return success;
    }

    @Override
    public synchronized boolean useTickets(BusSol bus, Set<TicketSol> ticketsToUse) {
        if (!bus.getTickets().containsAll(ticketsToUse)) {
            return false;
        }
        for (TicketSol ticket : ticketsToUse) {
            ticket.setStatus(Ticket.Status.USED);
            ticketAudits.get(bus).add(new Action<>(Action.Direction.USED, ticket));
            busAudits.get(ticket).add(new Action<>(Action.Direction.USED, bus));
        }
        bus.removeTickets(ticketsToUse);
        return true;
    }

    @Override
    public synchronized boolean expireTickets(BusSol bus, Set<TicketSol> ticketsToExpire) {
        if (!bus.getTickets().containsAll(ticketsToExpire)) {
            return false;
        }

        for (TicketSol ticket : ticketsToExpire) {
            if (ticket.getStatus() != Ticket.Status.IN_CIRCULATION) {
                return false;
            }
            ticket.setStatus(Ticket.Status.EXPIRED);
            ticketAudits.get(bus).add(new Action<>(Action.Direction.EXPIRED, ticket));
            busAudits.get(ticket).add(new Action<>(Action.Direction.EXPIRED, bus));
        }

        bus.removeTickets(ticketsToExpire);
        tickets.values().removeIf(t -> ticketsToExpire.contains(t));
        return true;
    }




    @Override
    public synchronized Set<TicketSol> getTickets() {
        Set<TicketSol> allTickets = new HashSet<>();
        synchronized (this) {  // Ensure depot-wide consistency
            for (BusSol bus : buses) {
                synchronized (bus) {  // Lock each bus before reading
                    allTickets.addAll(bus.getTickets());
                }
            }
        }
        return allTickets;
//        return tickets.values().stream()
//                .filter(ticket -> ticket.getStatus() == Ticket.Status.IN_CIRCULATION)
//                .collect(Collectors.toSet());
    }

    @Override
    public synchronized Set<TicketSol> getTickets(BusSol bus) {
        return bus.getTickets().stream()
                .filter(ticket -> ticket.getStatus() == Ticket.Status.IN_CIRCULATION)
                .collect(Collectors.toSet());
    }

    @Override
    public List<Action<TicketSol>> audit(BusSol bus) {
        return ticketAudits.getOrDefault(bus, new ArrayList<>());
    }

    @Override
    public List<Action<BusSol>> audit(TicketSol ticket) {
        return busAudits.getOrDefault(ticket, new ArrayList<>());
    }
}