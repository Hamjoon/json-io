package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.io.IOException;
import java.io.InputStream;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_5_SBUTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // 1) Normal close – the underlying InputStream should be closed exactly once.
        // -------------------------------------------------
        InputStream goodInput = Mockito.mock(InputStream.class);
        JsonReader goodReader = new JsonReader(goodInput, new ReadOptions());

        // act
        goodReader.close();

        // assert
        Mockito.verify(goodInput, Mockito.times(1)).close();

        // -------------------------------------------------
        // 2) Exceptional close – if the underlying InputStream throws,
        //    JsonReader should wrap it in a JsonIoException.
        // -------------------------------------------------
        InputStream badInput = Mockito.mock(InputStream.class);
        IOException ioException = new IOException("boom");
        Mockito.doThrow(ioException).when(badInput).close();

        JsonReader badReader = new JsonReader(badInput, new ReadOptions());

        try {
            badReader.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // The exception message should contain the expected text.
            assertThat(e.getMessage(), containsString("Unable to close input"));
            // The cause must be the original IOException.
            assertSame(ioException, e.getCause());
        }

        // Verify that close() was indeed attempted on the bad input.
        Mockito.verify(badInput, Mockito.times(1)).close();
    }
}
