package org.uol.fp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MeiToJsonServiceTest {

    @Autowired
    private MeiToJsonService service;

    @Test
    void testSampleMeiConversion() throws Exception {
        String url = Paths.get("src/test/resources/delius_3symphonischedichtungen.xml").toUri().toString();
        String actualJson = service.meiToJson(url);
        String expectedJson = Files.readString(Paths.get("src/test/resources/delius_3symphonischedichtungen.json"));

        ObjectMapper mapper = new ObjectMapper();
        JsonNode actualNode = mapper.readTree(actualJson);
        JsonNode expectedNode = mapper.readTree(expectedJson);
        // Compare JSON objects instead of raw strings
        // Use Jackson’s JsonNode to normalize before comparing passes if semantically equal
        assertEquals(expectedNode, actualNode);
    }
}
