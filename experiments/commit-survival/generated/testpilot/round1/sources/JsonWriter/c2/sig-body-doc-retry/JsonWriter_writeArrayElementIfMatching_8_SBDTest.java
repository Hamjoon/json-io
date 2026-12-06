package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_SBDTest {

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a real JsonWriter and replace its WriteOptions field
        // --------------------------------------------------------------------
        // JsonWriter does not have a no‑arg constructor, so we supply a dummy
        // OutputStream (ByteArrayOutputStream) that will never be used by the
        // test because we stub out the parts that write to it.
        JsonWriter writer = Mockito.spy(new JsonWriter(new ByteArrayOutputStream()));

        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        // By default, indicate that the class *is* a custom‑written class
        Mockito.when(mockOptions.isNotCustomWrittenClass(Mockito.any()))
               .thenReturn(false);

        // Inject the mock WriteOptions into the writer (the field is package‑private)
        Field optionsField = JsonWriter.class.getDeclaredField("writeOptions");
        optionsField.setAccessible(true);
        optionsField.set(writer, mockOptions);

        // Stub the protected writeCustom method – we don't care about its internals,
        // just that it returns true when invoked.
        Mockito.doReturn(true)
               .when(writer)
               .writeCustom(Mockito.any(Class.class), Mockito.any(), Mockito.anyBoolean(), Mockito.any());

        // --------------------------------------------------------------------
        // Scenario 1: matching class and custom writer present → should return true
        // --------------------------------------------------------------------
        StringWriter out1 = new StringWriter();
        boolean result1 = writer.writeArrayElementIfMatching(Object.class, "hello", false, out1);
        assertTrue("Expected true when class matches and custom writer is applicable", result1);

        // --------------------------------------------------------------------
        // Scenario 2: class mismatch → should return false (no custom writer consulted)
        // --------------------------------------------------------------------
        StringWriter out2 = new StringWriter();
        boolean result2 = writer.writeArrayElementIfMatching(Integer.class, "hello", false, out2);
        assertFalse("Expected false when arrayComponentClass is not assignable from the element's class", result2);

        // --------------------------------------------------------------------
        // Scenario 3: class matches but WriteOptions says it is NOT a custom class → false
        // --------------------------------------------------------------------
        // Re‑configure the mock to say the class is NOT custom‑written
        Mockito.reset(mockOptions);
        Mockito.when(mockOptions.isNotCustomWrittenClass(Mockito.any()))
               .thenReturn(true);
        // (writeCustom stub remains, but should never be reached)

        StringWriter out3 = new StringWriter();
        boolean result3 = writer.writeArrayElementIfMatching(Object.class, "world", false, out3);
        assertFalse("Expected false when WriteOptions reports the class as not custom‑written", result3);
    }
}
