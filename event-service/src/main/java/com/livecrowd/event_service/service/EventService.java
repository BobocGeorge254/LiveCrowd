package com.livecrowd.event_service.service;

import com.livecrowd.event_service.dto.EventRequest;
import com.livecrowd.event_service.dto.EventResponse;
import com.livecrowd.event_service.model.Event;
import com.livecrowd.event_service.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {

    private final EventRepository eventRepository;

    public void createEvent(EventRequest eventRequest) {
        Event event = Event.builder()
                        .name(eventRequest.getName())
                        .location(eventRequest.getLocation())
                        .startTime(eventRequest.getStartTime())
                        .endTime(eventRequest.getEndTime())
                        .isActive(eventRequest.getIsActive())
                        .imageUrl(eventRequest.getImageUrl())
                        .build();

        eventRepository.save(event);
        log.info("Event " + event.getId() + " is saved!");
    }

    public List<EventResponse> getAllEvents() {
        List<Event> events = eventRepository.findAll();
        return events.stream().map(this::mapToEventResponse).toList();
    }

    private EventResponse mapToEventResponse(Event event) {
       return EventResponse.builder()
                .id(event.getId())
                .name(event.getName())
                .location(event.getLocation())
                .startTime(event.getStartTime())
                .endTime(event.getEndTime())
                .isActive(event.getIsActive())
                .imageUrl(event.getImageUrl())
                .build();
    }
}

