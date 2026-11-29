package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SDTest {

    // Simple POJO used for the custom‑writer test
    public static class TestBean {
        public String value = "original";
    }

    @SuppressWarnings("unchecked")
    private static void registerCustomWriter() throws Exception {
        // JsonWriter stores custom writers in a private static map called "customWriters".
        // Use reflection to obtain that map and add our writer directly.
        Field mapField = JsonWriter.class.getDeclaredField("customWriters");
        mapField.setAccessible(true);
        Map<Class<?>, JsonWriter.CustomWriter<?>> map =
                (Map<Class<?>, JsonWriter.CustomWriter<?>>) mapField.get(null);

        // The writer simply emits a fixed JSON fragment.
        map.put(TestBean.class, (jsonWriter, obj, showType, output) -> {
            output.write("{\"custom\":true}");
        });
    }

    @Test
    public void testWriteCustom() throws Exception {
        // -----------------------------------------------------------------
        // 1. Register a custom writer for TestBean via reflection
        // -----------------------------------------------------------------
        registerCustomWriter();

        // -----------------------------------------------------------------
        // 2. Prepare the JsonWriter instance and obtain the protected method
        // -----------------------------------------------------------------
        // JsonWriter does not have a no‑arg constructor; use the constructor that
        // accepts an OutputStream (the actual stream is irrelevant for this test).
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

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
