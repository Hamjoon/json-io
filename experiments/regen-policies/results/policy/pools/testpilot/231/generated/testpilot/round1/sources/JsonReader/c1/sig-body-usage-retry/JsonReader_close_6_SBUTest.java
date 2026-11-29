package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.fail;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_6_SBUTest {

    @Test
    public void testClose() throws Exception {
        // ---------- SUCCESS CASE ----------
        // Mock a Reader and verify that close() is delegated to it.
        Reader goodReader = Mockito.mock(Reader.class);
        JsonReader readerSuccess = instantiateJsonReaderWithMock(goodReader);

        // invoke close()
        readerSuccess.close();

        // verify that the underlying Reader's close() was called exactly once
        Mockito.verify(goodReader, Mockito.times(1)).close();

        // ---------- EXCEPTION CASE ----------
        // Mock a Reader that throws IOException on close()
        Reader badReader = Mockito.mock(Reader.class);
        Mockito.doThrow(new IOException("boom")).when(badReader).close();

        JsonReader readerFailure = instantiateJsonReaderWithMock(badReader);

        try {
            readerFailure.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // Verify the exception message and cause
            assertThat(e.getMessage(), containsString("Unable to close input"));
            assertThat(e.getCause(), instanceOf(IOException.class));
            assertThat(e.getCause().getMessage(), is("boom"));
        }
    }

    /**
     * Helper that creates a {@link JsonReader} instance and injects the supplied mock {@link Reader}
     * into its private {@code input} field via reflection.
     *
     * <p>This method is defensive against different library versions:
     * <ul>
     *   <li>If a constructor that accepts a {@link Reader} exists, it is used (any additional
     *       parameters are filled with sensible defaults).</li>
     *   <li>If no such constructor exists, a no‑arg constructor (if present) is used and the
     *       {@code input} field is set directly.</li>
     *   <li>If neither constructor is available, an instance is allocated via {@code Unsafe}
     *       and the field is set.</li>
     * </ul>
     *
     * @param mockReader the mocked {@link Reader} to be used as the underlying input
     * @return a {@link JsonReader} whose {@code input} field points to {@code mockReader}
     * @throws Exception if reflection fails
     */
    private JsonReader instantiateJsonReaderWithMock(Reader mockReader) throws Exception {
        // 1️⃣ Try to find a constructor whose first parameter is a Reader.
        for (Constructor<?> ctor : JsonReader.class.getDeclaredConstructors()) {
            Class<?>[] paramTypes = ctor.getParameterTypes();
            if (paramTypes.length > 0 && paramTypes[0] == Reader.class) {
                Object[] args = new Object[paramTypes.length];
                args[0] = mockReader;                     // our mock
                // Fill remaining parameters with simple defaults
                for (int i = 1; i < paramTypes.length; i++) {
                    args[i] = defaultValueFor(paramTypes[i]);
                }
                ctor.setAccessible(true);
                return (JsonReader) ctor.newInstance(args);
            }
        }

        // 2️⃣ No suitable constructor – try a no‑arg constructor.
        try {
            Constructor<JsonReader> noArg = JsonReader.class.getDeclaredConstructor();
            noArg.setAccessible(true);
            JsonReader instance = noArg.newInstance();
            injectReader(instance, mockReader);
            return instance;
        } catch (NoSuchMethodException ignored) {
            // continue to Unsafe path
        }

        // 3️⃣ Fallback: allocate without invoking any constructor (requires Unsafe).
        // This is a last‑resort technique and works on standard Oracle/OpenJDK JVMs.
        sun.misc.Unsafe unsafe = getUnsafe();
        JsonReader instance = (JsonReader) unsafe.allocateInstance(JsonReader.class);
        injectReader(instance, mockReader);
        return instance;
    }

    /** Injects {@code mockReader} into the private {@code input} field of {@code jsonReader}. */
    private void injectReader(JsonReader jsonReader, Reader mockReader) throws Exception {
        Field inputField = JsonReader.class.getDeclaredField("input");
        inputField.setAccessible(true);
        inputField.set(jsonReader, mockReader);
    }

    /** Returns a simple default value for the given type (used for constructor arguments). */
    private static Object defaultValueFor(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) return false;
        if (type == byte.class)    return (byte) 0;
        if (type == short.class)   return (short) 0;
        if (type == int.class)     return 0;
        if (type == long.class)    return 0L;
        if (type == char.class)    return '\0';
        if (type == float.class)   return 0f;
        if (type == double.class)  return 0d;
        // Should never reach here
        return null;
    }

    /** Retrieves the {@code Unsafe} instance via reflection. */
    private static sun.misc.Unsafe getUnsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }
}
