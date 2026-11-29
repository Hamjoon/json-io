package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;

/**
 * Tests that {@link WriteOptionsBuilder#build()} returns a {@link WriteOptions}
 * instance whose collection fields are made unmodifiable.
 */
public class WriteOptionsBuilder_build_55_SBDUTest {

    @Test
    public void testBuild() throws Exception {
        // Build the options without setting any custom values.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // Map fields that should be unmodifiable after build().
        String[] mapFields = {
                "includedFieldNames",
                "nonStandardGetters",
                "aliasTypeNames",
                "excludedFieldNames",
                "fieldFilters",
                "methodFilters",
                "accessorFactories",
                "customWrittenClasses",
                "customOptions"
        };

        // Set fields that should be unmodifiable after build().
        String[] setFields = {
                "notCustomWrittenClasses",
                "nonRefClasses"
        };

        // Verify each map throws UnsupportedOperationException on mutation.
        for (String fieldName : mapFields) {
            java.lang.reflect.Field f = options.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object value = f.get(options);
            assertTrue("Field '" + fieldName + "' should be a Map", value instanceof Map);
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) value;
            try {
                map.put("testKey", "testValue");
                fail("Expected UnsupportedOperationException when modifying map field '" + fieldName + "'");
            } catch (UnsupportedOperationException expected) {
                // expected – the map is unmodifiable
            }
        }

        // Verify each set throws UnsupportedOperationException on mutation.
        for (String fieldName : setFields) {
            java.lang.reflect.Field f = options.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object value = f.get(options);
            assertTrue("Field '" + fieldName + "' should be a Set", value instanceof Set);
            @SuppressWarnings("unchecked")
            Set<Object> set = (Set<Object>) value;
            try {
                set.add("testValue");
                fail("Expected UnsupportedOperationException when modifying set field '" + fieldName + "'");
            } catch (UnsupportedOperationException expected) {
                // expected – the set is unmodifiable
            }
        }
    }
}
