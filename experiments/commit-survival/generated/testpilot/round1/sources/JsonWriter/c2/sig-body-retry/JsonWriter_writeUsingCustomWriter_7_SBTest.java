package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.Writer;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonWriter#writeUsingCustomWriter(Object, boolean, Writer)}.
 */
public class JsonWriter_writeUsingCustomWriter_7_SBTest {

    // Simple class used for custom‑writer testing
    static class MyCustom {}

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // --------------------------------------------------------------------
        // 1️⃣  Positive path – the class is registered as custom‑written.
        // --------------------------------------------------------------------
        // Mock WriteOptions so that the class is considered custom‑written
        WriteOptions customOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(customOptions.isNotCustomWrittenClass(MyCustom.class)).thenReturn(false);
        // isNeverShowingType = false so the showType flag is honoured
        Mockito.when(customOptions.isNeverShowingType()).thenReturn(false);

        // Create a real JsonWriter (requires an OutputStream) and inject the mocked WriteOptions
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());
        Field optsField = JsonWriter.class.getDeclaredField("writeOptions");
        optsField.setAccessible(true);
        optsField.set(writer, customOptions);

        // Spy the writer so we can stub the protected writeCustom method
        JsonWriter spyWriter = Mockito.spy(writer);
        // Force writeCustom to return true (simulating successful custom write)
        Mockito.doReturn(true)
               .when(spyWriter)
               .writeCustom(Mockito.eq(MyCustom.class), Mockito.any(MyCustom.class),
                           Mockito.eq(true), Mockito.any(Writer.class));

        MyCustom customObj = new MyCustom();
        Writer out1 = new StringWriter();

        // Call the method under test
        boolean resultPositive = spyWriter.writeUsingCustomWriter(customObj, true, out1);

        // Verify outcome and interaction
        assertTrue("Custom writer should have succeeded", resultPositive);
        Mockito.verify(spyWriter, Mockito.times(1))
               .writeCustom(Mockito.eq(MyCustom.class), Mockito.same(customObj),
                           Mockito.eq(true), Mockito.same(out1));
        Mockito.verify(customOptions, Mockito.times(1))
               .isNotCustomWrittenClass(MyCustom.class);

        // --------------------------------------------------------------------
        // 2️⃣  Negative path – the class is NOT registered as custom‑written.
        // --------------------------------------------------------------------
        // Mock WriteOptions so that the class is NOT considered custom‑written
        WriteOptions nonCustomOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(nonCustomOptions.isNotCustomWrittenClass(MyCustom.class)).thenReturn(true);

        JsonWriter writer2 = new JsonWriter(new ByteArrayOutputStream());
        Field optsField2 = JsonWriter.class.getDeclaredField("writeOptions");
        optsField2.setAccessible(true);
        optsField2.set(writer2, nonCustomOptions);

        // No need to spy – writeCustom should never be invoked
        Writer out2 = new StringWriter();
        boolean resultNegative = writer2.writeUsingCustomWriter(customObj, false, out2);

        // Verify outcome and that writeCustom was NOT called
        assertFalse("Method should return false when class is not custom‑written", resultNegative);
        // Since we didn't spy, we cannot verify writeCustom directly, but we can be sure
        // that the method returned early by checking that no exception was thrown and result is false.
    }
}
