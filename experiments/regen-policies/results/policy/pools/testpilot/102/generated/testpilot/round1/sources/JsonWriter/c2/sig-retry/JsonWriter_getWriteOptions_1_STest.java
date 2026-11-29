package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonWriter#getWriteOptions()}.
 */
public class JsonWriter_getWriteOptions_1_STest {

    @Test
    public void testGetWriteOptions() throws Exception {
        JsonWriter writer = createJsonWriterInstance();

        // The WriteOptions object should never be null.
        Object opts1 = writer.getWriteOptions();
        assertNotNull("JsonWriter#getWriteOptions() must return a non‑null object", opts1);

        // Subsequent calls must return the same instance (the writer holds a single options object).
        Object opts2 = writer.getWriteOptions();
        assertSame("JsonWriter#getWriteOptions() must return the same instance on repeated calls",
                opts1, opts2);
    }

    /**
     * Creates a {@link JsonWriter} instance using reflection.
     * <p>
     * The JsonWriter class has changed its constructors across library versions.
     * This method tries the most common signatures and falls back to any accessible
     * constructor, supplying {@code null} for parameters when necessary.
     *
     * @return a usable JsonWriter instance
     * @throws Exception if no suitable constructor can be invoked
     */
    private JsonWriter createJsonWriterInstance() throws Exception {
        // 1. Try the no‑arg constructor (present in newer releases)
        try {
            Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (NoSuchMethodException ignored) {
            // continue to other signatures
        }

        // 2. Try (StringBuilder) constructor (older releases)
        try {
            Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor(StringBuilder.class);
            ctor.setAccessible(true);
            return ctor.newInstance(new StringBuilder());
        } catch (NoSuchMethodException ignored) {
            // continue to other signatures
        }

        // 3. Try (StringBuilder, WriteOptions) constructor (some intermediate releases)
        try {
            Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor(StringBuilder.class, WriteOptions.class);
            ctor.setAccessible(true);
            return ctor.newInstance(new StringBuilder(), new WriteOptions());
        } catch (NoSuchMethodException ignored) {
            // continue to generic fallback
        }

        // 4. Generic fallback: pick any constructor, supply nulls (or defaults) for its parameters
        for (Constructor<?> c : JsonWriter.class.getDeclaredConstructors()) {
            c.setAccessible(true);
            Class<?>[] paramTypes = c.getParameterTypes();
            Object[] args = new Object[paramTypes.length];
            for (int i = 0; i < paramTypes.length; i++) {
                if (paramTypes[i] == StringBuilder.class) {
                    args[i] = new StringBuilder();
                } else if (paramTypes[i] == WriteOptions.class) {
                    args[i] = new WriteOptions();
                } else {
                    args[i] = null; // best‑effort for other parameter types
                }
            }
            try {
                @SuppressWarnings("unchecked")
                JsonWriter instance = (JsonWriter) c.newInstance(args);
                return instance;
            } catch (Exception ignored) {
                // try the next constructor
            }
        }

        throw new IllegalStateException("Unable to instantiate JsonWriter – no compatible constructor found.");
    }
}
