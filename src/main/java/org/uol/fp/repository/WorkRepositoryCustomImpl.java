package org.uol.fp.repository;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import org.uol.fp.model.General;

import java.util.ArrayList;
import java.util.List;

@Repository
public class WorkRepositoryCustomImpl implements WorkRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    public WorkRepositoryCustomImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<General> search(String title, String composer, List<String> genre,
                                Integer startYear, Integer endYear,
                                String performancePlace, String performanceVenue,
                                String performanceDate) {

        List<Criteria> filters = new ArrayList<>();

        if (title != null && !title.isEmpty()) {
            filters.add(Criteria.where("titles.en").regex(title, "i"));
        }
        if (composer != null && !composer.isEmpty()) {
            filters.add(Criteria.where("composer").regex(composer, "i"));
        }
        if (genre != null && !genre.isEmpty()) {
            //filters.add(Criteria.where("classification").in(genre));
            filters.add(new Criteria().orOperator(
                    genre.stream()
                            .map(g -> Criteria.where("classification").regex("^" + g + "$", "i"))
                            .toArray(Criteria[]::new)
            ));
        }
        if (startYear != null) {
            filters.add(Criteria.where("creation.start").gte(startYear));
        }
        if (endYear != null) {
            filters.add(Criteria.where("creation.end").lte(endYear));

        }
        if (performancePlace != null && !performancePlace.isEmpty()) {
            filters.add(Criteria.where("performances.place").regex(performancePlace, "i"));
        }
        if (performanceVenue != null && !performanceVenue.isEmpty()) {
            filters.add(Criteria.where("performances.venue").regex(performanceVenue, "i"));
        }
        if (performanceDate != null && !performanceDate.isEmpty()) {
            // Match dates starting with the input, e.g. "1890" matches "1890-02-14"
            filters.add(Criteria.where("performances.date").regex("^" + performanceDate));
        }

        Query query = new Query();
        if (!filters.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(filters.toArray(new Criteria[0])));
        }

        return mongoTemplate.find(query, General.class);
    }
}
