package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_missingFieldHandler_47_SBDTest {

    // Simple POJO used for deserialization
    public static class Simple {
        public int a;
    }

    @Test
    public void testMissingFieldHandler() {
        // JSON contains a known field "a" and an unknown field "b"
        String json = "{\"a\":1,\"b\":2}";

        // Capture data from the MissingFieldHandler invocation
        final boolean[] handlerCalled = {false};
        final Object[] capturedTarget = new Object[1];
        final String[] capturedFieldName = new String[1];
        final Object[] capturedValue = new Object[1];

        JsonReader.MissingFieldHandler handler = new JsonReader.MissingFieldHandler() {
            @Override
            public void handleMissingField(Object target, String fieldName, Object value) {
                handlerCalled[0] = true;
                capturedTarget[0] = target;
                capturedFieldName[0] = fieldName;
                capturedValue[0] = value;
            }
        };

        // Build the ReadOptions with the custom MissingFieldHandler
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(handler);

        // Perform the read
        JsonReader reader = new JsonReader(json, builder.create());
        Object result = reader.readObject();

        // Verify the deserialized object
        assertTrue("Result should be an instance of Simple", result instanceof Simple);
        Simple simple = (Simple) result;
        assertEquals("Field 'a' should be deserialized correctly", 1, simple.a);

        // Verify that the MissingFieldHandler was invoked correctly
        assertTrue("MissingFieldHandler should have been called for field 'b'", handlerCalled[0]);
        assertSame("Handler should receive the deserialized target object", simple, capturedTarget[0]);
        assertEquals("Handler should receive the missing field name 'b'", "b", capturedFieldName[0]);
        assertEquals("Handler should receive the value associated with the missing field", 2, ((Number) capturedValue[0]).intValue());
    }
}
