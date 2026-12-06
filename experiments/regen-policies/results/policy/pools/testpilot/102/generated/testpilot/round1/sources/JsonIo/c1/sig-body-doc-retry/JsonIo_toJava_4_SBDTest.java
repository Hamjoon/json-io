package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBDTest {

    /**
     * Tests {@link JsonIo#toJava(InputStream, ReadOptions)} by:
     * <ul>
     *   <li>Parsing a simple JSON object into a {@code Map}</li>
     *   <li>Verifying that the input stream is closed after the call (default behaviour)</li>
     *   <li>Ensuring that a {@code null} InputStream results in an {@code IllegalArgumentException}</li>
     * </ul>
     */
    @Test
    public void testToJava() throws IOException {
        // 1. Normal parsing test
        String json = "{\"a\":1,\"b\":\"text\"}";
        try (ByteArrayInputStream bis = new ByteArrayInputStream(json.getBytes())) {
            Map<?, ?> result = JsonIo.toJava(bis, null).asClass(Map.class);
            assertNotNull("Resulting map should not be null", result);
            assertEquals("Map should contain two entries", 2, result.size());
            assertEquals("Value for key 'a' should be 1", 1, ((Number) result.get("a")).intValue());
            assertEquals("Value for key 'b' should be 'text'", "text", result.get("b"));
        }

        // 2. Verify that the stream is closed by default
        class TrackCloseInputStream extends InputStream {
            private final InputStream delegate;
            boolean closed = false;

            TrackCloseInputStream(InputStream delegate) {
                this.delegate = delegate;
            }

            @Override
            public int read() throws IOException {
                return delegate.read();
            }

            @Override
            public void close() throws IOException {
                closed = true;
                delegate.close();
            }
        }

        String json2 = "{\"x\":42}";
        TrackCloseInputStream tracking = new TrackCloseInputStream(
                new ByteArrayInputStream(json2.getBytes()));
        // The method should close the stream after reading
        Map<?, ?> map = JsonIo.toJava(tracking, null).asClass(Map.class);
        assertTrue("InputStream should have been closed after toJava", tracking.closed);
        assertEquals(42, ((Number) map.get("x")).intValue());

        // 3. Null InputStream should throw IllegalArgumentException
        try {
            JsonIo.toJava((InputStream) null, null);
            fail("Expected IllegalArgumentException when InputStream is null");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
