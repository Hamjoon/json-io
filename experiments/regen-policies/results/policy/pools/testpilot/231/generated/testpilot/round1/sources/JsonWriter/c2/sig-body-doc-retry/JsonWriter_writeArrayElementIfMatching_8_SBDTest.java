package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link JsonWriter#writeArrayElementIfMatching(Class, Object, boolean, Writer)}.
 */
public class JsonWriter_writeArrayElementIfMatching_8_SBDTest {

    // Simple hierarchy to test assignability
    static class A {}
    static class B extends A {}

    @Test
    public void testWriteArrayElementIfMatching() throws IOException {
        // --------------------------------------------------------------------
        // 1. Non‑assignable case – method must return false and must NOT invoke
        //    writeCustom().
        // --------------------------------------------------------------------
        // JsonWriter has no no‑arg constructor; use the OutputStream constructor.
        JsonWriter realWriter = new JsonWriter(new ByteArrayOutputStream());
        JsonWriter writerSpy = Mockito.spy(realWriter);

        A aInstance = new A();
        // arrayComponentClass is B, but aInstance is an A → not assignable
        boolean resultNotAssignable = writerSpy.writeArrayElementIfMatching(
                B.class, aInstance, false, new StringWriter());

        assertFalse("Method should return false when the element type is not assignable",
                resultNotAssignable);
        // verify that writeCustom was never called
        Mockito.verify(writerSpy, Mockito.never())
               .writeCustom(Mockito.any(Class.class), Mockito.any(), Mockito.anyBoolean(),
                           Mockito.any(Writer.class));

        // --------------------------------------------------------------------
        // 2. Assignable case – method must delegate to writeCustom(), return its
        //    result and write the custom JSON fragment.
        // --------------------------------------------------------------------
        B bInstance = new B();
        StringWriter output = new StringWriter();

        // Stub writeCustom to write a known string and return true
        Mockito.doAnswer(invocation -> {
            Writer out = invocation.getArgument(3);
            out.write("\"customValue\"");
            return true;
        }).when(writerSpy).writeCustom(Mockito.eq(A.class), Mockito.eq(bInstance),
                Mockito.anyBoolean(), Mockito.any(Writer.class));

        boolean resultAssignable = writerSpy.writeArrayElementIfMatching(
                A.class, bInstance, true, output);

        assertTrue("Method should return true when the element type matches and custom writer succeeds",
                resultAssignable);
        assertEquals("Custom JSON fragment should be written to the output",
                "\"customValue\"", output.toString());

        // Verify that writeCustom was called exactly once with the expected arguments
        Mockito.verify(writerSpy, Mockito.times(1))
               .writeCustom(Mockito.eq(A.class), Mockito.eq(bInstance),
                       Mockito.eq(true), Mockito.eq(output));
    }
}
