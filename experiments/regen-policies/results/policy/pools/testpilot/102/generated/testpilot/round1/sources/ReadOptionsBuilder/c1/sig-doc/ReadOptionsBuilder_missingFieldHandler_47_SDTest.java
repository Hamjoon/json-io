package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#missingFieldHandler(JsonReader.MissingFieldHandler)}.
 */
public class ReadOptionsBuilder_missingFieldHandler_47_SDTest {

    @Test
    public void testMissingFieldHandler() {
        // Simple class with no fields – any JSON field will be "missing"
        class EmptyClass {}

        // JSON that contains a field ("foo") that does not exist on EmptyClass.
        // The @type entry tells JsonReader which class to instantiate.
        String json = "{\"@type\":\"" + EmptyClass.class.getName() + "\",\"foo\":\"bar\"}";

        // Create a mock MissingFieldHandler so we can verify that it is invoked.
        JsonReader.MissingFieldHandler handler = Mockito.mock(JsonReader.MissingFieldHandler.class);

        // Build ReadOptions with the mock handler attached.
        ReadOptions options = new ReadOptionsBuilder()
                .missingFieldHandler(handler)
                .build();

        // Perform the read operation.
        Object result = JsonReader.read(json, options);

        // Verify that the result is an instance of the expected class.
        assertTrue("Result should be an instance of EmptyClass", result instanceof EmptyClass);

        // Verify that the handler was called exactly once with the expected arguments.
        Mockito.verify(handler, Mockito.times(1))
                .handleMissingField(Mockito.eq(result), Mockito.eq("foo"), Mockito.eq("bar"));
    }
}
