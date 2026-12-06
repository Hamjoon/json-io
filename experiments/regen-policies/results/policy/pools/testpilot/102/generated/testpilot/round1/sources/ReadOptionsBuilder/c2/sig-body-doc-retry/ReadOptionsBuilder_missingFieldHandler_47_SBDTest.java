package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_missingFieldHandler_47_SBDTest {

    /** Simple POJO without a field named “b”. */
    public static class Simple {
        public int a;
    }

    @Test
    public void testMissingFieldHandler() {
        // Arrange – a JSON string that contains an unknown field “b”.
        String json = "{\"a\":10,\"b\":20}";

        // Create a mock MissingFieldHandler so we can verify its invocation.
        JsonReader.MissingFieldHandler handler = mock(JsonReader.MissingFieldHandler.class);

        // Build the ReadOptions with the mock handler.
        ReadOptions options = new ReadOptionsBuilder()
                .missingFieldHandler(handler)
                .build();

        // Act – deserialize the JSON into a Simple instance.
        // JsonReader uses the static `read` method for deserialization with options.
        Simple result = (Simple) JsonReader.read(json, options);

        // Assert – the known field is populated correctly.
        assertEquals(10, result.a);

        // Verify that the handler was called exactly once for the unknown field “b”.
        verify(handler, times(1)).handleMissingField(
                same(result),               // the target object
                eq("b"),                    // the missing field name
                any()                       // the value that could not be assigned
        );

        // No other interactions should have occurred.
        verifyNoMoreInteractions(handler);
    }
}
