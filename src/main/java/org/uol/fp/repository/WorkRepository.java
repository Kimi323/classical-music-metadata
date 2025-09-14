package org.uol.fp.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import org.uol.fp.model.General;

import java.util.List;

@Repository
public interface WorkRepository extends MongoRepository<General, String>, WorkRepositoryCustom {
    List<General> findByComposerIgnoreCase(String composer);
    List<General> findByClassificationContainingIgnoreCase(String genre);
    List<General> findByTitlesEnIgnoreCase(String title);
    // Spring won’t magically know how to implement it (since it’s not a derived query like findByXxx).
    // need to provide a custom repository implementation
    List<General> search(String title, String composer, List<String> genre, Integer startYear, Integer endYear, String performancePlace, String performanceVenue, String performanceDate);
}
