package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_flush_16_SBTest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: create a mock OutputStream and a JsonWriter that uses it
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        JsonWriter jsonWriter = new JsonWriter(mockOut);

        // Act: invoke flush – the underlying OutputStream should be flushed
        jsonWriter.flush();

        // Assert: verify that OutputStream.flush() was called exactly once
        Mockito.verify(mockOut, Mockito.times(1)).flush();

        // Now set the private 'out' field to null to simulate a writer that was never set
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(jsonWriter, null);

        // Act & Assert: calling flush again must not throw any exception
        try {
            jsonWriter.flush();
        } catch (Exception e) {
            fail("flush() should swallow exceptions when 'out' is null, but threw: " + e);
        }

        // No additional interactions with the mock should have occurred
        Mockito.verifyNoMoreInteractions(mockOut);
    }
}
