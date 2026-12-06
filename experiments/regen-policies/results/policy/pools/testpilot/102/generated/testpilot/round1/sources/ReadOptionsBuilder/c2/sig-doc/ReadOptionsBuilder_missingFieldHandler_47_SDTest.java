package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_missingFieldHandler_47_SDTest {

    @Test
    public void testMissingFieldHandler() {
        // Create a mock MissingFieldHandler
        JsonReader.MissingFieldHandler mockHandler = mock(JsonReader.MissingFieldHandler.class);

        // Build the ReadOptions with the mock handler
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.missingFieldHandler(mockHandler);
        ReadOptions options = builder.build();

        // Verify that the handler stored in the built options is the same instance we supplied
        assertSame("The MissingFieldHandler should be stored unchanged in ReadOptions",
                mockHandler, options.getMissingFieldHandler());
    }
}
