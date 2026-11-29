package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.util.Map;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_STest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default read options
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();

        // Basic sanity checks
        assertNotNull("Default ReadOptions must not be null", options);

        // Verify that the boolean flags are set to their documented defaults
        // The ReadOptions class in this version exposes the flags via plain‑named
        // getter methods (e.g. useMaps()) rather than the JavaBean “isX” style.
        assertTrue("useMaps should be true by default", options.useMaps());
        assertTrue("useProxies should be true by default", options.useProxies());
        assertTrue("useEnumNames should be true by default", options.useEnumNames());
        assertFalse("useEnumOrdinal should be false by default", options.useEnumOrdinal());
        assertTrue("useConstructor should be true by default", options.useConstructor());
        assertTrue("useSetters should be true by default", options.useSetters());
        assertFalse("useGetters should be false by default", options.useGetters());
        assertTrue("useFields should be true by default", options.useFields());
        assertTrue("useClassLoader should be true by default", options.useClassLoader());
        assertTrue("useClassCache should be true by default", options.useClassCache());
        assertTrue("useClassName should be true by default", options.useClassName());
        assertTrue("useClassNameAsKey should be true by default", options.useClassNameAsKey());

        // Verify that the default factories map is populated with the core factories
        Map<Class<?>, Object> factories = options.getFactories();
        assertNotNull("Factories map must not be null", factories);
        assertFalse("Factories map should contain entries", factories.isEmpty());

        // The presence of the core factories is enough for a robust default‑options test
        assertTrue("ArrayFactory should be registered by default",
                factories.values().stream().anyMatch(v -> v instanceof ArrayFactory));
        assertTrue("ConvertableFactory should be registered by default",
                factories.values().stream().anyMatch(v -> v instanceof ConvertableFactory));
        assertTrue("EnumClassFactory should be registered by default",
                factories.values().stream().anyMatch(v -> v instanceof EnumClassFactory));
        assertTrue("ThrowableFactory should be registered by default",
                factories.values().stream().anyMatch(v -> v instanceof ThrowableFactory));

        // Verify that the default field filters list is populated with the core filters
        List<Object> fieldFilters = options.getFieldFilters();
        assertNotNull("Field filters list must not be null", fieldFilters);
        assertFalse("Field filters list should contain entries", fieldFilters.isEmpty());

        assertTrue("EnumFieldFilter should be present by default",
                fieldFilters.stream().anyMatch(f -> f instanceof EnumFieldFilter));
        assertTrue("StaticFieldFilter should be present by default",
                fieldFilters.stream().anyMatch(f -> f instanceof StaticFieldFilter));
    }
}
