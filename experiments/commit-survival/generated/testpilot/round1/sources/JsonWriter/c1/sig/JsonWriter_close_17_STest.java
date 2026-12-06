package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.Writer;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonWriter#close()} method.
 */
public class JsonWriter_close_17_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Writer that JsonWriter will delegate to.
        Writer mockWriter = Mockito.mock(Writer.class);

        // Act: construct the JsonWriter with the mock and invoke close().
        JsonWriter jsonWriter = new JsonWriter(mockWriter);
        jsonWriter.close();

        // Assert: verify that the underlying Writer's close() method was called exactly once.
        Mockito.verify(mockWriter, Mockito.times(1)).close();
    }
}
