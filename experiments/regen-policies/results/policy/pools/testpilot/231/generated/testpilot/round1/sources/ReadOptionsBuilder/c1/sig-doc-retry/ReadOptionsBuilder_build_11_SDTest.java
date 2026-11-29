package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.RecordFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SDTest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the default builder configuration
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // The result must not be null
        assertNotNull("ReadOptions should not be null", options);

        // Verify that the default factories are present and of the expected type.
        // The ReadOptions class may expose them via getters rather than fields.
        assertFactoryInstance(options, "arrayFactory", ArrayFactory.class);
        assertFactoryInstance(options, "enumClassFactory", EnumClassFactory.class);
        assertFactoryInstance(options, "recordFactory", RecordFactory.class);
        assertFactoryInstance(options, "throwableFactory", ThrowableFactory.class);

        // Verify that the injector factory is present (it is created by default)
        Object injectorFactory = getValue(options, "injectorFactory");
        assertNotNull("injectorFactory should be non‑null by default", injectorFactory);

        // Verify that the field filter list is non‑null (it may be empty)
        Object fieldFilters = getValue(options, "fieldFilters");
        assertNotNull("fieldFilters list should be non‑null by default", fieldFilters);
    }

    /**
     * Helper that asserts a private field or getter on the ReadOptions instance is non‑null
     * and of the expected type.
     */
    private void assertFactoryInstance(ReadOptions options, String fieldName, Class<?> expectedType) throws Exception {
        Object factory = getValue(options, fieldName);
        assertNotNull(fieldName + " should be non‑null", factory);
        assertTrue(fieldName + " should be an instance of " + expectedType.getSimpleName(),
                expectedType.isInstance(factory));
    }

    /**
     * Retrieves the value of a private field or a public getter from the given object.
     * <p>
     * The method first tries to find a public getter named {@code getXxx()} (or {@code isXxx()}
     * for boolean types). If no such method exists, it falls back to direct field access via
     * reflection. This makes the test robust against implementation changes where the
     * factories are exposed via getters instead of fields.
     * </p>
     */
    private Object getValue(Object target, String fieldName) throws Exception {
        // Try getter first
        String capitalized = Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
        String[] getterNames = {"get" + capitalized, "is" + capitalized};

        for (String getterName : getterNames) {
            try {
                Method m = target.getClass().getMethod(getterName);
                return m.invoke(target);
            } catch (NoSuchMethodException ignored) {
                // continue searching
            }
        }

        // Fallback to direct field access (including private fields)
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException e) {
            // If the field does not exist, re‑throw a more helpful exception
            throw new NoSuchFieldException(
                    "Neither a getter nor a field named '" + fieldName + "' could be found on class "
                            + target.getClass().getName());
        }
    }
}
