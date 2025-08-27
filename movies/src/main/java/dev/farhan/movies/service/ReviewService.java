package dev.farhan.movies.service;

import dev.farhan.movies.model.Movie;
import dev.farhan.movies.model.Review;
import dev.farhan.movies.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private static final String MOVIE_NOT_FOUND_MESSAGE = "Movie not found for imdbId: %s";

    private final MongoTemplate mongoTemplate;
    private final ReviewRepository reviewRepository;

    public Review createReview(String reviewBody, String imdbId) {
        // create and persist the review
        final Review review = reviewRepository.save(new Review(reviewBody));

        // atomically attach the review to the movie using MongoTemplate
        final Query query = Query.query(Criteria.where("imdbId").is(imdbId));
        final Update update = new Update().push("reviewIds", review);
        final Movie updated = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Movie.class
        );

        if (updated == null) {
            throw new IllegalArgumentException(String.format(MOVIE_NOT_FOUND_MESSAGE, imdbId));
        }

        return review;
    }
}