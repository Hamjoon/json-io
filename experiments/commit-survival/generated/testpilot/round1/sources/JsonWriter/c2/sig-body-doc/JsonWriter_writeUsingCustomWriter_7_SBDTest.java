package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class JsonWriter_writeUsingCustomWriter_7_SBDTest {

    /** Simple POJO used for the test */
    static class TestObj {
        public String name = "test";
    }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a JsonWriter spy so we can stub/verify its protected methods.
        // --------------------------------------------------------------------
        JsonWriter writerSpy = spy(new JsonWriter());

        // --------------------------------------------------------------------
        // Mock the internal WriteOptions object and inject it via reflection.
        // --------------------------------------------------------------------
        JsonWriter.WriteOptions mockOptions = mock(JsonWriter.WriteOptions.class);
        Field optsField = JsonWriter.class.getDeclaredField("writeOptions");
        optsField.setAccessible(true);
        optsField.set(writerSpy, mockOptions);

        // --------------------------------------------------------------------
        // Scenario 1 – a custom writer is registered (isNotCustomWrittenClass = false)
        // --------------------------------------------------------------------
        when(mockOptions.isNotCustomWrittenClass(any(Class.class))).thenReturn(false);

        // Stub writeCustom to write a known JSON fragment and return true.
        doAnswer(invocation -> {
            Writer out = invocation.getArgument(3);
            out.write("{\"custom\":true}");
            return true;
        }).when(writerSpy).writeCustom(any(Class.class), any(), anyBoolean(), any(Writer.class));

        TestObj obj = new TestObj();
        StringWriter out1 = new StringWriter();

        boolean result1 = writerSpy.writeUsingCustomWriter(obj, true, out1);

        // Verify that the method reports that it wrote the object.
        assertTrue("writeUsingCustomWriter should return true when a custom writer exists", result1);
        // Verify that the custom JSON fragment was written.
        assertThat(out1.toString(), is("{\"custom\":true}"));
        // Verify that writeCustom was invoked exactly once with the expected arguments.
        verify(writerSpy, times(1)).writeCustom(eq(TestObj.class), eq(obj), eq(true), any(Writer.class));

        // --------------------------------------------------------------------
        // Scenario 2 – no custom writer (isNotCustomWrittenClass = true)
        // --------------------------------------------------------------------
        // Reset interactions and change the stubbed behaviour.
        reset(writerSpy);
        // Re‑inject the same mockOptions (reset does not affect the field).
        when(mockOptions.isNotCustomWrittenClass(any(Class.class))).thenReturn(true);

        StringWriter out2 = new StringWriter();

        boolean result2 = writerSpy.writeUsingCustomWriter(obj, false, out2);

        // The method should report that nothing was written.
        assertFalse("writeUsingCustomWriter should return false when no custom writer exists", result2);
        // The output must remain untouched.
        assertThat(out2.toString(), isEmptyString());
        // writeCustom must never have been called in this branch.
        verify(writerSpy, never()).writeCustom(any(Class.class), any(), anyBoolean(), any(Writer.class));
    }
}
