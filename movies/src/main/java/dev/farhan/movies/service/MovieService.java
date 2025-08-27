package dev.farhan.movies.service;

import dev.farhan.movies.model.Movie;
import dev.farhan.movies.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;

    public List<Movie> findAll() {
        return movieRepository.findAll();
    }

    public Optional<Movie> findById(ObjectId id) {
        return movieRepository.findById(id);
    }

    public Optional<Movie> findByImdbId(String imdbId) {
        return movieRepository.findByImdbId(imdbId);
    }

    public Movie save(Movie movie) {
        return movieRepository.save(movie);
    }

    public boolean existsById(ObjectId id) {
        return movieRepository.existsById(id);
    }

    public void deleteById(ObjectId id) {
        movieRepository.deleteById(id);
    }
}
