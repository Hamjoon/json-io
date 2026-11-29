package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_missingFieldHandler_47_SBDTest {

    /** Simple POJO without a field named "b". */
    public static class Simple {
        public int a;
    }

    @Test
    public void testMissingFieldHandler() {
        // JSON contains a field ("b") that does not exist on Simple
        String json = "{\"a\":1,\"b\":2}";

        // Create a mock MissingFieldHandler to capture the callback
        JsonReader.MissingFieldHandler handler = mock(JsonReader.MissingFieldHandler.class);

        // Build ReadOptions with the mock handler
        ReadOptions options = new ReadOptionsBuilder()
                .missingFieldHandler(handler)
                .build();

        // Perform deserialization
        Simple result = (Simple) JsonReader.jsonToJava(json, options);

        // Verify the object was populated for the known field
        assertEquals(1, result.a);

        // Capture the arguments passed to the handler
        ArgumentCaptor<Object> targetCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<String> nameCaptor   = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valueCaptor  = ArgumentCaptor.forClass(Object.class);

        // The handler should be invoked exactly once for the missing field "b"
        verify(handler, times(1))
                .handleMissingField(targetCaptor.capture(),
                                    nameCaptor.capture(),
                                    valueCaptor.capture());

        // The target object supplied to the handler must be the deserialized instance
        assertSame(result, targetCaptor.getValue());

        // The missing field name must be "b"
        assertEquals("b", nameCaptor.getValue());

        // The value supplied should be the JSON value 2 (as a Number)
        Object capturedValue = valueCaptor.getValue();
        assertTrue("Missing field value should be a Number", capturedValue instanceof Number);
        assertEquals(2, ((Number) capturedValue).intValue());
    }
}
