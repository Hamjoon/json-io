package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.Writer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonWriter_flush_16_STest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: create a mock Writer and a JsonWriter that uses it
        Writer mockWriter = mock(Writer.class);
        JsonWriter jsonWriter = new JsonWriter(mockWriter);

        // Act: write a simple value and then flush
        jsonWriter.write("testValue");
        jsonWriter.flush();

        // Assert: verify that the underlying Writer's flush method was invoked
        verify(mockWriter, atLeastOnce()).flush();
    }
}
