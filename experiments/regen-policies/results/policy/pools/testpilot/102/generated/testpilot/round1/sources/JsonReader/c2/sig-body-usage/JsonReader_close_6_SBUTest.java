package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Reader;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_6_SBUTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // 1) Normal close – the underlying Reader should be closed exactly once.
        // -------------------------------------------------
        Reader normalReader = Mockito.mock(Reader.class);
        JsonReader normalReaderWrapper = new JsonReader(normalReader);
        normalReaderWrapper.close();
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // -------------------------------------------------
        // 2) Exceptional close – when the underlying Reader throws,
        //    JsonReader must wrap the exception in a JsonIoException.
        // -------------------------------------------------
        Reader badReader = Mockito.mock(Reader.class);
        Mockito.doThrow(new IOException("boom")).when(badReader).close();

        JsonReader badReaderWrapper = new JsonReader(badReader);
        try {
            badReaderWrapper.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // Verify the message and the cause type.
            assertEquals("Unable to close input", e.getMessage());
            assertThat(e.getCause(), instanceOf(IOException.class));
        }

        // Verify that close() was indeed attempted on the badReader.
        Mockito.verify(badReader, Mockito.times(1)).close();
    }
}
