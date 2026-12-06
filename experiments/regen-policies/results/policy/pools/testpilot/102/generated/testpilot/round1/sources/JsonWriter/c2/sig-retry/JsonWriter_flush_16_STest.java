package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonWriter_flush_16_STest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: create a mock OutputStream and a JsonWriter that uses it
        OutputStream mockOutputStream = mock(OutputStream.class);
        JsonWriter jsonWriter = new JsonWriter(mockOutputStream);

        // Act: write a simple value and then flush
        jsonWriter.write("testValue");
        jsonWriter.flush();

        // Assert: verify that the underlying OutputStream's flush method was invoked
        verify(mockOutputStream, atLeastOnce()).flush();
    }
}
