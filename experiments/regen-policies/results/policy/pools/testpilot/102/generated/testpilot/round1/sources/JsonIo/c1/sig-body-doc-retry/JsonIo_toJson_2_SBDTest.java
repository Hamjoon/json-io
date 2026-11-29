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

public class JsonIo_toJson_2_SBDTest {

    /**
     * Tests JsonIo.toJson(OutputStream, Object, WriteOptions) for correct JSON output,
     * default stream‑closing behaviour, and the ability to keep the stream open when
     * {@code closeStream(false)} is specified.
     */
    @Test
    public void testToJson() throws Exception {
        // ---- 1. Prepare a simple source object ----
        Map<String, String> source = Collections.singletonMap("key", "value");

        // ---- 2. Verify JSON written to a normal ByteArrayOutputStream (default options) ----
        ByteArrayOutputStream baosDefault = new ByteArrayOutputStream();
        JsonIo.toJson(baosDefault, source, null);               // null → default WriteOptions (closeStream = true)

        // Expected JSON string – using the same library to avoid hard‑coding formatting differences
        String expectedJson = JsonIo.toJson(source, null);      // use the overload that accepts WriteOptions
        String actualJson = baosDefault.toString("UTF-8");
        assertEquals("JSON written to OutputStream must match JsonIo.toJson(source)", expectedJson, actualJson);

        // ---- 3. Verify that the default behaviour closes the stream ----
        TestOutputStream tosClosed = new TestOutputStream();
        JsonIo.toJson(tosClosed, source, null);                 // default options → closeStream = true
        assertTrue("Stream should be closed when default WriteOptions are used", tosClosed.isClosed());

        // Attempting to write after close must fail – this confirms the stream was really closed
        try {
            tosClosed.write(0);
            fail("Expected IOException after writing to a closed stream");
        } catch (IOException ignored) {
            // expected
        }

        // ---- 4. Verify that setting closeStream(false) keeps the stream open ----
        TestOutputStream tosOpen = new TestOutputStream();
        WriteOptions opts = new WriteOptionsBuilder().closeStream(false).build();
        JsonIo.toJson(tosOpen, source, opts);
        assertFalse("Stream should remain open when closeStream(false) is set", tosOpen.isClosed());

        // We can still write to the stream after JsonIo has written the JSON
        tosOpen.write('x');   // arbitrary extra byte – should not throw
        // Ensure the JSON we wrote is still present
        String combined = tosOpen.getCapturedString();
        assertThat("Combined output must contain the JSON representation",
                combined, org.hamcrest.Matchers.containsString("\"key\":\"value\""));
    }

    /**
     * Simple OutputStream that records written bytes and whether {@code close()} was called.
     */
    private static class TestOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            if (closed) {
                throw new IOException("Stream already closed");
            }
            delegate.write(b);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            // Do not close the delegate to keep the captured bytes accessible
        }

        boolean isClosed() {
            return closed;
        }

        String getCapturedString() {
            return delegate.toString();
        }
    }
}
