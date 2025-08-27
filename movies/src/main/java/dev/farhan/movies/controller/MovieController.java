package dev.farhan.movies.controller;

import dev.farhan.movies.model.Movie;
import dev.farhan.movies.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/movies")
@Validated
@Tag(name = "Movies", description = "Operations for managing movies")
public class MovieController {

    // Use service layer to access repository
    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    @Operation(summary = "List all movies", description = "Returns a list of all movies")
    public ResponseEntity<List<Movie>> getAll() {
        return ResponseEntity.ok(movieService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a movie by ID", description = "Returns a movie by its MongoDB ObjectId")
    public ResponseEntity<Movie> getById(@PathVariable String id) {
        ObjectId objectId;
        try {
            objectId = new ObjectId(id);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
        return movieService.findById(objectId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/imdb/{imdbId}")
    @Operation(summary = "Get a movie by IMDb ID", description = "Returns a movie by its IMDb identifier")
    public ResponseEntity<Movie> getByImdbId(@PathVariable String imdbId) {
        return movieService.findByImdbId(imdbId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new movie", description = "Creates a new movie resource")
    public ResponseEntity<Movie> create(@Valid @RequestBody CreateMovieRequest request) {
        Movie movie = new Movie();
        movie.setImdbId(request.imdbId());
        movie.setTitle(request.title());
        movie.setReleaseDate(request.releaseDate().toString());
        movie.setPoster(request.posterUrl());
        movie.setGenres(request.genres() == null ? List.of() : List.copyOf(request.genres()));
        // optional fields not present in the request will remain null

        Movie saved = movieService.save(movie);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing movie", description = "Updates fields on an existing movie")
    public ResponseEntity<Movie> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateMovieRequest request
    ) {
        ObjectId objectId;
        try {
            objectId = new ObjectId(id);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }

        Optional<Movie> existingOpt = movieService.findById(objectId);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Movie existing = existingOpt.get();
        if (request.title() != null) existing.setTitle(request.title());
        if (request.releaseDate() != null) existing.setReleaseDate(request.releaseDate().toString());
        if (request.genres() != null) existing.setGenres(List.copyOf(request.genres()));
        if (request.posterUrl() != null) existing.setPoster(request.posterUrl());

        Movie saved = movieService.save(existing);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a movie", description = "Deletes a movie by its MongoDB ObjectId")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        ObjectId objectId;
        try {
            objectId = new ObjectId(id);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }

        if (!movieService.existsById(objectId)) {
            return ResponseEntity.notFound().build();
        }
        movieService.deleteById(objectId);
        return ResponseEntity.noContent().build();
    }

    // DTOs
    // Note: Removed the inner record Movie. Using the MongoDB entity class dev.farhan.movies.Movie instead.

    public record CreateMovieRequest(
            @NotBlank String title,
            @NotNull @PastOrPresent LocalDate releaseDate,
            @NotBlank String imdbId,
            @Size(max = 10) List<@NotBlank String> genres,
            String posterUrl
    ) {
    }

    public record UpdateMovieRequest(
            String title,
            @PastOrPresent LocalDate releaseDate,
            @Size(max = 10) List<@NotBlank String> genres,
            String posterUrl
    ) {
    }
}
