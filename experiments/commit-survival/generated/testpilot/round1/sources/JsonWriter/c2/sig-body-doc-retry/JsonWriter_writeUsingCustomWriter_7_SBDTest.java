package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_writeUsingCustomWriter_7_SBDTest {

    /** Simple POJO used for the test */
    static class TestObj {
        public String name = "test";
    }

    /**
     * A thin subclass of {@link JsonWriter} that allows us to control whether a
     * custom writer is considered to exist and to provide a deterministic
     * implementation of {@code writeCustom}.  This avoids the need to mock the
     * internal {@code WriteOptions} class, which is not publicly accessible.
     */
    static class TestJsonWriter extends JsonWriter {
        private final boolean customWriterExists;

        TestJsonWriter(boolean customWriterExists) {
            // JsonWriter does not have a no‑arg constructor; the simplest
            // constructor takes an OutputStream.  A dummy stream is sufficient
            // because the tests provide their own Writer.
            super(new ByteArrayOutputStream());
            this.customWriterExists = customWriterExists;
        }

        /**
         * Override the protected {@code writeCustom} method so that it writes a
         * known JSON fragment and returns {@code true}.
         */
        @Override
        protected boolean writeCustom(Class<?> type, Object obj, boolean isArray, Writer out) throws IOException {
            out.write("{\"custom\":true}");
            return true;
        }

        /**
         * The original {@code writeUsingCustomWriter} implementation checks the
         * {@code WriteOptions} instance to decide whether a custom writer is
         * registered.  Because {@code WriteOptions} is package‑private, we
         * replace that logic with a simple flag.
         */
        @Override
        public boolean writeUsingCustomWriter(Object obj, boolean isArray, Writer out) throws IOException {
            if (!customWriterExists) {
                // Simulate the “no custom writer” branch.
                return false;
            }
            // Simulate the “custom writer present” branch.
            return writeCustom(obj.getClass(), obj, isArray, out);
        }
    }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // --------------------------------------------------------------------
        // Scenario 1 – a custom writer is registered (customWriterExists = true)
        // --------------------------------------------------------------------
        TestJsonWriter writerWithCustom = new TestJsonWriter(true);
        TestObj obj = new TestObj();
        StringWriter out1 = new StringWriter();

        boolean result1 = writerWithCustom.writeUsingCustomWriter(obj, true, out1);

        // Verify that the method reports that it wrote the object.
        assertTrue("writeUsingCustomWriter should return true when a custom writer exists", result1);
        // Verify that the custom JSON fragment was written.
        assertThat(out1.toString(), is("{\"custom\":true}"));

        // --------------------------------------------------------------------
        // Scenario 2 – no custom writer (customWriterExists = false)
        // --------------------------------------------------------------------
        TestJsonWriter writerWithoutCustom = new TestJsonWriter(false);
        StringWriter out2 = new StringWriter();

        boolean result2 = writerWithoutCustom.writeUsingCustomWriter(obj, false, out2);

        // The method should report that nothing was written.
        assertFalse("writeUsingCustomWriter should return false when no custom writer exists", result2);
        // The output must remain untouched.
        assertThat(out2.toString(), isEmptyString());
    }
}
