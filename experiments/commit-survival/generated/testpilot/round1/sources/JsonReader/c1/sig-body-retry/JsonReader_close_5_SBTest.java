package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonReader_close_5_SBTest {

    @Test
    public void testClose() throws Exception {
        // ---------- scenario 1: normal close ----------
        InputStream mockInput = Mockito.mock(InputStream.class);
        // use a constructor that creates a functional JsonReader instance
        JsonReader reader = new JsonReader(new ByteArrayInputStream(new byte[0]), ReadOptions.DEFAULT);
        // replace the real InputStream with our mock
        Field inputField = JsonReader.class.getDeclaredField("input");
        inputField.setAccessible(true);
        inputField.set(reader, mockInput);

        // invoke close and verify underlying stream is closed
        reader.close();
        Mockito.verify(mockInput, Mockito.times(1)).close();

        // ---------- scenario 2: input is null ----------
        JsonReader nullReader = new JsonReader(new ByteArrayInputStream(new byte[0]), ReadOptions.DEFAULT);
        inputField.set(nullReader, null); // explicitly set to null
        // should not throw any exception
        nullReader.close();

        // ---------- scenario 3: underlying close throws exception ----------
        InputStream badInput = Mockito.mock(InputStream.class);
        Mockito.doThrow(new IOException("boom")).when(badInput).close();

        JsonReader badReader = new JsonReader(new ByteArrayInputStream(new byte[0]), ReadOptions.DEFAULT);
        inputField.set(badReader, badInput);

        try {
            badReader.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // verify that the cause is the original IOException
            assertThat(e.getCause(), instanceOf(IOException.class));
            assertThat(e.getCause().getMessage(), is("boom"));
        }
    }
}
