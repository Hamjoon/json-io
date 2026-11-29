package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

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
        // JsonReader has no public constructor that takes an InputStream in the public API,
        // so we instantiate it via reflection and inject the mock.
        Constructor<JsonReader> ctor = JsonReader.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonReader reader = ctor.newInstance();

        Field inputField = JsonReader.class.getDeclaredField("input");
        inputField.setAccessible(true);
        inputField.set(reader, mockInput);

        // invoke close()
        reader.close();

        // verify close() was called on the mock
        Mockito.verify(mockInput, Mockito.times(1)).close();

        // -------------------------------------------------
        // 2. Exceptional close – when the underlying stream throws,
        //    JsonReader should wrap it in a JsonIoException
        // -------------------------------------------------
        InputStream badInput = Mockito.mock(InputStream.class);
        Mockito.doThrow(new IOException("boom")).when(badInput).close();

        // inject the bad mock
        inputField.set(reader, badInput);

        try {
            reader.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // the cause should be the original IOException
            assertThat(e.getCause(), instanceOf(IOException.class));
            assertThat(e.getCause().getMessage(), is("boom"));
        }

        // verify that close() was attempted on the bad mock
        Mockito.verify(badInput, Mockito.times(1)).close();
    }
}
