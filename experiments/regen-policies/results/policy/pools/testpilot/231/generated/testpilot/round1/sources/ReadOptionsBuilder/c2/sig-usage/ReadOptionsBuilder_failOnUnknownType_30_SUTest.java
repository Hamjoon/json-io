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
        ReadOptions optsFail = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();

        try {
            JsonIo.toJava(unknownTypeJson, optsFail);
            fail("Expected JsonIoException because unknown type handling is set to fail");
        } catch (JsonIoException expected) {
            // expected path – verify the message mentions the unknown type
            assertTrue(expected.getMessage().contains("com.example.DoesNotExist"));
        }

        // 2) Builder with failOnUnknownType(false) – should deserialize to a generic Map
        ReadOptions optsIgnore = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();

        Object result = JsonIo.toJava(unknownTypeJson, optsIgnore);
        assertTrue("Result should be a Map when unknown types are ignored", result instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("The @type entry should be preserved in the map", "com.example.DoesNotExist", map.get("@type"));
        assertEquals("The value entry should be correctly deserialized", 1, ((Number) map.get("value")).intValue());
    }
}
