package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SBDTest {

    @Test
    public void testWriteCustom() throws IOException {
        // Arrange – an OutputStream that will capture any output
        ByteArrayOutputStream capture = new ByteArrayOutputStream();

        // Use a subclass that simply exposes the protected writeCustom method.
        TestJsonWriter writer = new TestJsonWriter(capture);

        // Act – invoke the protected method via the public wrapper in the subclass
        boolean written = writer.callWriteCustom(String.class, "any value", true, capture);

        // Assert – the method should report that nothing was written and the output must stay empty
        assertFalse("writeCustom should return false when no custom writer is applicable", written);
        assertEquals("No JSON should have been written", "", capture.toString(StandardCharsets.UTF_8.name()));
    }

    /**
     * Subclass of JsonWriter that only exposes a public wrapper for the protected {@code writeCustom}
     * method. No behaviour is altered – we rely on the default implementation to return {@code false}
     * when the supplied class has no registered custom writer.
     */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter(OutputStream out) {
            super(out);
        }

        /**
         * Public wrapper that simply forwards to the protected {@code writeCustom} method.
         */
        public boolean callWriteCustom(Class<?> clazz,
                                       Object o,
                                       boolean showType,
                                       OutputStream output) throws IOException {
            return super.writeCustom(clazz, o, showType, output);
        }
    }
}
