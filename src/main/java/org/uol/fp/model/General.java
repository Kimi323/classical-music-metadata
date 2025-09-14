package org.uol.fp.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;
import java.util.Map;

@Data
@Document(collection = "works")
public class General {
    @Id
    private String id;
    private Titles titles;
    private String composer;
    private List<String> classification;
    private Creation creation;
    private List<Performance> performances;

    @Data
    public static class Titles {
        private String en;
        private String de;
    }

    @Data
    public static class Creation {
        private int start;
        private int end;
    }

    @Data
    public static class Performance {
        private String date;
        private String venue;
        private String place;
    }
}
