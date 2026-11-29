package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SDTest {

    @Test
    public void testWriteCustom() throws IOException {
        // -----------------------------------------------------------------
        // Arrange – a class with a registered custom writer
        // -----------------------------------------------------------------
        class Dummy { }

        JsonWriter.CustomWriter customWriter = (obj, out) -> out.write("\"customValue\"");
        JsonWriter.addCustomWriter(Dummy.class, customWriter);

        // Sub‑class JsonWriter to expose the protected writeCustom method
        class TestWriter extends JsonWriter {
            TestWriter(Writer w) { super(w); }

            public boolean callWriteCustom(Class<?> cls, Object o, boolean showType, Writer out) throws IOException {
                return super.writeCustom(cls, o, showType, out);
            }
        }

        StringWriter sw = new StringWriter();
        TestWriter writer = new TestWriter(sw);
        Dummy dummy = new Dummy();

        // -----------------------------------------------------------------
        // Act – invoke writeCustom for a type that has a custom writer
        // -----------------------------------------------------------------
        boolean written = writer.callWriteCustom(Dummy.class, dummy, false, sw);

        // -----------------------------------------------------------------
        // Assert – custom writer was used and method returned true
        // -----------------------------------------------------------------
        assertTrue("writeCustom should return true when a custom writer is present", written);
        assertEquals("Custom writer output should be written to the writer",
                     "\"customValue\"", sw.toString());

        // -----------------------------------------------------------------
        // Arrange – a class without a custom writer
        // -----------------------------------------------------------------
        sw.getBuffer().setLength(0); // clear the StringWriter
        class NoCustom { }

        // -----------------------------------------------------------------
        // Act – invoke writeCustom for a type that has no custom writer
        // -----------------------------------------------------------------
        boolean notWritten = writer.callWriteCustom(NoCustom.class, new NoCustom(), false, sw);

        // -----------------------------------------------------------------
        // Assert – nothing was written and method returned false
        // -----------------------------------------------------------------
        assertFalse("writeCustom should return false when no custom writer is registered", notWritten);
        assertEquals("Writer should remain empty when no custom writer is used", "", sw.toString());
    }
}
