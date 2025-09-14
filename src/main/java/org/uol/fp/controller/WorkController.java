package org.uol.fp.controller;

import org.springframework.web.bind.annotation.*;
import org.uol.fp.model.General;
import org.uol.fp.repository.WorkRepository;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class WorkController {

    private final WorkRepository workRepository;

    public WorkController(WorkRepository workRepository) {
        this.workRepository = workRepository;
    }

    @GetMapping("/api/all")
    public List<General> getAll() {
        return workRepository.findAll();
    }

    @GetMapping("/api/title/{title}")
    public List<General> getMusicByTitle(@PathVariable String title) {
        return workRepository.findByTitlesEnIgnoreCase(title); // TODO: this has to be exact match for now http://localhost:8080/api/title/Caprice%20and%20Elegy
    }

    @GetMapping("/api/composer/{composer}")
    public List<General> getMusicByComposer(@PathVariable String composer) {
        return workRepository.findByComposerIgnoreCase(composer);
    }

    @GetMapping("/api/genre/{genre}")
    public List<General> getMusicByGenre(@PathVariable String genre) {
        return workRepository.findByClassificationContainingIgnoreCase(genre);
    }

    // combine multi conditions
    // http://localhost:8080/api/search?title=The%20Inexstinguishable&composer=Carl%20Nielsen&startYear=1914&endYear=1916
    // Nielsen's works created later than 1914 http://localhost:8080/api/search?composer=Carl%20Nielsen&startYear=1914
    @GetMapping("/api/search")
    public List<General> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String composer,
            @RequestParam(required = false) List<String> genre,
            @RequestParam(required = false) Integer startYear,
            @RequestParam(required = false) Integer endYear,
            @RequestParam(required = false) String performancePlace,
            @RequestParam(required = false) String performanceVenue,
            @RequestParam(required = false) String performanceDate
    ) {
        return workRepository.search(title, composer, genre, startYear, endYear, performancePlace, performanceVenue, performanceDate);
    }
}
