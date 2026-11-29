package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_SDTest {

    /** Simple bean used only for this test. */
    static class TestBean {
        int value = 42;
    }

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1. Register a custom writer for TestBean that writes a fixed token.
        // -----------------------------------------------------------------
        JsonWriter.addCustomWriter(TestBean.class,
                (obj, out, jsonWriter) -> {
                    // The JsonWriter custom writer receives an OutputStream.
                    // Write the literal token as UTF‑8 bytes.
                    out.write("\"customBean\"".getBytes(StandardCharsets.UTF_8));
                });

        // -----------------------------------------------------------------
        // 2. Create a JsonWriter instance (it requires an OutputStream) and a
        //    StringBuilder to capture the Appendable output.
        // -----------------------------------------------------------------
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());
        StringBuilder out = new StringBuilder();

        // -----------------------------------------------------------------
        // 3. Invoke the method with a matching custom writer.
        // -----------------------------------------------------------------
        boolean written = jsonWriter.writeArrayElementIfMatching(
                TestBean.class, new TestBean(), false, out);

        // -----------------------------------------------------------------
        // 4. Verify that the custom writer was used.
        // -----------------------------------------------------------------
        assertTrue("Custom writer should have been invoked", written);
        assertEquals("\"customBean\"", out.toString());

        // -----------------------------------------------------------------
        // 5. Reset the output buffer and call the method with a type that
        //    has no custom writer registered.
        // -----------------------------------------------------------------
        out.setLength(0);
        boolean notWritten = jsonWriter.writeArrayElementIfMatching(
                String.class, "plain string", false, out);

        // -----------------------------------------------------------------
        // 6. Verify that nothing was written and the method returned false.
        // -----------------------------------------------------------------
        assertFalse("No custom writer exists, should return false", notWritten);
        assertEquals("", out.toString());

        // -----------------------------------------------------------------
        // 7. Clean up – remove the custom writer registration for TestBean.
        // -----------------------------------------------------------------
        JsonWriter.addCustomWriter(TestBean.class, null);
    }
}
