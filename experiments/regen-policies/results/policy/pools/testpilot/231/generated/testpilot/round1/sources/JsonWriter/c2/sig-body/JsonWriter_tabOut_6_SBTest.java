package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SBTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange – a StringWriter to capture the output of JsonWriter
        StringWriter stringWriter = new StringWriter();

        // JsonWriter does not have a public constructor that takes only a Writer in all
        // versions of json‑io, therefore we locate a suitable constructor via reflection.
        Constructor<?> ctor = null;
        for (Constructor<?> c : JsonWriter.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length > 0 && Writer.class.isAssignableFrom(params[0])) {
                ctor = c;
                break;
            }
        }
        assertNotNull("Unable to locate a JsonWriter constructor that accepts a Writer", ctor);
        ctor.setAccessible(true);

        // Build the argument list – the first argument is our StringWriter, the rest are
        // default values (null / false / 0) as required by the discovered constructor.
        Object[] args = new Object[ctor.getParameterCount()];
        args[0] = stringWriter;                     // the Writer
        for (int i = 1; i < args.length; i++) {     // fill remaining slots with sensible defaults
            Class<?> type = ctor.getParameterTypes()[i];
            if (type.isPrimitive()) {
                if (type == boolean.class) args[i] = false;
                else if (type == byte.class) args[i] = (byte)0;
                else if (type == short.class) args[i] = (short)0;
                else if (type == int.class) args[i] = 0;
                else if (type == long.class) args[i] = 0L;
                else if (type == float.class) args[i] = 0f;
                else if (type == double.class) args[i] = 0d;
                else if (type == char.class) args[i] = '\0';
                else throw new IllegalStateException("Unsupported primitive: " + type);
            } else {
                args[i] = null;
            }
        }

        JsonWriter writer = (JsonWriter) ctor.newInstance(args);

        // Act – invoke the method under test
        writer.tabOut();

        // Assert – tabOut should have written a single tab character to the underlying writer
        assertEquals("tabOut() should emit a single tab character", "\t", stringWriter.toString());
    }
}
