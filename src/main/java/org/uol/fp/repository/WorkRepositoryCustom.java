package org.uol.fp.repository;

import org.uol.fp.model.General;
import java.util.List;

public interface WorkRepositoryCustom {
    List<General> search(
            String title,
            String composer,
            List<String> genre,
            Integer startYear,
            Integer endYear,
            String performancePlace,
            String performanceVenue,
            String performanceDate
    );
}
