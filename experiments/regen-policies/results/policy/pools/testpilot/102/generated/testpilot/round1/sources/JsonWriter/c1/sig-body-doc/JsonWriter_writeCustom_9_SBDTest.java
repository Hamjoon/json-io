package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SBDTest {

    @Test
    public void testWriteCustom() throws IOException {
        // Arrange – a writer that will capture any output
        StringWriter capture = new StringWriter();

        // Our test JsonWriter overrides the hook that decides whether a class has a custom writer.
        // By forcing it to return false we exercise the early‑exit path of writeCustom.
        TestJsonWriter writer = new TestJsonWriter(capture);

        // Act – invoke the protected method via a public wrapper in the subclass
        boolean written = writer.callWriteCustom(String.class, "any value", true, capture);

        // Assert – the method should report that nothing was written and the output must stay empty
        assertFalse("writeCustom should return false when no custom writer is applicable", written);
        assertEquals("No JSON should have been written", "", capture.toString());
    }

    /**
     * Subclass of JsonWriter that forces {@code isCustomWrittenClass} to return {@code false}
     * and exposes a public method that delegates to the protected {@code writeCustom}.
     */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter(Writer out) {
            super(out);
        }

        @Override
        protected boolean isCustomWrittenClass(Class<?> clazz, Object o) {
            // Force the early‑exit path
            return false;
        }

        /**
         * Public wrapper that simply forwards to the protected {@code writeCustom} method.
         */
        public boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            return super.writeCustom(clazz, o, showType, output);
        }
    }
}
