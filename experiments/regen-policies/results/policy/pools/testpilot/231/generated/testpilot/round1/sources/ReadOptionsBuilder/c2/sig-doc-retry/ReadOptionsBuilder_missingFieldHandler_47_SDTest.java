package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class ReadOptionsBuilder_missingFieldHandler_47_SDTest {

    /** Simple POJO with no fields – any JSON property will be “missing”. */
    public static class EmptyClass {
        // intentionally empty
    }

    @Test
    public void testMissingFieldHandler() {
        // JSON containing a field that does not exist on EmptyClass
        String json = "{\"extra\":\"value\"}";

        // Create a Mockito mock for the MissingFieldHandler interface
        JsonReader.MissingFieldHandler handler = mock(JsonReader.MissingFieldHandler.class);

        // Build ReadOptions that uses the mock handler
        ReadOptions options = new ReadOptionsBuilder()
                .missingFieldHandler(handler)
                .build();

        // Perform deserialization (the current JsonReader API uses `read` for this operation)
        Object result = JsonReader.read(json, options);

        // Verify that the deserialized object is of the expected type
        assertTrue("Result should be an instance of EmptyClass", result instanceof EmptyClass);

        // Verify that the handler was invoked exactly once with the expected arguments
        verify(handler, times(1))
                .handleMissingField(eq(result), eq("extra"), eq((Object) "value"));
    }
}
