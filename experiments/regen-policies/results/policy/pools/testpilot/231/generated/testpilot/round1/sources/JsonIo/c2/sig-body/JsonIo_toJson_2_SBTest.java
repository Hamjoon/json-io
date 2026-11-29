package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBTest {

    // Helper OutputStream that records written bytes and whether close() was called.
    private static class TrackingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        String getContent() {
            return delegate.toString();
        }

        boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testToJson() {
        // -----------------------------------------------------------------
        // 1. Verify that a null OutputStream results in an exception.
        // -----------------------------------------------------------------
        Map<String, Integer> sample = Collections.singletonMap("a", 1);
        try {
            JsonIo.toJson(null, sample, null);
            fail("Expected an exception when OutputStream is null");
        } catch (Exception e) {
            // JsonIo uses Convention.throwIfNull which throws IllegalArgumentException
            // (or NullPointerException in some versions). Accept either.
            assertTrue(e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }

        // -----------------------------------------------------------------
        // 2. Normal operation with closeStream = true.
        // -----------------------------------------------------------------
        TrackingOutputStream outCloseTrue = new TrackingOutputStream();
        WriteOptions optsCloseTrue = WriteOptionsBuilder.builder()
                .closeStream(true)
                .build();

        JsonIo.toJson(outCloseTrue, sample, optsCloseTrue);

        // Expected compact JSON representation.
        assertEquals("{\"a\":1}", outCloseTrue.getContent());
        assertTrue("Stream should be closed when closeStream=true", outCloseTrue.isClosed());

        // -----------------------------------------------------------------
        // 3. Normal operation with closeStream = false.
        // -----------------------------------------------------------------
        TrackingOutputStream outCloseFalse = new TrackingOutputStream();
        WriteOptions optsCloseFalse = WriteOptionsBuilder.builder()
                .closeStream(false)
                .build();

        JsonIo.toJson(outCloseFalse, sample, optsCloseFalse);

        assertEquals("{\"a\":1}", outCloseFalse.getContent());
        assertFalse("Stream should remain open when closeStream=false", outCloseFalse.isClosed());

        // -----------------------------------------------------------------
        // 4. Verify that passing null WriteOptions uses the default (which does
        //    not close the stream). This also confirms that the method works
        //    when writeOptions is null.
        // -----------------------------------------------------------------
        TrackingOutputStream outDefault = new TrackingOutputStream();
        JsonIo.toJson(outDefault, sample, null);
        assertEquals("{\"a\":1}", outDefault.getContent());
        // The default WriteOptions in Json-io does not close the stream.
        assertFalse("Default WriteOptions should not close the stream", outDefault.isClosed());
    }
}
