package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the {@link JsonReader#readObject(java.lang.reflect.Type)} method.
 */
public class JsonReader_readObject_2_SBDTest {

    @Test
    public void testReadObject() {
        // JSON representing a simple object with a numeric and a string field.
        String json = "{\"a\":1,\"b\":\"text\"}";

        // 1) Explicitly request a Map as the target type.
        JsonReader explicitReader = new JsonReader(json);
        Map<?, ?> explicitResult = explicitReader.readObject(Map.class);
        assertNotNull("Result should not be null when a concrete type is supplied", explicitResult);
        assertEquals("Map should contain exactly two entries", 2, explicitResult.size());

        // The numeric value is parsed as a Number (Long by default in json‑io).
        Object aValue = explicitResult.get("a");
        assertTrue("Field 'a' should be a Number", aValue instanceof Number);
        assertEquals("Numeric field 'a' should equal 1", 1L, ((Number) aValue).longValue());

        assertEquals("String field 'b' should be 'text'", "text", explicitResult.get("b"));

        // 2) Pass a null root type – JsonReader should infer the most appropriate type (a Map).
        JsonReader inferredReader = new JsonReader(json);
        Object inferredResult = inferredReader.readObject(null);
        assertNotNull("Result should not be null when root type is null", inferredResult);
        assertTrue("Inferred result should be a Map", inferredResult instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> inferredMap = (Map<String, Object>) inferredResult;
        assertEquals("Inferred map should contain exactly two entries", 2, inferredMap.size());
        assertEquals("Inferred string field 'b' should be 'text'", "text", inferredMap.get("b"));
        Object inferredA = inferredMap.get("a");
        assertTrue("Inferred numeric field 'a' should be a Number", inferredA instanceof Number);
        assertEquals("Inferred numeric field 'a' should equal 1", 1L, ((Number) inferredA).longValue());
    }
}
