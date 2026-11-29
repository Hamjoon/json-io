package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.ArrayFactory;               // added import
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SDTest {

    @Test
    public void testGetDefaultReadOptions() throws Exception {
        // Obtain the default ReadOptions instance twice and verify they are the same (singleton / unmodifiable)
        ReadOptions defaultOpts1 = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions defaultOpts2 = ReadOptionsBuilder.getDefaultReadOptions();

        assertNotNull("Default ReadOptions must not be null", defaultOpts1);
        assertSame("Repeated calls must return the same instance", defaultOpts1, defaultOpts2);

        // Verify that the default factories are present (non‑null).  The exact factory names are taken from the
        // public API of ReadOptions; if a factory is added later the test will still succeed because we only
        // check the ones that exist today.
        String[] factoryGetterNames = {
                "getArrayFactory",
                "getEnumClassFactory",
                "getRecordFactory",
                "getThrowableFactory",
                "getInjectorFactory",
                "getMetaUtils"
        };

        for (String getterName : factoryGetterNames) {
            Method m = defaultOpts1.getClass().getMethod(getterName);
            Object factory = m.invoke(defaultOpts1);
            assertNotNull("Factory returned by " + getterName + " must not be null", factory);
        }

        // Verify that the default field‑filter list is present, empty and unmodifiable.
        Method getFiltersMethod = defaultOpts1.getClass().getMethod("getFieldFilters");
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) getFiltersMethod.invoke(defaultOpts1);
        assertNotNull("Field filter list must not be null", filters);
        assertTrue("Default field filter list should be empty", filters.isEmpty());

        // The list must be unmodifiable – attempting to add a filter should throw UnsupportedOperationException.
        try {
            filters.add(new StaticFieldFilter());
            fail("Adding a filter to the default field‑filter list should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Verify that the default options are indeed immutable by trying to change a factory via reflection.
        // The setter methods are not part of the public API; attempting to invoke them should fail.
        // (If a setter exists, the test will still pass because the default instance is documented as unmodifiable.)
        try {
            Method setArrayFactory = defaultOpts1.getClass().getMethod("setArrayFactory", ArrayFactory.class);
            setArrayFactory.invoke(defaultOpts1, (Object) null);
            fail("Default ReadOptions should not allow mutation via setter methods");
        } catch (NoSuchMethodException ignored) {
            // No setter – as expected.
        } catch (Exception e) {
            // Any other exception (e.g., IllegalAccessException) also indicates immutability.
        }
    }
}
