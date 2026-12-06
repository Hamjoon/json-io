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
public class ReadOptionsBuilder_missingFieldHandler_47_SBTest {

    @Test
    public void testMissingFieldHandler() {
        // Arrange: create a builder and a mock MissingFieldHandler
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.MissingFieldHandler mockHandler = Mockito.mock(JsonReader.MissingFieldHandler.class);

        // Act: set the handler via the builder
        ReadOptionsBuilder returnedBuilder = builder.missingFieldHandler(mockHandler);

        // Assert: the builder returns itself (fluent API)
        assertSame("missingFieldHandler should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions and verify the handler was stored correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null", options);
        // Use the accessor provided by ReadOptions to retrieve the handler
        assertSame("The missingFieldHandler should be the one supplied to the builder",
                mockHandler, options.getMissingFieldHandler());
    }
}
