package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonReader_close_5_SBUTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // 1. Normal close – verify that the underlying InputStream is closed exactly once
        // -------------------------------------------------
        InputStream mockInput = Mockito.mock(InputStream.class);
        // JsonReader has a public constructor that accepts an InputStream
        JsonReader reader = new JsonReader(mockInput);

        // invoke close()
        reader.close();

        // verify close() was called on the mock exactly once
        Mockito.verify(mockInput, Mockito.times(1)).close();

        // -------------------------------------------------
        // 2. Exceptional close – when the underlying stream throws,
        //    JsonReader should wrap it in a JsonIoException
        // -------------------------------------------------
        InputStream badInput = Mockito.mock(InputStream.class);
        Mockito.doThrow(new IOException("boom")).when(badInput).close();

        JsonReader badReader = new JsonReader(badInput);

        try {
            badReader.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // the cause should be the original IOException
            assertThat(e.getCause(), instanceOf(IOException.class));
            assertThat(e.getCause().getMessage(), is("boom"));
        }

        // verify that close() was attempted on the bad mock exactly once
        Mockito.verify(badInput, Mockito.times(1)).close();
    }
}
