package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.RecordFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import org.junit.Test;

import java.lang.reflect.Field;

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
        // The ReadOptions class stores these factories in private fields; we access them via reflection.
        assertFactoryInstance(options, "arrayFactory", ArrayFactory.class);
        assertFactoryInstance(options, "enumClassFactory", EnumClassFactory.class);
        assertFactoryInstance(options, "recordFactory", RecordFactory.class);
        assertFactoryInstance(options, "throwableFactory", ThrowableFactory.class);

        // Verify that the injector factory is present (it is created by default)
        Object injectorFactory = getPrivateField(options, "injectorFactory");
        assertNotNull("injectorFactory should be non‑null by default", injectorFactory);

        // Verify that the field filter list is non‑null (it may be empty)
        Object fieldFilters = getPrivateField(options, "fieldFilters");
        assertNotNull("fieldFilters list should be non‑null by default", fieldFilters);
    }

    /**
     * Helper that asserts a private field on the ReadOptions instance is non‑null and of the expected type.
     */
    private void assertFactoryInstance(ReadOptions options, String fieldName, Class<?> expectedType) throws Exception {
        Object factory = getPrivateField(options, fieldName);
        assertNotNull(fieldName + " should be non‑null", factory);
        assertTrue(fieldName + " should be an instance of " + expectedType.getSimpleName(),
                expectedType.isInstance(factory));
    }

    /**
     * Retrieves the value of a private field from the given object using reflection.
     */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
