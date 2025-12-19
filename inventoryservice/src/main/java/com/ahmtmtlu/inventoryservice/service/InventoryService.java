package com.ahmtmtlu.inventoryservice.service;

import com.ahmtmtlu.inventoryservice.entity.Event;
import com.ahmtmtlu.inventoryservice.entity.Venue;
import com.ahmtmtlu.inventoryservice.repository.EventRepository;
import com.ahmtmtlu.inventoryservice.repository.VenueRepository;
import com.ahmtmtlu.inventoryservice.response.EventInventoryResponse;
import com.ahmtmtlu.inventoryservice.response.VenueInventoryResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class InventoryService {

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;

    @Autowired
    public InventoryService(final EventRepository eventRepository, final VenueRepository venueRepository){
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
    }

    public List<EventInventoryResponse> getAllEvents(){
        final List<Event> events = eventRepository.findAll();
        return events.stream().map(event -> EventInventoryResponse.builder()
                .event(event.getName())
                .capacity(event.getLeftCapacity())
                .venue(event.getVenue())
                .build()).collect(Collectors.toList());
    }

    public VenueInventoryResponse getVenueInformation(final Long venueId){
        final Venue venue = venueRepository.findById(venueId).orElse(null);

        return VenueInventoryResponse.builder()
                .venueId(venue.getId())
                .venueName(venue.getName())
                .totalCapacity(venue.getTotalCapacity())
                .build();
    }

    public EventInventoryResponse getEventInventory(final Long eventId){
        final Event event = eventRepository.findById(eventId).orElseThrow(null);

        return EventInventoryResponse.builder()
                .event(event.getName())
                .venue(event.getVenue())
                .capacity(event.getLeftCapacity())
                .ticketPrice(event.getTicketPrice())
                .eventId(event.getId())
                .build();
    }


    public void updateEventCapacity(final Long eventId, final Long ticketBooked){
        final Event event = eventRepository.findById(eventId).orElseThrow(null);
        event.setLeftCapacity(event.getLeftCapacity() - ticketBooked);
        eventRepository.saveAndFlush(event);
        log.info("Updated event capacity for event id: {} with tickets booked: {}", eventId, ticketBooked);
    }


}
