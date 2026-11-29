package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.Writer;
import java.io.IOException;
import static org.mockito.Mockito.*;

public class JsonWriter_close_17_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock Writer and a JsonWriter that wraps it
        Writer mockWriter = mock(Writer.class);
        JsonWriter jsonWriter = new JsonWriter(mockWriter);

        // Act: close the JsonWriter
        jsonWriter.close();

        // Assert: the underlying Writer should have been flushed and closed exactly once
        verify(mockWriter, times(1)).flush();
        verify(mockWriter, times(1)).close();
        verifyNoMoreInteractions(mockWriter);
    }
}
