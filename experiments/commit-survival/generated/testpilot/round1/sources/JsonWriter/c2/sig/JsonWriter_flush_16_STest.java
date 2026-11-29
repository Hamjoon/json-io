package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.Writer;

import static org.mockito.Mockito.*;

public class JsonWriter_flush_16_STest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: create a mock Writer and pass it to JsonWriter
        Writer mockWriter = mock(Writer.class);
        JsonWriter jsonWriter = new JsonWriter(mockWriter);

        // Act: invoke the method under test
        jsonWriter.flush();

        // Assert: verify that the underlying Writer's flush method was called exactly once
        verify(mockWriter, times(1)).flush();
    }
}
