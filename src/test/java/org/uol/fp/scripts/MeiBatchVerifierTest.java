package org.uol.fp.scripts;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.uol.fp.service.MeiToJsonService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MeiBatchVerifierTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void testAllFieldsPresent() throws Exception {
        String json = "{\n" +
                "  \"titles\": {\n" +
                "    \"de\": \"3 Symphonische Dichtungen\",\n" +
                "    \"en\": \"Three Small Tone Poems\"\n" +
                "  },\n" +
                "  \"composer\": \"Frederick Delius\",\n" +
                "  \"classification\": [\n" +
                "    \"Instrumental music\",\n" +
                "    \"Orchestral music\"\n" +
                "  ],\n" +
                "  \"creation\": {\n" +
                "    \"start\": 1889,\n" +
                "    \"end\": 1890\n" +
                "  },\n" +
                "  \"performances\": [\n" +
                "    {\n" +
                "      \"date\": \"1946-11-18\",\n" +
                "      \"venue\": \"Central Hall, Westminster\",\n" +
                "      \"place\": \"London\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        MeiToJsonService fakeService = Mockito.mock(MeiToJsonService.class);
        Mockito.when(fakeService.meiToJson(Mockito.anyString())).thenReturn(json);

        List<String> result = MeiBatchVerifier.verifyUrl("fakeUrl", fakeService, mapper);
        assertTrue(result.isEmpty());
    }

    @Test
    void testMissingComposerNode() throws Exception {
        // no composer node at all
        String json = "{\n" +
                "  \"titles\": {\n" +
                "    \"de\": \"3 Symphonische Dichtungen\",\n" +
                "    \"en\": \"Three Small Tone Poems\"\n" +
                "  },\n" +
                "  \"classification\": [\n" +
                "    \"Instrumental music\",\n" +
                "    \"Orchestral music\"\n" +
                "  ],\n" +
                "  \"creation\": {\n" +
                "    \"start\": 1889,\n" +
                "    \"end\": 1890\n" +
                "  },\n" +
                "  \"performances\": [\n" +
                "    {\n" +
                "      \"date\": \"1946-11-18\",\n" +
                "      \"venue\": \"Central Hall, Westminster\",\n" +
                "      \"place\": \"London\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        MeiToJsonService fakeService = Mockito.mock(MeiToJsonService.class);
        Mockito.when(fakeService.meiToJson(Mockito.anyString())).thenReturn(json);

        List<String> result = MeiBatchVerifier.verifyUrl("fakeUrl", fakeService, mapper);
        assertTrue(result.contains("composer"), "Composer should be flagged as empty");
    }

    @Test
    void testBlankComposer() throws Exception {
        String json = "{\n" +
                "  \"titles\": {\n" +
                "    \"de\": \"3 Symphonische Dichtungen\",\n" +
                "    \"en\": \"Three Small Tone Poems\"\n" +
                "  },\n" +
                "  \"composer\": \"\",\n" +
                "  \"classification\": [\n" +
                "    \"Instrumental music\",\n" +
                "    \"Orchestral music\"\n" +
                "  ],\n" +
                "  \"creation\": {\n" +
                "    \"start\": 1889,\n" +
                "    \"end\": 1890\n" +
                "  },\n" +
                "  \"performances\": [\n" +
                "    {\n" +
                "      \"date\": \"1946-11-18\",\n" +
                "      \"venue\": \"Central Hall, Westminster\",\n" +
                "      \"place\": \"London\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        MeiToJsonService fakeService = Mockito.mock(MeiToJsonService.class);
        Mockito.when(fakeService.meiToJson(Mockito.anyString())).thenReturn(json);

        List<String> result = MeiBatchVerifier.verifyUrl("fakeUrl", fakeService, mapper);
        assertTrue(result.contains("composer"), "Blank composer should be flagged as empty");
    }

    @Test
    void testMissingAllFields() throws Exception {
        String json = "{}";

        MeiToJsonService fakeService = Mockito.mock(MeiToJsonService.class);
        Mockito.when(fakeService.meiToJson(Mockito.anyString())).thenReturn(json);;

        List<String> result = MeiBatchVerifier.verifyUrl("fakeUrl", fakeService, mapper);

        assertEquals(List.of("titles", "composer", "classification", "creation", "performances"), result);
    }
}

