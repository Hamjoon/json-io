package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBDTest {

    @Test
    public void testGetDefaultReadOptions() throws Exception {
        // Obtain the default ReadOptions twice
        ReadOptions defaultFirst = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions defaultSecond = ReadOptionsBuilder.getDefaultReadOptions();

        // The default instance must never be null
        assertNotNull("Default ReadOptions should not be null", defaultFirst);

        // The default instance must be a singleton – the same object each call
        assertSame("Multiple calls to getDefaultReadOptions() must return the same instance",
                defaultFirst, defaultSecond);

        // Verify that all non‑static, non‑primitive fields are null by default.
        // This works regardless of the exact set of fields the library defines.
        for (Field field : ReadOptions.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue; // ignore static constants
            }
            if (field.getType().isPrimitive()) {
                continue; // primitives have default values (e.g., false, 0) – not part of “no‑customisation”
            }
            field.setAccessible(true);
            Object value = field.get(defaultFirst);
            assertNull("Field '" + field.getName() + "' should be null by default", value);
        }

        // The default options are intended to be immutable – there should be no public mutator methods.
        for (Method method : ReadOptions.class.getMethods()) {
            if (Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (method.getName().startsWith("set")) {
                fail("ReadOptions should be immutable, but found public mutator: " + method);
            }
        }
    }
}
