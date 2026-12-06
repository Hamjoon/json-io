package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriter.CustomWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SDTest {

    /** Simple bean used for custom‑writer registration. */
    public static class TestBean {
        public int value = 42;
    }

    @Test
    public void testWriteCustom() throws IOException {
        // --------------------------------------------------------------------
        // 1️⃣  Register a custom writer for TestBean that writes a fixed JSON token.
        // --------------------------------------------------------------------
        JsonWriter.addCustomWriter(TestBean.class, new CustomWriter() {
            @Override
            public void write(Object o, Writer output, JsonWriter writer) throws IOException {
                output.write("\"custom\"");
            }
        });

        // --------------------------------------------------------------------
        // 2️⃣  Expose the protected writeCustom method via an anonymous subclass.
        // --------------------------------------------------------------------
        JsonWriter exposingWriter = new JsonWriter() {
            public boolean callWriteCustom(Class<?> cls, Object obj, boolean showType, Writer out) throws IOException {
                return super.writeCustom(cls, obj, showType, out);
            }
        };

        // --------------------------------------------------------------------
        // 3️⃣  Verify that the custom writer is invoked and the method returns true.
        // --------------------------------------------------------------------
        StringWriter swCustom = new StringWriter();
        boolean customResult = exposingWriter.callWriteCustom(TestBean.class, new TestBean(), false, swCustom);
        assertTrue("writeCustom should return true when a custom writer is present", customResult);
        assertEquals("Custom writer output should be written to the writer", "\"custom\"", swCustom.toString());

        // --------------------------------------------------------------------
        // 4️⃣  Verify that for a type without a custom writer the method returns false
        //     and writes nothing.
        // --------------------------------------------------------------------
        StringWriter swNoCustom = new StringWriter();
        boolean noCustomResult = exposingWriter.callWriteCustom(String.class, "plain text", false, swNoCustom);
        assertFalse("writeCustom should return false when no custom writer is registered", noCustomResult);
        assertEquals("Writer should remain empty when no custom writer is used", "", swNoCustom.toString());

        // --------------------------------------------------------------------
        // 5️⃣  Clean‑up: remove the custom writer to avoid side‑effects for other tests.
        // --------------------------------------------------------------------
        JsonWriter.removeCustomWriter(TestBean.class);
    }
}
