package org.uol.fp.scripts;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.uol.fp.service.MeiToJsonService;

import java.io.*;
import java.util.*;

public class MeiBatchVerifier {

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.out.println("Please specify a composer, delius or nielsen");
        }
        String composer = args[0];

        MeiToJsonService service = new MeiToJsonService();
        ObjectMapper mapper = new ObjectMapper();
        List<String> urls = getUrls(composer);
        List<String> urlsSuccessful = new ArrayList<>();
        List<String> urlsContainEmptyFields = new ArrayList<>();
        List<String> urlsContainError = new ArrayList<>();

        for (String url : urls) {
            try {
                List<String> emptyFields = verifyUrl(url, service, mapper);

                if (!emptyFields.isEmpty()) {
                    System.out.println("Empty fields found. Url: " + url + ", empty fields: " + emptyFields);
                    urlsContainEmptyFields.add(url);
                } else {
                    System.out.println(url + " OK");
                    urlsSuccessful.add(url);
                }

            } catch (Exception e) {
                System.err.println("Error when converting " + url + ", error message: " + e.getMessage());
                urlsContainError.add(url);
            }
        }

        // summary
        System.out.println("\n--- Summary ---");
        if (urlsContainEmptyFields.isEmpty() && urlsContainError.isEmpty()) {
            System.out.println("All URLs look fine!");
        } else {
            System.out.println("Count of URLs successful: " + urlsSuccessful.size());
            System.out.println("Count of URLs has empty fields: " + urlsContainEmptyFields.size());
            System.out.println("Count of URLs has error: " + urlsContainError.size());
        }
    }

    private static List<String> getUrls(String composer) throws IOException {
        List<String> urls = new ArrayList<>();
        ClassLoader classLoader = MeiBatchVerifier.class.getClassLoader();
        String csvName = "nielsen".equalsIgnoreCase(composer)? "instrumental-music-nielsen.csv" : "instrumental-music-delius.csv";
        try (InputStream inputStream = classLoader.getResourceAsStream(csvName)) {
            if (inputStream == null) {
                throw new FileNotFoundException("Csv file not found!");
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (!line.isEmpty()) {
                        if ("Delius".equalsIgnoreCase(composer)) {
                            urls.add("https://delius.music.ox.ac.uk/catalogue/download_xml.html?doc=" + line + ".xml");
                        } else if ("nielsen".equalsIgnoreCase(composer)) {
                            urls.add("https://www.kb.dk/dcm/cnw/download_xml.xq?doc=" + line + ".xml");
                        }
                    }
                }
            }
        }
        return urls;
    }

    public static List<String> verifyUrl(String url, MeiToJsonService service, ObjectMapper mapper) throws Exception {
        // convert MEI to JSON
        String json = service.meiToJson(url);
        JsonNode root = mapper.readTree(json);

        List<String> emptyFields = new ArrayList<>();

        // check if each field is missing, null, or just whitespace
        if (root.path("titles").isEmpty()) {
            emptyFields.add("titles");
        }
        if (!root.hasNonNull("composer") || root.get("composer").asText().isBlank()) {
            emptyFields.add("composer");
        }
        if (!root.has("classification") || root.get("classification").isEmpty()) {
            emptyFields.add("classification");
        }
        if (!root.has("creation") || root.get("creation").isEmpty()) {
            emptyFields.add("creation");
        }
        if (!root.has("performances") || root.get("performances").isEmpty()) {
            emptyFields.add("performances");
        }

        return emptyFields;
    }
}
