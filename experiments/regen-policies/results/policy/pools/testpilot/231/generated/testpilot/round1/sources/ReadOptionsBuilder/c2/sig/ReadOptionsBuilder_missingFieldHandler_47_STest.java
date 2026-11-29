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
public class ReadOptionsBuilder_missingFieldHandler_47_STest {

    @Test
    public void testMissingFieldHandler() {
        // Arrange: create a mock MissingFieldHandler
        JsonReader.MissingFieldHandler mockHandler = Mockito.mock(JsonReader.MissingFieldHandler.class);

        // Act: configure the builder with the mock handler and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(mockHandler);
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions must contain the same handler instance
        assertSame("The MissingFieldHandler set on the builder should be present in the built ReadOptions",
                mockHandler, options.getMissingFieldHandler());
    }
}
