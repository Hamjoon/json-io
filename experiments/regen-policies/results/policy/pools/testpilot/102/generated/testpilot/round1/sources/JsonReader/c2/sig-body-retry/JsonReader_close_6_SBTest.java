package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.Reader;
import java.io.IOException;

/**
 * Tests for {@link JsonReader#close()}.
 */
public class JsonReader_close_6_SBTest {

    @Test
    public void testClose() {
        // ----- Normal close: the underlying Reader should be closed exactly once -----
        Reader goodReader = Mockito.mock(Reader.class);
        ReadOptions goodOpts = ReadOptions.builder()
                                          .withReader(goodReader)
                                          .build();
        JsonReader goodJsonReader = new JsonReader(goodOpts);
        goodJsonReader.close();
        Mockito.verify(goodReader, Mockito.times(1)).close();

        // ----- Exceptional close: the underlying Reader throws, JsonIoException should be propagated -----
        Reader badReader = Mockito.mock(Reader.class);
        try {
            Mockito.doThrow(new IOException("simulated I/O failure")).when(badReader).close();
        } catch (Exception ignored) {
            // Mockito.doThrow never actually throws here; this catch is just defensive.
        }

        ReadOptions badOpts = ReadOptions.builder()
                                         .withReader(badReader)
                                         .build();
        JsonReader badJsonReader = new JsonReader(badOpts);
        try {
            badJsonReader.close();
            fail("Expected JsonIoException to be thrown when underlying Reader.close() fails");
        } catch (JsonIoException e) {
            // Verify the exception message and cause are as expected.
            assertThat(e.getMessage(), Matchers.containsString("Unable to close input"));
            assertThat(e.getCause(), Matchers.instanceOf(IOException.class));
            assertThat(e.getCause().getMessage(), Matchers.equalTo("simulated I/O failure"));
        }
    }
}
