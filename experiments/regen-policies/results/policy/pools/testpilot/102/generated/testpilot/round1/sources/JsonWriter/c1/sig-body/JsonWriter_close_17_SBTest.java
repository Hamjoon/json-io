package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_close_17_SBTest {

    @Test
    public void testClose() throws Exception {
        // ---------- Scenario 1: normal close, out.close() is invoked ----------
        Writer mockOut = Mockito.mock(Writer.class);

        JsonWriter writer = createWriterWithMockOut(mockOut);
        // invoke close()
        writer.close();

        // verify that the underlying writer's close() was called exactly once
        Mockito.verify(mockOut, Mockito.times(1)).close();

        // ---------- Scenario 2: out.close() throws, JsonWriter.close() swallows it ----------
        Writer mockOutWithException = Mockito.mock(Writer.class);
        Mockito.doThrow(new IOException("simulated failure")).when(mockOutWithException).close();

        JsonWriter writerWithException = createWriterWithMockOut(mockOutWithException);
        // should NOT propagate the IOException
        try {
            writerWithException.close();
        } catch (Exception e) {
            fail("JsonWriter.close() should swallow exceptions from the underlying writer, but it threw: " + e);
        }

        // still verify that close() was attempted on the mock
        Mockito.verify(mockOutWithException, Mockito.times(1)).close();
    }

    /**
     * Helper that creates a JsonWriter instance and injects the supplied mock {@link Writer}
     * into its private {@code out} field.  The method first tries to locate a public
     * constructor that accepts a {@link Writer}.  If such a constructor does not exist,
     * it falls back to the no‑arg constructor and uses reflection to set the field.
     */
    private JsonWriter createWriterWithMockOut(Writer mockOut) throws Exception {
        // Try to find a constructor that takes a Writer
        for (Constructor<?> ctor : JsonWriter.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && Writer.class.isAssignableFrom(params[0])) {
                ctor.setAccessible(true);
                return (JsonWriter) ctor.newInstance(mockOut);
            }
        }

        // No suitable constructor – use the default constructor and inject the field
        Constructor<JsonWriter> defaultCtor = JsonWriter.class.getDeclaredConstructor();
        defaultCtor.setAccessible(true);
        JsonWriter writer = defaultCtor.newInstance();

        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(writer, mockOut);
        return writer;
    }
}
