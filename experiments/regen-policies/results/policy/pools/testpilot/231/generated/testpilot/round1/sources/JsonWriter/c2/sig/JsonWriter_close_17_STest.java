package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.Writer;
import static org.mockito.Mockito.*;

public class JsonWriter_close_17_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Writer that JsonWriter will wrap
        Writer mockWriter = mock(Writer.class);

        // Act: instantiate JsonWriter and close it
        JsonWriter jsonWriter = new JsonWriter(mockWriter);
        jsonWriter.close();

        // Assert: verify that the underlying Writer's close() method was invoked exactly once
        verify(mockWriter, times(1)).close();
    }
}
