package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SDTest {

    /** Simple POJO used only for this test. */
    public static class TestBean {
        public int id = 42;
    }

    /** Subclass that makes the protected writeCustom method visible for testing. */
    private static class TestableJsonWriter extends JsonWriter {
        TestableJsonWriter() {
            // JsonWriter does not have a no‑arg constructor; use a dummy OutputStream.
            super(new ByteArrayOutputStream());
        }

        boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            return super.writeCustom(clazz, o, showType, output);
        }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // --------------------------------------------------------------------
        // 1. Register a custom writer for TestBean that writes a fixed JSON token.
        // --------------------------------------------------------------------
        JsonWriter.CustomWriter beanWriter = (obj, out) -> out.write("\"custom-bean\"");
        JsonWriter.addCustomWriter(TestBean.class, beanWriter);

        // --------------------------------------------------------------------
        // 2. Invoke writeCustom via the testable subclass and verify the result.
        // --------------------------------------------------------------------
        TestableJsonWriter writer = new TestableJsonWriter();
        StringWriter sw = new StringWriter();

        boolean result = writer.callWriteCustom(TestBean.class, new TestBean(), false, sw);
        assertTrue("writeCustom should return true when a custom writer is present", result);
        assertEquals("Custom writer output should be written verbatim",
                "\"custom-bean\"", sw.toString());

        // --------------------------------------------------------------------
        // 3. Verify that when showType is true the type information is prefixed.
        //    The JsonWriter implementation writes the type as a JSON object with a
        //    single property named \"@type\" followed by the custom output.
        // --------------------------------------------------------------------
        sw.getBuffer().setLength(0); // clear the buffer
        result = writer.callWriteCustom(TestBean.class, new TestBean(), true, sw);
        assertTrue("writeCustom should still return true when showType is true", result);
        String expectedPrefix = "{\"@type\":\"" + TestBean.class.getName() + "\"";
        assertTrue("Output should start with type information when showType is true",
                sw.toString().startsWith(expectedPrefix));
        assertTrue("Custom writer output must still be present after the type info",
                sw.toString().contains("\"custom-bean\""));

        // --------------------------------------------------------------------
        // 4. Call writeCustom for a class that has no custom writer registered.
        //    The method should return false and not modify the writer.
        // --------------------------------------------------------------------
        sw.getBuffer().setLength(0);
        result = writer.callWriteCustom(String.class, "plain", false, sw);
        assertFalse("writeCustom should return false when no custom writer is registered", result);
        assertEquals("Writer should remain empty when no custom writer is used", "", sw.toString());

        // --------------------------------------------------------------------
        // 5. Clean up – remove the custom writer to avoid side‑effects for other tests.
        // --------------------------------------------------------------------
        // JsonWriter does not provide a removeCustomWriter method in this version,
        // so we deregister by adding a null writer.
        JsonWriter.addCustomWriter(TestBean.class, null);
    }
}
