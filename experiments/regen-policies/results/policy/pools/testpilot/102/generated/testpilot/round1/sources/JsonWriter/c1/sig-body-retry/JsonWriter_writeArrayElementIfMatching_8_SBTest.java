package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.Writer;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonWriter#writeArrayElementIfMatching(Class, Object, boolean, Writer)}.
 */
public class JsonWriter_writeArrayElementIfMatching_8_SBTest {

    // Simple class hierarchy for testing assignability
    static class Base {}
    static class Sub extends Base {}

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // --------------------------------------------------------------------
        // 1) When the element type is assignable, the method should delegate to
        //    writeCustom and return its result.
        // --------------------------------------------------------------------
        JsonWriter writerSpy = Mockito.spy(new JsonWriter(new ByteArrayOutputStream()));

        // Stub writeCustom to return true regardless of arguments
        Mockito.doReturn(true)
               .when(writerSpy)
               .writeCustom(Mockito.any(Class.class), Mockito.any(), Mockito.anyBoolean(), Mockito.any(Writer.class));

        Writer out1 = new StringWriter();
        boolean resultAssignable = writerSpy.writeArrayElementIfMatching(Base.class, new Sub(), false, out1);

        assertTrue("Expected true when element type is assignable", resultAssignable);
        // Verify that writeCustom was invoked exactly once with the expected arguments
        Mockito.verify(writerSpy, Mockito.times(1))
               .writeCustom(Mockito.eq(Base.class), Mockito.any(Sub.class), Mockito.eq(false), Mockito.any(Writer.class));

        // --------------------------------------------------------------------
        // 2) When the element type is NOT assignable, the method should return false
        //    and must NOT call writeCustom.
        // --------------------------------------------------------------------
        // Reset the spy to clear previous interactions and stubbing
        Mockito.reset(writerSpy);
        // Re‑stub writeCustom (it should never be called in this branch)
        Mockito.doReturn(true)
               .when(writerSpy)
               .writeCustom(Mockito.any(Class.class), Mockito.any(), Mockito.anyBoolean(), Mockito.any(Writer.class));

        Writer out2 = new StringWriter();
        boolean resultNotAssignable = writerSpy.writeArrayElementIfMatching(Sub.class, new Base(), false, out2);

        assertFalse("Expected false when element type is not assignable", resultNotAssignable);
        // Verify that writeCustom was never invoked for the non‑assignable case
        Mockito.verify(writerSpy, Mockito.never())
               .writeCustom(Mockito.any(Class.class), Mockito.any(), Mockito.anyBoolean(), Mockito.any(Writer.class));
    }
}
