package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SDTest {

    // Simple POJO used for the custom‑writer test
    public static class TestBean {
        public String value = "original";
    }

    @Test
    public void testWriteCustom() throws Exception {
        // -----------------------------------------------------------------
        // 1. Register a custom writer for TestBean
        // -----------------------------------------------------------------
        JsonWriter.addCustomWriter(TestBean.class, (jsonWriter, obj, showType, output) -> {
            // custom writer simply writes a fixed JSON fragment
            output.write("{\"custom\":true}");
        });

        // -----------------------------------------------------------------
        // 2. Prepare the JsonWriter instance and the reflective method handle
        // -----------------------------------------------------------------
        JsonWriter jsonWriter = new JsonWriter();                     // default writer
        Method writeCustom = JsonWriter.class
                .getDeclaredMethod("writeCustom", Class.class, Object.class, boolean.class, Writer.class);
        writeCustom.setAccessible(true);

        // -----------------------------------------------------------------
        // 3. Invoke writeCustom for a registered type and verify behaviour
        // -----------------------------------------------------------------
        TestBean bean = new TestBean();
        StringWriter outRegistered = new StringWriter();

        // invoke the protected method
        Boolean resultRegistered = (Boolean) writeCustom.invoke(
                jsonWriter,
                TestBean.class,          // clazz
                bean,                    // object to write
                false,                   // showType flag
                outRegistered            // writer
        );

        // The custom writer should have been used
        assertTrue("Custom writer should have been invoked", resultRegistered);
        assertEquals("Custom writer output mismatch",
                "{\"custom\":true}", outRegistered.toString());

        // -----------------------------------------------------------------
        // 4. Invoke writeCustom for a type without a custom writer
        // -----------------------------------------------------------------
        StringWriter outUnregistered = new StringWriter();

        Boolean resultUnregistered = (Boolean) writeCustom.invoke(
                jsonWriter,
                String.class,           // clazz with no custom writer
                "plain string",         // object
                false,                  // showType flag
                outUnregistered         // writer
        );

        // No custom writer exists, so the method must return false and write nothing
        assertFalse("No custom writer should be found for String.class", resultUnregistered);
        assertEquals("Output should be unchanged when no custom writer is present",
                "", outUnregistered.toString());
    }
}
