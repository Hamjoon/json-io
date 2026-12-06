package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonIoException;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_SUTest {

    @Test
    public void testFailOnUnknownType() {
        // JSON that references a type that does not exist on the classpath
        String unknownTypeJson = "{\"@type\":\"com.example.DoesNotExist\",\"value\":1}";

        // 1) Builder with failOnUnknownType(true) – should throw JsonIoException
        // The fail‑on‑unknown‑type flag only takes effect when type safety is enabled.
        ReadOptions optsFail = new ReadOptionsBuilder()
                .typeSafety(true)          // ensure type‑safety checking is active
                .failOnUnknownType(true)   // request failure on unknown types
                .build();

        try {
            JsonIo.toJava(unknownTypeJson, optsFail);
            fail("Expected JsonIoException because unknown type handling is set to fail");
        } catch (JsonIoException expected) {
            // expected path – verify the message mentions the unknown type
            assertTrue("Exception message should contain the unknown type name",
                    expected.getMessage().contains("com.example.DoesNotExist"));
        }

        // 2) Builder with failOnUnknownType(false) – should deserialize to a generic Map
        // When we do not fail on unknown types we can keep type safety disabled
        // (or leave it enabled – the flag itself tells the parser to ignore the unknown type).
        ReadOptions optsIgnore = new ReadOptionsBuilder()
                .failOnUnknownType(false)   // do not fail, just treat as generic data
                .build();

        Object result = JsonIo.toJava(unknownTypeJson, optsIgnore);
        assertTrue("Result should be a Map when unknown types are ignored", result instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("The @type entry should be preserved in the map",
                "com.example.DoesNotExist", map.get("@type"));
        assertEquals("The value entry should be correctly deserialized",
                1, ((Number) map.get("value")).intValue());
    }
}
