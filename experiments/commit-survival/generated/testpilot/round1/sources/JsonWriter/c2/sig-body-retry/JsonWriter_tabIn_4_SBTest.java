package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabIn()} method of {@link JsonWriter}.
 * The method is expected to write a single tab character to the underlying writer.
 *
 * The original test failed because {@link JsonWriter} does not have a public
 * constructor that takes only a {@link Writer}.  This version discovers the
 * first constructor whose first parameter is a {@code Writer} (using reflection)
 * and supplies sensible default values for any additional parameters.
 */
public class JsonWriter_tabIn_4_SBTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange: a StringWriter to capture the output
        StringWriter stringWriter = new StringWriter();

        // Find a constructor whose first argument is a Writer.
        Constructor<?>[] constructors = JsonWriter.class.getDeclaredConstructors();
        Constructor<?> writerCtor = null;
        for (Constructor<?> c : constructors) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length > 0 && Writer.class.isAssignableFrom(params[0])) {
                writerCtor = c;
                break;
            }
        }
        if (writerCtor == null) {
            throw new IllegalStateException("No suitable JsonWriter constructor found");
        }

        // Prepare arguments: first argument is the StringWriter, the rest are default values.
        Object[] args = new Object[writerCtor.getParameterCount()];
        args[0] = stringWriter;
        for (int i = 1; i < args.length; i++) {
            Class<?> p = writerCtor.getParameterTypes()[i];
            if (p.isPrimitive()) {
                if (p == boolean.class) {
                    args[i] = false;
                } else if (p == byte.class) {
                    args[i] = (byte) 0;
                } else if (p == short.class) {
                    args[i] = (short) 0;
                } else if (p == int.class) {
                    args[i] = 0;
                } else if (p == long.class) {
                    args[i] = 0L;
                } else if (p == float.class) {
                    args[i] = 0f;
                } else if (p == double.class) {
                    args[i] = 0d;
                } else if (p == char.class) {
                    args[i] = '\0';
                } else {
                    args[i] = 0; // fallback for any other primitive
                }
            } else {
                args[i] = null; // for reference types
            }
        }

        // Instantiate JsonWriter via the discovered constructor.
        writerCtor.setAccessible(true);
        JsonWriter jsonWriter = (JsonWriter) writerCtor.newInstance(args);

        // Act: invoke the method under test
        jsonWriter.tabIn();

        // Assert: exactly one tab character should have been written
        assertEquals("\t", stringWriter.toString());
    }
}
