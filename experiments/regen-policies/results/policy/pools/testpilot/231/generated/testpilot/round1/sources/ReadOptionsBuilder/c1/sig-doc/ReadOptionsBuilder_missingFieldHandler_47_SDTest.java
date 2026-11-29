package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code missingFieldHandler(JsonReader.MissingFieldHandler)} method of {@link ReadOptionsBuilder}.
 */
public class ReadOptionsBuilder_missingFieldHandler_47_SDTest {

    @Test
    public void testMissingFieldHandler() {
        // Arrange: create a builder and a mock MissingFieldHandler
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.MissingFieldHandler mockHandler = Mockito.mock(JsonReader.MissingFieldHandler.class);

        // Act: set the handler via the builder
        ReadOptionsBuilder returnedBuilder = builder.missingFieldHandler(mockHandler);

        // Assert: the builder returns itself for chaining
        assertSame("missingFieldHandler should return the same builder instance for chaining", builder, returnedBuilder);

        // Build the ReadOptions and verify the handler was stored correctly
        ReadOptions options = builder.build();

        // The options should expose the same handler instance that we supplied
        assertSame("The MissingFieldHandler stored in ReadOptions must be the one supplied to the builder",
                mockHandler, options.getMissingFieldHandler());
    }
}
