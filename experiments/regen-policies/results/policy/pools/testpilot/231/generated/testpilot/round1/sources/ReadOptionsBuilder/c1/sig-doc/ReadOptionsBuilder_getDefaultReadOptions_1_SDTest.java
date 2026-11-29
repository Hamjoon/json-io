package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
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

        // Verify that the internal factories map is present and empty
        Field factoriesField = ReadOptions.class.getDeclaredField("factories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> factories = (Map<?, ?>) factoriesField.get(defaultOpts);
        assertNotNull("Factories map should exist", factories);
        assertTrue("Factories map should be empty for default options", factories.isEmpty());

        // Verify that the injector field is null (no custom injector by default)
        Field injectorField = ReadOptions.class.getDeclaredField("injector");
        injectorField.setAccessible(true);
        Object injector = injectorField.get(defaultOpts);
        assertNull("Injector should be null for default options", injector);

        // Verify that the field filter is null (no filtering by default)
        Field fieldFilterField = ReadOptions.class.getDeclaredField("fieldFilter");
        fieldFilterField.setAccessible(true);
        Object fieldFilter = fieldFilterField.get(defaultOpts);
        assertNull("FieldFilter should be null for default options", fieldFilter);
    }
}
