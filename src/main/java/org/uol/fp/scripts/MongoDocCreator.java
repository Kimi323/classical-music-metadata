package org.uol.fp.scripts;

import com.mongodb.*;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.uol.fp.service.MeiToJsonService;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class MongoDocCreator {

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Please specify a composer, delius or nielsen");
        }

        String composer = args[0];
        MeiToJsonService service = new MeiToJsonService();
        List<String> urls = getUrls(composer);
        int total = urls.size();
        System.out.println("About to insert " + urls.size() + " documents into classic_music_meta.works");


        // mongo db connection
        String connectionString = "mongodb+srv://kimi:flyhorse323@free-cluster.mlr4tcm.mongodb.net/?retryWrites=true&w=majority&appName=free-cluster";
        ServerApi serverApi = ServerApi.builder()
                .version(ServerApiVersion.V1)
                .build();
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(connectionString))
                .serverApi(serverApi)
                .build();

        try (MongoClient mongoClient = MongoClients.create(settings)) {
            try {
                // Send a ping to confirm a successful connection
                MongoDatabase database = mongoClient.getDatabase("classic_music_meta");
                MongoCollection<Document> works = database.getCollection("works");
                System.out.println("Successfully connected to MongoDB!");

                int count = 0;
                for (String url : urls) {
                    String json = service.meiToJson(url);
                    // Convert JSON string to BSON Document
                    Document doc = Document.parse(json);
                    // Insert document
                    works.insertOne(doc);
                    count++;
                    System.out.println("Inserted " + count + "/" + total);
                }

            } catch (MongoException e) {
                System.err.println("Error when inserting document to mongo db, error message: " + e.getMessage());
            }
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
}
