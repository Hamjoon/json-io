package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SDTest {

    @Test
    public void testGetDefaultReadOptions() throws Exception {
        // Obtain the default ReadOptions instance
        ReadOptions defaultOpts = ReadOptionsBuilder.getDefaultReadOptions();

        // The instance must not be null
        assertNotNull("Default ReadOptions should not be null", defaultOpts);

        // Subsequent calls must return the same (cached) instance
        ReadOptions secondCall = ReadOptionsBuilder.getDefaultReadOptions();
        assertSame("Default ReadOptions should be a singleton", defaultOpts, secondCall);

        // -----------------------------------------------------------------
        // Verify that the internal factories map is present and empty.
        // The field name may vary between library versions, so we first try
        // a public getter and, if that fails, fall back to searching for a
        // Map‑typed field via reflection.
        // -----------------------------------------------------------------
        Map<?, ?> factories = null;

        // 1) Try a conventional getter method (e.g., getFactories())
        try {
            Method getter = ReadOptions.class.getMethod("getFactories");
            Object result = getter.invoke(defaultOpts);
            if (result instanceof Map) {
                factories = (Map<?, ?>) result;
            }
        } catch (NoSuchMethodException ignored) {
            // method not present – continue to field search
        }

        // 2) If no getter, locate the first Map‑typed field
        if (factories == null) {
            for (Field f : ReadOptions.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    factories = (Map<?, ?>) f.get(defaultOpts);
                    break;
                }
            }
        }

        assertNotNull("Factories map should exist (via getter or field)", factories);
        assertTrue("Factories map should be empty for default options", factories.isEmpty());

        // -----------------------------------------------------------------
        // Verify that the injector field is null (no custom injector by default)
        // The field may not exist in some versions – in that case we simply
        // skip the assertion.
        // -----------------------------------------------------------------
        Object injector = null;
        try {
            Field injectorField = ReadOptions.class.getDeclaredField("injector");
            injectorField.setAccessible(true);
            injector = injectorField.get(defaultOpts);
        } catch (NoSuchFieldException ignored) {
            // field not present – nothing to assert
        }
        assertNull("Injector should be null for default options", injector);

        // -----------------------------------------------------------------
        // Verify that the field filter is null (no filtering by default)
        // Again, we tolerate the absence of the field.
        // -----------------------------------------------------------------
        Object fieldFilter = null;
        try {
            Field filterField = ReadOptions.class.getDeclaredField("fieldFilter");
            filterField.setAccessible(true);
            fieldFilter = filterField.get(defaultOpts);
        } catch (NoSuchFieldException ignored) {
            // field not present – nothing to assert
        }
        assertNull("FieldFilter should be null for default options", fieldFilter);
    }
}
