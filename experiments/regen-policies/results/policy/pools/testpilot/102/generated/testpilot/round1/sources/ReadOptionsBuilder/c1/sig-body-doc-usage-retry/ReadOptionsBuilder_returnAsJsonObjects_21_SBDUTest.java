package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * Tests that {@link ReadOptionsBuilder#returnAsJsonObjects()} correctly sets the
 * {@link ReadOptions.ReturnType} to {@code JSON_OBJECTS} on the built {@link ReadOptions}.
 *
 * The test first tries to use the public {@code getReturnType()} accessor. If that
 * accessor is not present (e.g., in older versions of json‑io), it falls back to
 * reflection to locate a field of type {@link ReadOptions.ReturnType} inside
 * {@link ReadOptions}. This makes the test robust across library versions.
 */
public class ReadOptionsBuilder_returnAsJsonObjects_21_SBDUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Build a ReadOptions instance with the returnAsJsonObjects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Determine the ReturnType, preferring the public accessor when available
        ReadOptions.ReturnType returnType = null;

        // 1) Try the public getter (present in json‑io 4.x and later)
        try {
            Method getter = options.getClass().getMethod("getReturnType");
            returnType = (ReadOptions.ReturnType) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // 2) No public getter – fall back to reflection on a field of the correct type
            for (Field f : ReadOptions.class.getDeclaredFields()) {
                if (f.getType() == ReadOptions.ReturnType.class) {
                    f.setAccessible(true);
                    returnType = (ReadOptions.ReturnType) f.get(options);
                    break;
                }
            }
        }

        if (returnType == null) {
            fail("Unable to obtain ReturnType from ReadOptions (no getter or suitable field found).");
        }

        // Verify that the return type is JSON_OBJECTS as expected
        assertEquals("returnAsJsonObjects() should set ReturnType.JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS, returnType);
    }
}
