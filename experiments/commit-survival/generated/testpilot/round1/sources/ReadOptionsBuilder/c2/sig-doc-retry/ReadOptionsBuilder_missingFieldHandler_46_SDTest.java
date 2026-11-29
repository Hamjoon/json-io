package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

/**
 * Tests that {@link ReadOptionsBuilder#missingFieldHandler(JsonReader.MissingFieldHandler)} correctly
 * stores the supplied handler so that it can be retrieved from the built {@link ReadOptions}.
 */
public class ReadOptionsBuilder_missingFieldHandler_46_SDTest {

    @Test
    public void testMissingFieldHandler() throws Exception {
        // Arrange – a flag that will be set when the handler is invoked
        AtomicBoolean invoked = new AtomicBoolean(false);

        // Create a simple MissingFieldHandler implementation
        JsonReader.MissingFieldHandler handler = (target, fieldName, value) -> {
            // Verify that the parameters are what we expect for the test
            assertNotNull("target must not be null", target);
            assertEquals("fieldName must match", "missingField", fieldName);
            assertEquals("value must match", 123, value);
            invoked.set(true);
        };

        // Act – configure the builder with the handler and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.missingFieldHandler(handler);
        ReadOptions options = builder.build();

        // Use reflection to obtain the private handler stored inside ReadOptions
        Field f = ReadOptions.class.getDeclaredField("missingFieldHandler");
        f.setAccessible(true);
        JsonReader.MissingFieldHandler storedHandler = (JsonReader.MissingFieldHandler) f.get(options);

        // Assert – the stored handler is the same instance we supplied
        assertSame("The stored handler should be the same instance supplied to the builder",
                handler, storedHandler);

        // Invoke the stored handler to ensure it behaves as expected.
        // Cast the third argument to Object to match the method signature exactly.
        storedHandler.handleMissingField(new Object(), "missingField", (Object) 123);

        // Verify that the handler was indeed called
        assertTrue("The MissingFieldHandler should have been invoked", invoked.get());
    }
}
