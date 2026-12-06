package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_missingFieldHandler_46_STest {

    // Simple POJO used for deserialization
    public static class TestBean {
        public int a;
    }

    @Test
    public void testMissingFieldHandler() {
        // JSON contains a known field "a" and an unknown field "b"
        String json = "{\"a\":1,\"b\":2}";

        // Capture the name of the missing field that the handler sees
        AtomicReference<String> missingFieldName = new AtomicReference<>();

        // Define a MissingFieldHandler that records the missing field name.
        // The handler's method returns void, so we do not return a value.
        JsonReader.MissingFieldHandler handler = (targetClass, fieldName, jsonValue) -> {
            missingFieldName.set(fieldName);
            // No return value – the handler simply records the missing field.
        };

        // Build ReadOptions with the custom MissingFieldHandler
        ReadOptions options = new ReadOptionsBuilder()
                .missingFieldHandler(handler)
                .build();

        // Perform deserialization using an instance of JsonReader (compatible with all library versions)
        JsonReader reader = new JsonReader(options);
        TestBean bean = reader.read(json, TestBean.class);

        // Verify that the known field was populated correctly
        assertEquals("Field 'a' should be deserialized", 1, bean.a);

        // Verify that the missing‑field handler was invoked for the unknown field "b"
        assertEquals("Missing field handler should be called with field name 'b'",
                "b", missingFieldName.get());
    }
}
