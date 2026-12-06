package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.Writer;
import java.io.IOException;
import java.lang.reflect.Field;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

public class JsonWriter_flush_16_SBTest {

    @Test
    public void testFlush() throws Exception {
        // 1) Normal case – the underlying Writer's flush() should be invoked.
        Writer goodWriter = mock(Writer.class);
        JsonWriter jsonWriter = new JsonWriter(goodWriter);
        jsonWriter.flush();
        verify(goodWriter, times(1)).flush();

        // 2) out == null – flush() should be a no‑op and must not throw.
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(jsonWriter, null);
        try {
            jsonWriter.flush(); // should not throw
        } catch (Exception e) {
            fail("flush() threw an exception when out was null: " + e);
        }

        // 3) Underlying Writer throws an exception – flush() must swallow it.
        Writer badWriter = mock(Writer.class);
        doThrow(new IOException("simulated IO failure")).when(badWriter).flush();
        outField.set(jsonWriter, badWriter);
        try {
            jsonWriter.flush(); // exception should be ignored
        } catch (Exception e) {
            fail("flush() propagated an exception from the underlying Writer: " + e);
        }
    }
}
