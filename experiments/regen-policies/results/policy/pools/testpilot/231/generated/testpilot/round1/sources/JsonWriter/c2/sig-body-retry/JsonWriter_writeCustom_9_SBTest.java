package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SBTest {

    /**
     * Subclass of {@link JsonWriter} that simply forwards the protected {@code writeCustom}
     * method so it can be invoked from the test. No custom‑writer logic is needed for this
     * test because the default implementation already returns {@code false} when the
     * class is not registered as a custom‑written class.
     */
    private static class TestWriter extends JsonWriter {
        public TestWriter() {
            // JsonWriter does not have a no‑arg constructor; use the constructor that
            // accepts an OutputStream. The actual stream is irrelevant because the
            // test supplies its own Writer to {@code writeCustom}.
            super(new ByteArrayOutputStream());
        }

        /**
         * Exposes the protected {@code writeCustom} method for testing.
         */
        public boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            return super.writeCustom(clazz, o, showType, output);
        }
    }

    @Test
    public void testWriteCustomReturnsFalseWhenNotCustomClass() throws Exception {
        // Arrange
        TestWriter writer = new TestWriter();
        StringWriter out = new StringWriter();

        // Act
        boolean result = writer.callWriteCustom(Object.class, new Object(), true, out);

        // Assert
        assertFalse("writeCustom should return false when the class is not custom‑written", result);
        assertEquals("No output should be written when writeCustom returns early", "", out.toString());
    }
}
