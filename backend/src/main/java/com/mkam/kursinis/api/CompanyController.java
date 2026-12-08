package com.mkam.kursinis.api;

import com.mkam.kursinis.api.dto.*;
import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.*;
import com.mkam.kursinis.service.CommentService.CommentNode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

//provider profile, public comments, message editing and photos
@RestController
@RequestMapping("/api")
public class CompanyController {
    private final DataStore store = new DataStore();
    private final RatingService ratings = new RatingService();
    private final ReviewService reviews = new ReviewService();
    private final CommentService comments = new CommentService();
    private final MessageService messages = new MessageService();
    private final ReportService reports = new ReportService();
    private final SessionTokens tokens;

    public CompanyController(SessionTokens tokens) {
        this.tokens = tokens;
    }

    @GetMapping("/companies/{id}")
    public CompanyResponse company(@RequestHeader(name = "Authorization", required = false) String token,
                                   @PathVariable("id") Long id) {
        tokens.currentUser(token);
        Company company = store.find(Company.class, id);
        RatingService.Rating rating = ratings.companyRating(id);
        List<ServiceResponse> services = new ArrayList<>();
        for (Service service : new CompanyService().activeServicesOf(id)) {
            services.add(ServiceResponse.from(service, rating, null, 0));
        }
        List<ReviewResponse> reviewList = new ArrayList<>();
        for (Review review : reviews.forCompany(id)) reviewList.add(ReviewResponse.from(review));
        return CompanyResponse.from(company, rating, services, reviewList);
    }

    @GetMapping("/companies/{id}/comments")
    public List<CommentResponse> comments(@RequestHeader(name = "Authorization", required = false) String token,
                                          @PathVariable("id") Long id) {
        tokens.currentUser(token);
        List<CommentResponse> result = new ArrayList<>();
        for (CommentNode node : comments.tree(id)) result.add(CommentResponse.from(node));
        return result;
    }

    @PostMapping("/companies/{id}/comments")
    public ResponseEntity<CommentResponse> addComment(@RequestHeader(name = "Authorization", required = false) String token,
                                                      @PathVariable("id") Long id, @RequestBody CommentRequest request) {
        Comment comment = comments.add(tokens.currentUser(token), id, request.parentId(), request.text());
        return ResponseEntity.status(201).body(CommentResponse.from(new CommentNode(comment, List.of())));
    }

    @PutMapping("/comments/{id}")
    public CommentResponse editComment(@RequestHeader(name = "Authorization", required = false) String token,
                                       @PathVariable("id") Long id, @RequestBody CommentRequest request) {
        Comment comment = comments.edit(tokens.currentUser(token), id, request.text());
        return CommentResponse.from(new CommentNode(comment, List.of()));
    }

    @PutMapping("/messages/{id}")
    public MessageResponse editMessage(@RequestHeader(name = "Authorization", required = false) String token,
                                       @PathVariable("id") Long id, @RequestBody MessageRequest request) {
        User user = tokens.currentUser(token);
        return MessageResponse.from(messages.edit(user, id, request.text()), user.getId(), false);
    }

    @GetMapping("/photos/{id}")
    public ResponseEntity<byte[]> photo(@RequestHeader(name = "Authorization", required = false) String token,
                                        @PathVariable("id") Long id) {
        ReportPhoto photo = reports.photo(tokens.currentUser(token), id);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(photo.getData());
    }
}
