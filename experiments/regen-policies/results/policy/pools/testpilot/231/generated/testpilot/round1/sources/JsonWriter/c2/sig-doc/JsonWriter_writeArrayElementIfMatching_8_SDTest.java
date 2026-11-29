package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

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
                (obj, output, jsonWriter) -> output.write("\"customBean\""));

        // -----------------------------------------------------------------
        // 2. Create a JsonWriter instance and a StringWriter to capture output.
        // -----------------------------------------------------------------
        JsonWriter jsonWriter = new JsonWriter();
        StringWriter out = new StringWriter();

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
        out.getBuffer().setLength(0);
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
