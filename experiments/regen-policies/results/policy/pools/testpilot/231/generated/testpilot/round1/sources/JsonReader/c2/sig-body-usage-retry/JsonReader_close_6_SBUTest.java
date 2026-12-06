package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;

import static org.junit.Assert.fail;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonReader_close_6_SBUTest {

    /**
     * Helper that injects a mocked {@link Reader} into a {@link JsonReader}
     * instance via reflection.  The current JsonReader API no longer provides a
     * constructor that accepts a {@code Reader}, so we must set the private
     * {@code reader} field directly.
     */
    private static JsonReader wrapWithReader(Reader mockReader) throws Exception {
        JsonReader jsonReader = new JsonReader(new ReadOptions()); // use default options
        Field f = JsonReader.class.getDeclaredField("reader");
        f.setAccessible(true);
        f.set(jsonReader, mockReader);
        return jsonReader;
    }

    @Test
    public void testClose() throws Exception {
        // ---------- successful close ----------
        // Mock a Reader that closes without error
        Reader goodReader = Mockito.mock(Reader.class);
        JsonReader goodReaderWrapper = wrapWithReader(goodReader);

        // invoke close and verify the underlying Reader was closed exactly once
        goodReaderWrapper.close();
        Mockito.verify(goodReader, Mockito.times(1)).close();

        // ---------- close that throws an exception ----------
        // Mock a Reader that throws IOException on close()
        Reader badReader = Mockito.mock(Reader.class);
        Mockito.doThrow(new IOException("boom")).when(badReader).close();

        JsonReader badReaderWrapper = wrapWithReader(badReader);

        try {
            badReaderWrapper.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // Verify the exception message and cause are as expected
            assertThat(e.getMessage(), containsString("Unable to close input"));
            assertThat(e.getCause(), instanceOf(IOException.class));
            assertThat(e.getCause().getMessage(), is("boom"));
        }
    }
}
