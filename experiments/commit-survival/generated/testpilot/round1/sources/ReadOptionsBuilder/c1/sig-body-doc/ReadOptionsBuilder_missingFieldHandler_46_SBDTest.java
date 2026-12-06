package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_missingFieldHandler_46_SBDTest {

    // Simple POJO with a single field
    public static class Simple {
        public int a;
    }

    @Test
    public void testMissingFieldHandler() {
        // JSON contains a known field "a" and an unknown field "b"
        String json = "{\"a\":10,\"b\":20}";

        // Create a mock MissingFieldHandler
        MissingFieldHandler handler = mock(MissingFieldHandler.class);

        // Build ReadOptions with the mock handler
        ReadOptions options = new ReadOptionsBuilder()
                .missingFieldHandler(handler)
                .build();

        // Perform deserialization
        Simple result = JsonReader.read(json, Simple.class, options);

        // Verify that the known field was populated correctly
        assertEquals(10, result.a);

        // Verify that the handler was invoked for the missing field "b"
        // The target object passed to the handler should be the deserialized instance
        verify(handler, times(1)).handleMissingField(eq(result), eq("b"), any());

        // Ensure no other interactions with the handler
        verifyNoMoreInteractions(handler);
    }
}
