package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SBTest {

    /**
     * Subclass of {@link JsonWriter} that forces {@code isCustomWrittenClass} to return {@code false}.
     * This allows us to test the early‑exit path of {@code writeCustom}.
     */
    private static class TestWriter extends JsonWriter {
        public TestWriter() {
            super(); // JsonWriter has a no‑arg constructor in the library
        }

        @Override
        protected boolean isCustomWrittenClass(Class<?> clazz, Object o) {
            // Simulate that the class is *not* a custom‑written class.
            return false;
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
