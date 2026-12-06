package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.Writer;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonWriter_close_17_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock Writer and a JsonWriter that wraps it
        Writer mockWriter = mock(Writer.class);
        JsonWriter jsonWriter = new JsonWriter(mockWriter);

        // Act: close the JsonWriter once
        jsonWriter.close();

        // Assert: the underlying Writer's close() method should have been invoked exactly once
        verify(mockWriter, times(1)).close();

        // Act: close the JsonWriter a second time (should be safe and idempotent)
        jsonWriter.close();

        // Assert: the underlying Writer's close() method should now have been invoked twice total
        verify(mockWriter, times(2)).close();
    }
}
