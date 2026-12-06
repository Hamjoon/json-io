package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SBDUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a WriteOptions instance using the builder.
        WriteOptions options = new WriteOptionsBuilder().build();

        // Helper to assert that a map field is unmodifiable.
        // It uses reflection to obtain the private map field from WriteOptions,
        // checks that it is initially empty (the builder did not add anything),
        // and then attempts a put operation which must throw UnsupportedOperationException.
        assertUnmodifiableMap(options, "fieldFilters");
        assertUnmodifiableMap(options, "methodFilters");
        assertUnmodifiableMap(options, "accessorFactories");
        assertUnmodifiableMap(options, "customOptions");
        assertUnmodifiableMap(options, "includedFieldNames");
        assertUnmodifiableMap(options, "excludedFieldNames");
        assertUnmodifiableMap(options, "nonStandardGetters");
        assertUnmodifiableMap(options, "aliasTypeNames");
        assertUnmodifiableMap(options, "customWrittenClasses");
        assertUnmodifiableMap(options, "notCustomWrittenClasses");
        assertUnmodifiableMap(options, "nonRefClasses");
    }

    /**
     * Uses reflection to obtain a map field from the WriteOptions instance and verifies that it is
     * unmodifiable by attempting to add an entry.
     *
     * @param options   the WriteOptions instance returned by the builder
     * @param fieldName the name of the private map field inside WriteOptions
     * @throws Exception if reflection fails
     */
    private void assertUnmodifiableMap(WriteOptions options, String fieldName) throws Exception {
        Field f = options.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) f.get(options);
        // The map should be non‑null.
        assertNotNull("Map field '" + fieldName + "' should not be null", map);
        // It may be empty (builder did not set any values), but it must be unmodifiable.
        try {
            map.put(new Object(), new Object());
            fail("Expected UnsupportedOperationException when modifying map field '" + fieldName + "'");
        } catch (UnsupportedOperationException expected) {
            // Expected outcome – the map is unmodifiable.
        }
    }
}
