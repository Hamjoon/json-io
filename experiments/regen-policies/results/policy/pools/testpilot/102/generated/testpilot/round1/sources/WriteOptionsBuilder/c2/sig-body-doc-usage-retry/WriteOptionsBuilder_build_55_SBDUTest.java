package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SBDUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a WriteOptions instance with the default builder (no custom configuration)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // Verify that all collection‑type fields are unmodifiable after build().
        // The WriteOptions implementation uses a mixture of Map and Set (or ClassValueMap/Set)
        // which are exposed as Map or Set via reflection.
        Class<?> optClass = options.getClass();

        // Map fields that should be unmodifiable
        String[] mapFieldNames = {
                "fieldFilters",
                "methodFilters",
                "accessorFactories",
                "customOptions",
                "aliasTypeNames"
        };

        for (String fieldName : mapFieldNames) {
            Field f = optClass.getDeclaredField(fieldName);
            f.setAccessible(true);
            Object mapObj = f.get(options);

            // The builder may leave a map as null when no entries were added.
            // In that case the field is considered “unmodifiable” by virtue of being absent.
            if (mapObj == null) {
                continue;
            }

            assertTrue("Field '" + fieldName + "' should be a Map", mapObj instanceof Map);
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) mapObj;
            try {
                map.put(new Object(), new Object());
                fail("Map field '" + fieldName + "' is expected to be unmodifiable");
            } catch (UnsupportedOperationException expected) {
                // expected – the map is sealed
            }
        }

        // Set fields that should be unmodifiable
        String[] setFieldNames = {
                "includedFieldNames",
                "nonStandardGetters",
                "notCustomWrittenClasses",
                "nonRefClasses",
                "excludedFieldNames"
        };

        for (String fieldName : setFieldNames) {
            Field f = optClass.getDeclaredField(fieldName);
            f.setAccessible(true);
            Object setObj = f.get(options);

            // As with maps, a null set simply means the option was never configured.
            if (setObj == null) {
                continue;
            }

            assertTrue("Field '" + fieldName + "' should be a Set", setObj instanceof Set);
            @SuppressWarnings("unchecked")
            Set<Object> set = (Set<Object>) setObj;
            try {
                set.add(new Object());
                fail("Set field '" + fieldName + "' is expected to be unmodifiable");
            } catch (UnsupportedOperationException expected) {
                // expected – the set is sealed
            }
        }
    }
}
