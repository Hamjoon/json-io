package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.OutputStream;

import static org.mockito.Mockito.*;

public class JsonWriter_close_17_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock OutputStream that JsonWriter will wrap
        OutputStream mockOutputStream = mock(OutputStream.class);

        // Act: instantiate JsonWriter and close it
        JsonWriter jsonWriter = new JsonWriter(mockOutputStream);
        jsonWriter.close();

        // Assert: verify that the underlying OutputStream's close() method was invoked exactly once
        verify(mockOutputStream, times(1)).close();
    }
}
