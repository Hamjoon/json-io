package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonIo;
import com.cedarsoftware.util.io.JsonIoException;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_30_SDTest {

    @Test
    public void testUnknownTypeClass() {
        // JSON that references a non‑existent class. The "@type" value is deliberately bogus.
        String json = "{\"@type\":\"com.nonexistent.Foo\",\"intValue\":42,\"stringValue\":\"hello\"}";

        // 1) Without configuring unknownTypeClass the read should fail with JsonIoException.
        try {
            JsonIo.read(json);
            fail("Expected JsonIoException because the type cannot be resolved");
        } catch (JsonIoException ignored) {
            // expected
        }

        // 2) Configure the builder to use LinkedHashMap when the type cannot be resolved.
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .unknownTypeClass(LinkedHashMap.class);

        Object result = JsonIo.read(json, builder.create());

        // Verify that the result is an instance of the fallback class.
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // The map should contain the original fields (minus the @type entry).
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertEquals("intValue should be preserved", 42, map.get("intValue"));
        assertEquals("stringValue should be preserved", "hello", map.get("stringValue"));
    }
}
