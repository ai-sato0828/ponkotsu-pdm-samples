package example;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import org.junit.jupiter.api.Test;

import static example.NoticeSettings.*;
import static org.junit.jupiter.api.Assertions.*;

class NoticeSettingsTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void privateFieldNameIsNotTheJsonName() throws Exception {
        PrivateField dto = new PrivateField();
        dto.setActive(true);
        String json = mapper.writeValueAsString(dto);
        assertEquals(mapper.readTree("{\"active\":true}"), mapper.readTree(json));
        assertTrue(mapper.readValue(json, PrivateField.class).isActive());
    }

    @Test
    void publicFieldIntroducesASecondName() throws Exception {
        TwoNames dto = new TwoNames();
        dto.setActive(true);
        JsonNode output = mapper.readTree(mapper.writeValueAsString(dto));
        assertEquals(2, output.size());
        assertEquals(mapper.readTree("{\"active\":true,\"isActive\":true}"), output);
    }

    @Test
    void unknownNameMayThrowOrBeIgnored() throws Exception {
        String payload = "{\"isActive\":true}";
        UnrecognizedPropertyException error = assertThrows(UnrecognizedPropertyException.class,
                () -> mapper.readValue(payload, PrivateField.class));
        assertEquals("isActive", error.getPropertyName());
        PrivateField ignored = mapper.readerFor(PrivateField.class)
                .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .readValue(payload);
        assertFalse(ignored.isActive());
    }

    @Test
    void agreedNameRoundTripsTrueAndFalse() throws Exception {
        for (boolean input : new boolean[]{true, false}) {
            String payload = "{\"isActive\":" + input + "}";
            Contract dto = mapper.readValue(payload, Contract.class);
            assertEquals(input, dto.isActive());
            String json = mapper.writeValueAsString(dto);
            JsonNode output = mapper.readTree(json);
            assertEquals(mapper.readTree(payload), output);
            assertEquals(1, output.size());
            assertFalse(output.has("active"));
            assertEquals(input, mapper.readValue(json, Contract.class).isActive());
        }
    }

    @Test
    void oldNameIsNotAnAliasInThisContract() {
        UnrecognizedPropertyException error = assertThrows(UnrecognizedPropertyException.class,
                () -> mapper.readValue("{\"active\":true}", Contract.class));
        assertEquals("active", error.getPropertyName());
    }
}
