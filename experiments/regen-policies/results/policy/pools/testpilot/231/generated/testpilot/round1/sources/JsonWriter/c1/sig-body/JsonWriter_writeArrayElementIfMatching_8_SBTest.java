package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_SBTest {

    /**
     * Tests the {@code writeArrayElementIfMatching} method for two scenarios:
     * <ul>
     *   <li>When the supplied object is NOT assignable to the requested component class – the method should return {@code false}
     *       and must not write anything to the output writer.</li>
     *   <li>When the supplied object IS assignable – the method should delegate to {@code writeCustom},
     *       return {@code true} and the custom output must be written.</li>
     * </ul>
     */
    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1) Object not assignable to the component class
        // -----------------------------------------------------------------
        Writer out1 = new StringWriter();
        JsonWriter writer1 = new JsonWriter(); // default writer – writeCustom will not be called
        boolean resultNotAssignable = writer1.writeArrayElementIfMatching(Number.class, "not a number", false, out1);
        assertFalse("Method should return false when object type is not assignable", resultNotAssignable);
        assertEquals("Output must remain unchanged when not assignable", "", out1.toString());

        // -----------------------------------------------------------------
        // 2) Object assignable – we provide a subclass that overrides writeCustom
        // -----------------------------------------------------------------
        class TestJsonWriter extends JsonWriter {
            @Override
            protected boolean writeCustom(Class<?> arrayComponentClass,
                                          Object o,
                                          boolean showType,
                                          Writer output) throws java.io.IOException {
                // Simulate custom writing logic
                output.write("\"custom:" + o + "\"");
                return true;
            }
        }

        Writer out2 = new StringWriter();
        JsonWriter writer2 = new TestJsonWriter();

        boolean resultAssignable = writer2.writeArrayElementIfMatching(CharSequence.class, "hello", true, out2);
        assertTrue("Method should return true when object type is assignable", resultAssignable);
        assertEquals("Custom output must be written by overridden writeCustom",
                "\"custom:hello\"", out2.toString());
    }
}
