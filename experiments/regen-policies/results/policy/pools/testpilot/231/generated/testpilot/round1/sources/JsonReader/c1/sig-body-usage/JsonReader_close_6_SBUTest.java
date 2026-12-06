package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;

import static org.junit.Assert.fail;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_6_SBUTest {

    @Test
    public void testClose() throws Exception {
        // ---------- SUCCESS CASE ----------
        // Mock a Reader and verify that close() is delegated to it.
        Reader goodReader = Mockito.mock(Reader.class);
        JsonReader readerSuccess = instantiateJsonReaderWithMock(goodReader);

        // invoke close()
        readerSuccess.close();

        // verify that the underlying Reader's close() was called exactly once
        Mockito.verify(goodReader, Mockito.times(1)).close();

        // ---------- EXCEPTION CASE ----------
        // Mock a Reader that throws IOException on close()
        Reader badReader = Mockito.mock(Reader.class);
        Mockito.doThrow(new IOException("boom")).when(badReader).close();

        JsonReader readerFailure = instantiateJsonReaderWithMock(badReader);

        try {
            readerFailure.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // Verify the exception message and cause
            assertThat(e.getMessage(), containsString("Unable to close input"));
            assertThat(e.getCause(), instanceOf(IOException.class));
            assertThat(e.getCause().getMessage(), is("boom"));
        }
    }

    /**
     * Helper that creates a JsonReader instance and injects the supplied mock {@link Reader}
     * into its private {@code input} field via reflection.
     *
     * @param mockReader the mocked Reader to be used as the underlying input
     * @return a JsonReader whose {@code input} field points to {@code mockReader}
     * @throws Exception if reflection fails
     */
    private JsonReader instantiateJsonReaderWithMock(Reader mockReader) throws Exception {
        // JsonReader does not expose a public constructor that accepts a Reader in all versions,
        // so we create an instance using the default constructor (if available) and then
        // inject the mock via reflection.
        JsonReader jsonReader;
        try {
            jsonReader = JsonReader.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException nsme) {
            // Fallback: use a constructor that takes a Reader (most common signature)
            jsonReader = JsonReader.class.getDeclaredConstructor(Reader.class).newInstance(mockReader);
            // In this path the mock is already set; return early.
            return jsonReader;
        }

        // Locate the private field that holds the underlying input (named "input")
        Field inputField = JsonReader.class.getDeclaredField("input");
        inputField.setAccessible(true);
        inputField.set(jsonReader, mockReader);
        return jsonReader;
    }
}
