package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;
import java.io.ByteArrayOutputStream;

public class JsonWriter_writeArrayElementIfMatching_8_SBTest {

    @Test
    public void testWriteArrayElementIfMatching() throws IOException {
        // -------------------------------------------------
        // Scenario 1: arrayComponentClass is NOT assignable from o.getClass()
        // -------------------------------------------------
        JsonWriter writerNotMatching = new JsonWriter(new ByteArrayOutputStream()) {
            @Override
            protected boolean writeCustom(Class<?> arrayComponentClass, Object o, boolean showType, Writer output) throws IOException {
                fail("writeCustom must NOT be invoked when the component class is not assignable");
                return false; // unreachable
            }
        };

        StringWriter outNotMatching = new StringWriter();
        boolean resultNotMatching = writerNotMatching.writeArrayElementIfMatching(Number.class, "I am a String", false, outNotMatching);

        assertFalse("Method should return false when the object type does not match the component class", resultNotMatching);
        assertEquals("No output should be written when the type does not match", "", outNotMatching.toString());

        // -------------------------------------------------
        // Scenario 2: arrayComponentClass IS assignable from o.getClass()
        // -------------------------------------------------
        final String expectedOutput = "custom-output";

        JsonWriter writerMatching = new JsonWriter(new ByteArrayOutputStream()) {
            @Override
            protected boolean writeCustom(Class<?> arrayComponentClass, Object o, boolean showType, Writer output) throws IOException {
                // Verify that the parameters received are as expected
                assertEquals("Component class should be CharSequence", CharSequence.class, arrayComponentClass);
                assertEquals("Object should be the supplied string", "hello", o);
                assertFalse("showType flag should be passed through unchanged", showType);

                // Write a known string to the writer to prove that this method was executed
                output.write(expectedOutput);
                return true;
            }
        };

        StringWriter outMatching = new StringWriter();
        boolean resultMatching = writerMatching.writeArrayElementIfMatching(CharSequence.class, "hello", false, outMatching);

        assertTrue("Method should return true when the object type matches the component class", resultMatching);
        assertEquals("Output should contain the data written by writeCustom", expectedOutput, outMatching.toString());
    }
}
