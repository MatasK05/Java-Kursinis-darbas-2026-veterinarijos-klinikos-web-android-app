package com.mkam.kursinis.api;

import com.mkam.kursinis.api.dto.*;
import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.MessageService;
import com.mkam.kursinis.service.ReportService;
import com.mkam.kursinis.service.ReservationService;
import com.mkam.kursinis.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservations = new ReservationService();
    private final MessageService messages = new MessageService();
    private final ReportService reports = new ReportService();
    private final ReviewService reviews = new ReviewService();
    private final SessionTokens tokens;

    public ReservationController(SessionTokens tokens) {
        this.tokens = tokens;
    }

    //owner sees own, caretaker sees assigned reservations
    @GetMapping
    public List<ReservationResponse> list(@RequestHeader(name = "Authorization", required = false) String token,
                                          @RequestParam(name = "status", required = false) ReservationStatus status) {
        User user = tokens.currentUser(token);
        Map<Long, Long> unread = messages.unreadCounts(user);
        List<ReservationResponse> result = new ArrayList<>();
        for (Reservation reservation : reservations.listFor(user, status)) {
            result.add(ReservationResponse.from(reservation, unread.getOrDefault(reservation.getId(), 0L)));
        }
        return result;
    }

    @GetMapping("/{id}")
    public ReservationResponse get(@RequestHeader(name = "Authorization", required = false) String token,
                                   @PathVariable("id") Long id) {
        User user = tokens.currentUser(token);
        Reservation reservation = reservations.find(user, id);
        return ReservationResponse.from(reservation, messages.unreadCounts(user).getOrDefault(id, 0L));
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> create(@RequestHeader(name = "Authorization", required = false) String token,
                                                      @RequestBody ReservationRequest request) {
        User user = tokens.currentUser(token);
        Reservation created = reservations.create(user, request.petId(), request.serviceId(), request.employeeId(),
                request.start(), request.notes());
        return ResponseEntity.created(URI.create("/api/reservations/" + created.getId()))
                .body(ReservationResponse.from(created, 0));
    }

    @PutMapping("/{id}/status")
    public ReservationResponse changeStatus(@RequestHeader(name = "Authorization", required = false) String token,
                                            @PathVariable("id") Long id, @RequestBody StatusRequest request) {
        if (request.status() == null) throw new IllegalArgumentException("Nurodykite naują būseną.");
        Reservation changed = reservations.changeStatus(tokens.currentUser(token), id, request.status());
        return ReservationResponse.from(changed, 0);
    }

    @GetMapping("/{id}/messages")
    public List<MessageResponse> messages(@RequestHeader(name = "Authorization", required = false) String token,
                                          @PathVariable("id") Long id) {
        User user = tokens.currentUser(token);
        List<MessageResponse> result = new ArrayList<>();
        for (Message message : messages.openChat(user, id)) {
            result.add(MessageResponse.from(message, user.getId(), messages.isUnreadFor(user, message)));
        }
        return result;
    }

    @PostMapping("/{id}/messages")
    public ResponseEntity<MessageResponse> send(@RequestHeader(name = "Authorization", required = false) String token,
                                                @PathVariable("id") Long id, @RequestBody MessageRequest request) {
        User user = tokens.currentUser(token);
        Message message = messages.send(user, id, request.recipientId(), request.text());
        return ResponseEntity.status(201).body(MessageResponse.from(message, user.getId(), false));
    }

    @GetMapping("/{id}/report")
    public ReportResponse report(@RequestHeader(name = "Authorization", required = false) String token,
                                 @PathVariable("id") Long id) {
        User user = tokens.currentUser(token);
        return ReportResponse.from(reports.getReport(user, id), reports.photos(user, id));
    }

    @PutMapping("/{id}/report")
    public ReportResponse saveReport(@RequestHeader(name = "Authorization", required = false) String token,
                                     @PathVariable("id") Long id, @RequestBody ReportRequest request) {
        User user = tokens.currentUser(token);
        ServiceReport report = reports.save(user, id, request.description(), request.walkedKm(), request.fed(), null, null);
        return ReportResponse.from(report, reports.photos(user, id));
    }

    @PostMapping("/{id}/report/start")
    public ReportResponse start(@RequestHeader(name = "Authorization", required = false) String token,
                                @PathVariable("id") Long id) {
        User user = tokens.currentUser(token);
        return ReportResponse.from(reports.start(user, id), reports.photos(user, id));
    }

    @PostMapping("/{id}/report/finish")
    public ReportResponse finish(@RequestHeader(name = "Authorization", required = false) String token,
                                 @PathVariable("id") Long id) {
        User user = tokens.currentUser(token);
        return ReportResponse.from(reports.finish(user, id), reports.photos(user, id));
    }

    @PostMapping("/{id}/photos")
    public ResponseEntity<Map<String, Long>> addPhoto(@RequestHeader(name = "Authorization", required = false) String token,
                                                      @PathVariable("id") Long id, @RequestBody PhotoRequest request) {
        byte[] data;
        try {
            data = Base64.getDecoder().decode(request.base64() == null ? "" : request.base64());
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("Netinkamas nuotraukos formatas.");
        }
        ReportPhoto photo = reports.addPhoto(tokens.currentUser(token), id, request.fileName(), data);
        return ResponseEntity.created(URI.create("/api/photos/" + photo.getId())).body(Map.of("id", photo.getId()));
    }

    @GetMapping("/{id}/incidents")
    public List<IncidentResponse> incidents(@RequestHeader(name = "Authorization", required = false) String token,
                                            @PathVariable("id") Long id) {
        List<IncidentResponse> result = new ArrayList<>();
        for (Incident incident : reports.incidents(tokens.currentUser(token), id)) result.add(IncidentResponse.from(incident));
        return result;
    }

    @PostMapping("/{id}/incidents")
    public ResponseEntity<IncidentResponse> addIncident(@RequestHeader(name = "Authorization", required = false) String token,
                                                        @PathVariable("id") Long id, @RequestBody IncidentRequest request) {
        Incident incident = reports.addIncident(tokens.currentUser(token), id, request.description());
        return ResponseEntity.status(201).body(IncidentResponse.from(incident));
    }

    @GetMapping("/{id}/reviews")
    public List<ReviewResponse> reviews(@RequestHeader(name = "Authorization", required = false) String token,
                                        @PathVariable("id") Long id) {
        List<ReviewResponse> result = new ArrayList<>();
        for (Review review : reviews.forReservation(tokens.currentUser(token), id)) result.add(ReviewResponse.from(review));
        return result;
    }

    @PostMapping("/{id}/reviews")
    public ResponseEntity<ReviewResponse> addReview(@RequestHeader(name = "Authorization", required = false) String token,
                                                    @PathVariable("id") Long id, @RequestBody ReviewRequest request) {
        Review review = reviews.create(tokens.currentUser(token), id, request.rating(), request.petBehaviourRating(),
                request.comment());
        return ResponseEntity.status(201).body(ReviewResponse.from(review));
    }
}
