package dev.farhan.movies.controller;

import dev.farhan.movies.model.Review;
import dev.farhan.movies.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// ... existing code ...
@Validated
@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Operations for managing reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @Operation(
            summary = "Create a review",
            description = "Creates a new review for a movie identified by its IMDb ID"
    )
    @ApiResponse(responseCode = "201", description = "Review created",
            content = @Content(schema = @Schema(implementation = Review.class)))
    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content)
    @ApiResponse(responseCode = "404", description = "Movie not found", content = @Content)
    public ResponseEntity<Review> createReview(@Valid @RequestBody CreateReviewRequest request) {
        Review review = reviewService.createReview(request.body(), request.imdbId());
        return ResponseEntity.status(HttpStatus.CREATED).body(review);
    }

    public record CreateReviewRequest(
            @NotBlank String body,
            @NotBlank String imdbId
    ) {
    }
}