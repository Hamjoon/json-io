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
public class ReadOptionsBuilder_missingFieldHandler_46_SBTest {

    @Test
    public void testMissingFieldHandler() {
        // Arrange: create a mock MissingFieldHandler
        JsonReader.MissingFieldHandler mockHandler = Mockito.mock(JsonReader.MissingFieldHandler.class);

        // Act: set the handler on the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.missingFieldHandler(mockHandler).build();

        // Assert: the options contain the same handler instance that was supplied
        assertSame(
                "The MissingFieldHandler set on the builder should be present in the built ReadOptions",
                mockHandler,
                options.getMissingFieldHandler()
        );
    }
}
