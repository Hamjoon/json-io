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
        // Arrange: create a mock MissingFieldHandler
        JsonReader.MissingFieldHandler mockHandler = Mockito.mock(JsonReader.MissingFieldHandler.class);

        // Act: set the handler via the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.missingFieldHandler(mockHandler).build();

        // Assert: the options contain the exact handler we supplied
        assertSame(
                "The missingFieldHandler should be the one supplied to the builder",
                mockHandler,
                options.getMissingFieldHandler()
        );
    }
}
