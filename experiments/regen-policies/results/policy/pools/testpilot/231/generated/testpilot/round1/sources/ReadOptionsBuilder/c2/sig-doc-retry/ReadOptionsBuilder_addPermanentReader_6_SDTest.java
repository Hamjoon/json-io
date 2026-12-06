package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests that {@link ReadOptionsBuilder#addPermanentReader(Class, JsonReader.JsonClassReader)}
 * correctly registers a permanent custom reader that is used during JSON deserialization.
 */
public class ReadOptionsBuilder_addPermanentReader_6_SDTest {

    /** Simple POJO used only for its class name in the JSON payload. */
    public static class Dummy {
        public String foo;
    }

    @Test
    public void testAddPermanentReader() {
        // JSON that refers to the Dummy class – the actual content is irrelevant because the custom reader will be invoked.
        String json = "{\"@type\":\"" + Dummy.class.getName() + "\"}";

        // Create a mock JsonClassReader that returns a sentinel value.
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);
        Mockito.when(mockReader.read(Mockito.<Object>any(), Mockito.<Resolver>any()))
               .thenReturn("customResult");

        // Register the mock as a permanent reader for Dummy.
        ReadOptionsBuilder.addPermanentReader(Dummy.class, mockReader);
        try {
            // Perform deserialization; the mock should be called and its return value returned.
            ReadOptions options = new ReadOptionsBuilder().build(); // default options
            Object result = JsonReader.read(json, options);
            assertEquals("customResult", result);

            // Verify that the mock's read method was invoked exactly once.
            Mockito.verify(mockReader, Mockito.times(1))
                   .read(Mockito.<Object>any(), Mockito.<Resolver>any());
        } finally {
            // Clean up: remove the permanent reader to avoid affecting other tests.
            ReadOptionsBuilder.addPermanentReader(Dummy.class, null);
        }
    }
}
