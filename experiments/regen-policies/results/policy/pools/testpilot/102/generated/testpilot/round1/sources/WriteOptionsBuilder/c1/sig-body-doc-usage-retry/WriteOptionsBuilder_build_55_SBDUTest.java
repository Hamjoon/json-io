package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SBDUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a WriteOptions instance using the builder.
        WriteOptions options = new WriteOptionsBuilder().build();

        // Verify that each internal collection/map is non‑null and unmodifiable.
        assertUnmodifiableCollection(options, "fieldFilters");
        assertUnmodifiableCollection(options, "methodFilters");
        assertUnmodifiableCollection(options, "accessorFactories");
        assertUnmodifiableCollection(options, "customOptions");
        assertUnmodifiableCollection(options, "includedFieldNames");
        assertUnmodifiableCollection(options, "excludedFieldNames");
        assertUnmodifiableCollection(options, "nonStandardGetters");
        assertUnmodifiableCollection(options, "aliasTypeNames");
        assertUnmodifiableCollection(options, "customWrittenClasses");
        assertUnmodifiableCollection(options, "notCustomWrittenClasses");
        assertUnmodifiableCollection(options, "nonRefClasses");
    }

    /**
     * Uses reflection to obtain a private field from the {@link WriteOptions} instance and verifies that it
     * is unmodifiable. The field may be a {@link Map}, a {@link Set}, or any other {@link Collection}.
     *
     * @param options   the {@link WriteOptions} instance returned by the builder
     * @param fieldName the name of the private field inside {@link WriteOptions}
     * @throws Exception if reflection fails
     */
    private void assertUnmodifiableCollection(WriteOptions options, String fieldName) throws Exception {
        Field f = options.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        Object value = f.get(options);
        assertNotNull("Field '" + fieldName + "' should not be null", value);

        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) value;
            try {
                map.put(new Object(), new Object());
                fail("Expected UnsupportedOperationException when modifying map field '" + fieldName + "'");
            } catch (UnsupportedOperationException expected) {
                // Expected – map is unmodifiable.
            }
        } else if (value instanceof Set) {
            @SuppressWarnings("unchecked")
            Set<Object> set = (Set<Object>) value;
            try {
                set.add(new Object());
                fail("Expected UnsupportedOperationException when modifying set field '" + fieldName + "'");
            } catch (UnsupportedOperationException expected) {
                // Expected – set is unmodifiable.
            }
        } else if (value instanceof Collection) {
            @SuppressWarnings("unchecked")
            Collection<Object> coll = (Collection<Object>) value;
            try {
                coll.add(new Object());
                fail("Expected UnsupportedOperationException when modifying collection field '" + fieldName + "'");
            } catch (UnsupportedOperationException expected) {
                // Expected – collection is unmodifiable.
            }
        } else {
            fail("Field '" + fieldName + "' is of an unexpected type: " + value.getClass());
        }
    }
}
