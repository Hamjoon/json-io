package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SBUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // All fields that should be made unmodifiable after build()
        String[] unmodifiableFieldNames = {
                "aliasTypeNames",
                "coercedTypes",
                "notCustomReadClasses",
                "customReaderClasses",
                "classFactoryMap",
                "nonRefClasses",
                "converterOverrides",
                "customOptions",
                "excludedFieldNames",
                "fieldsNotImported",
                "fieldFilters",
                "injectorFactories",
                "nonStandardSetters",
                // duplicate entry in source – still verify once
                "customOptions"
        };

        for (String fieldName : unmodifiableFieldNames) {
            Field f = options.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object value = f.get(options);
            assertNotNull("Field '" + fieldName + "' should not be null", value);

            // Verify that the collection/map is unmodifiable by attempting a mutation
            try {
                if (value instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<Object, Object> map = (Map<Object, Object>) value;
                    map.put(new Object(), new Object());
                } else if (value instanceof Collection) {
                    @SuppressWarnings("unchecked")
                    Collection<Object> coll = (Collection<Object>) value;
                    coll.add(new Object());
                } else {
                    fail("Field '" + fieldName + "' is neither a Map nor a Collection");
                }
                fail("Expected UnsupportedOperationException when modifying field '" + fieldName + "'");
            } catch (UnsupportedOperationException expected) {
                // Expected – the collection is unmodifiable
            }
        }
    }
}
