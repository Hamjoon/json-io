package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_SBDTest {

    /** Simple POJO used for the test */
    public static class TestBean { }

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a JsonWriter instance whose writeCustom method is
        //           stubbed and whose WriteOptions.isNotCustomWrittenClass
        //           behaviour can be controlled.
        // -----------------------------------------------------------------
        // 1. Mock WriteOptions – return false for TestBean (i.e. it *is*
        //    a custom‑written class) and true for any other class.
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(mockOptions.isNotCustomWrittenClass(TestBean.class)).thenReturn(false);
        Mockito.when(mockOptions.isNotCustomWrittenClass(Mockito.any())).thenReturn(true);

        // 2. Create a real JsonWriter (the constructor that takes an OutputStream
        //    and WriteOptions exists in json‑io). Use a dummy OutputStream – it
        //    will be replaced later with a StringWriter for the actual call.
        JsonWriter realWriter = new JsonWriter(new ByteArrayOutputStream(), mockOptions);

        // 3. Replace the private field 'writeOptions' with our mock (in case the
        //    constructor overwrote it with defaults).
        Field optsField = JsonWriter.class.getDeclaredField("writeOptions");
        optsField.setAccessible(true);
        optsField.set(realWriter, mockOptions);

        // 4. Spy the writer so we can stub writeCustom().
        JsonWriter writerSpy = Mockito.spy(realWriter);
        //    When writeCustom is invoked we simply write a known token and
        //    return true.
        Mockito.doAnswer(invocation -> {
            Writer out = (Writer) invocation.getArgument(3);
            out.write("\"customWritten\"");
            return true;
        }).when(writerSpy).writeCustom(Mockito.any(Class.class),
                                        Mockito.any(),
                                        Mockito.anyBoolean(),
                                        Mockito.any(Writer.class));

        // -----------------------------------------------------------------
        // Act & Assert – successful custom write (matching class & allowed)
        // -----------------------------------------------------------------
        StringWriter outSuccess = new StringWriter();
        boolean resultSuccess = writerSpy.writeArrayElementIfMatching(
                TestBean.class, new TestBean(), false, outSuccess);
        assertTrue("Expected writeArrayElementIfMatching to return true for a matching custom‑written class", resultSuccess);
        assertEquals("customWritten", outSuccess.toString().replaceAll("[\"']", "")); // strip quotes for readability

        // -----------------------------------------------------------------
        // Act & Assert – class mismatch (arrayComponentClass not assignable)
        // -----------------------------------------------------------------
        StringWriter outMismatch = new StringWriter();
        boolean resultMismatch = writerSpy.writeArrayElementIfMatching(
                String.class, new TestBean(), false, outMismatch);
        assertFalse("Expected writeArrayElementIfMatching to return false when the component class is not assignable", resultMismatch);
        assertEquals("No output should be written on mismatch", "", outMismatch.toString());

        // -----------------------------------------------------------------
        // Act & Assert – writeOptions says class is NOT custom‑written
        // -----------------------------------------------------------------
        // Adjust mock to say TestBean is NOT custom‑written
        Mockito.when(mockOptions.isNotCustomWrittenClass(TestBean.class)).thenReturn(true);
        StringWriter outNotCustom = new StringWriter();
        boolean resultNotCustom = writerSpy.writeArrayElementIfMatching(
                TestBean.class, new TestBean(), false, outNotCustom);
        assertFalse("Expected writeArrayElementIfMatching to return false when WriteOptions marks the class as not custom‑written", resultNotCustom);
        assertEquals("No output should be written when class is not custom‑written", "", outNotCustom.toString());

        // Verify that writeCustom was only called for the successful case
        Mockito.verify(writerSpy, Mockito.times(1))
                .writeCustom(Mockito.eq(TestBean.class), Mockito.any(), Mockito.anyBoolean(), Mockito.any(Writer.class));
    }
}
