package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonValue;   // correct annotation import
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_STest {

    // Simple bean with a @JsonValue method that returns a plain String.
    public static class MyBean {
        @JsonValue
        public String asJson() {
            return "custom";
        }
    }

    // Subclass JsonWriter to expose the protected writeCustom method.
    public static class TestWriter extends JsonWriter {
        public TestWriter() {
            // JsonWriter does not have a no‑arg constructor; use the OutputStream constructor.
            super(new ByteArrayOutputStream());
        }

        public boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            return super.writeCustom(clazz, o, showType, output);
        }
    }

    @Test
    public void testWriteCustom() throws Exception {
        TestWriter writer = new TestWriter();
        StringWriter out = new StringWriter();

        MyBean bean = new MyBean();

        // invoke the protected method via the public wrapper
        boolean handled = writer.callWriteCustom(MyBean.class, bean, false, out);

        // The method should report that it handled the object
        assertTrue("writeCustom should return true for a class with @JsonValue", handled);
        // The output should be the JSON representation of the returned String ("custom")
        assertEquals("\"custom\"", out.toString());
    }
}
