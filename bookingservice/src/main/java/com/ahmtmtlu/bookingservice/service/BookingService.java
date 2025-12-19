package com.ahmtmtlu.bookingservice.service;

import com.ahmtmtlu.bookingservice.client.InventoryServiceClient;
import com.ahmtmtlu.bookingservice.entity.Customer;
import com.ahmtmtlu.bookingservice.event.BookingEvent;
import com.ahmtmtlu.bookingservice.repository.CustomerRepository;
import com.ahmtmtlu.bookingservice.request.BookingRequest;
import com.ahmtmtlu.bookingservice.response.BookingResponse;
import com.ahmtmtlu.bookingservice.response.InventoryResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
public class BookingService {

    private final CustomerRepository customerRepository;
    private final InventoryServiceClient inventoryServiceClient;
    private final KafkaTemplate<String, BookingEvent> kafkaTemplate;

    @Autowired
    public BookingService(final CustomerRepository customerRepository,
                          final InventoryServiceClient inventoryServiceClient,
                          final KafkaTemplate<String, BookingEvent> kafkaTemplate
    ){
        this.customerRepository = customerRepository;
        this.inventoryServiceClient = inventoryServiceClient;
        this.kafkaTemplate = kafkaTemplate;
    }


    public BookingResponse createBooking(final BookingRequest request){

        final Customer customer = customerRepository.findById(request.getUserId()).orElseThrow(()-> new RuntimeException("Customer not found!"));

        final InventoryResponse inventoryResponse = inventoryServiceClient.getInventory(request.getEventId());

        log.info("Inventory service response: {}" , inventoryResponse);

        if(inventoryResponse.getCapacity() < request.getTicketCount()){
            throw new RuntimeException("Not enough inventory");
        }

        final BookingEvent bookingEvent = createBookingEvent(request, customer, inventoryResponse);

        kafkaTemplate.send("Booking", bookingEvent);
        log.info("Booking sent to kafka: {}", bookingEvent);

        return BookingResponse.builder()
                .userId(bookingEvent.getUserId())
                .eventId(bookingEvent.getEventId())
                .ticketCount(bookingEvent.getTicketCount())
                .totalPrice(bookingEvent.getTotalPrice())
                .build();
    }

    private BookingEvent createBookingEvent(final BookingRequest request,
                                            final Customer customer,
                                            final InventoryResponse inventoryResponse){
        return BookingEvent.builder()
                .userId(customer.getId())
                .eventId(request.getEventId())
                .ticketCount(request.getTicketCount())
                .totalPrice(inventoryResponse.getTicketPrice().multiply(BigDecimal.valueOf(request.getTicketCount())))
                .build();
    }

}
