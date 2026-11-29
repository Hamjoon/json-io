package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonReader#close()} method.
 *
 * The original test used a constructor that no longer exists in the current
 * version of {@code JsonReader}.  The library now provides only
 * {@code JsonReader(ReadOptions)} and {@code JsonReader(Resolver)} constructors.
 * To keep the test focused on the {@code close()} behaviour we instantiate the
 * class via the {@code Resolver} constructor (passing {@code null}) and then
 * inject a mocked {@link Reader} into the private {@code in} field using reflection.
 */
public class JsonReader_close_6_SBUTest {

    /**
     * Utility that sets a private field on an object via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the value to set
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + fieldName + "' via reflection", e);
        }
    }

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // 1) Normal close – the underlying Reader should be closed exactly once.
        // -------------------------------------------------
        Reader normalReader = Mockito.mock(Reader.class);
        // JsonReader no longer has a (Reader) constructor; use the Resolver constructor
        JsonReader normalReaderWrapper = new JsonReader((Resolver) null);
        // inject the mocked Reader into the private 'in' field
        setPrivateField(normalReaderWrapper, "in", normalReader);
        // invoke close()
        normalReaderWrapper.close();
        // verify the mock was closed exactly once
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // -------------------------------------------------
        // 2) Exceptional close – when the underlying Reader throws,
        //    JsonReader must wrap the exception in a JsonIoException.
        // -------------------------------------------------
        Reader badReader = Mockito.mock(Reader.class);
        Mockito.doThrow(new IOException("boom")).when(badReader).close();

        JsonReader badReaderWrapper = new JsonReader((Resolver) null);
        setPrivateField(badReaderWrapper, "in", badReader);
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
