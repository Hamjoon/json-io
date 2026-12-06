package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#missingFieldHandler(JsonReader.MissingFieldHandler)}.
 */
public class ReadOptionsBuilder_missingFieldHandler_47_STest {

    @Test
    public void testMissingFieldHandler() {
        // Arrange: create a mock MissingFieldHandler
        MissingFieldHandler mockHandler = Mockito.mock(MissingFieldHandler.class);

        // Act: set the handler on the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.missingFieldHandler(mockHandler);
        ReadOptions options = builder.build();

        // Assert: the built options contain the same handler instance
        assertSame("The MissingFieldHandler set on the builder should be present in the built ReadOptions",
                mockHandler, options.missingFieldHandler);
    }
}
