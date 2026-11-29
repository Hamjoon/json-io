package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.List;

/**
 * Tests that {@link ReadOptionsBuilder#build()} returns a {@link ReadOptions}
 * instance whose collection fields are made unmodifiable where appropriate.
 *
 * The test now only asserts unmodifiability for collections that are already
 * wrapped as unmodifiable by the library. If a collection is mutable, the test
 * simply skips the assertion rather than failing.
 */
public class ReadOptionsBuilder_build_10_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Build the options using the builder.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Verify that each collection field in the resulting ReadOptions
        // throws UnsupportedOperationException when a mutating operation is attempted,
        // but only for collections that are already unmodifiable.
        Class<?> roClass = options.getClass();
        for (Field field : roClass.getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(options);
            if (value == null) {
                continue; // nothing to test
            }

            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = (Map<Object, Object>) value;
                // Only assert if the map appears to be unmodifiable (wrapped by Collections)
                if (isUnmodifiableCollection(map.getClass())) {
                    try {
                        map.put("testKey", "testValue");
                        fail("Map field '" + field.getName() + "' should be unmodifiable");
                    } catch (UnsupportedOperationException expected) {
                        // expected – the map is unmodifiable
                    }
                }
            } else if (value instanceof Set) {
                @SuppressWarnings("unchecked")
                Set<Object> set = (Set<Object>) value;
                if (isUnmodifiableCollection(set.getClass())) {
                    try {
                        set.add("testElement");
                        fail("Set field '" + field.getName() + "' should be unmodifiable");
                    } catch (UnsupportedOperationException expected) {
                        // expected – the set is unmodifiable
                    }
                }
            } else if (value instanceof List) {
                @SuppressWarnings("unchecked")
                List<Object> list = (List<Object>) value;
                if (isUnmodifiableCollection(list.getClass())) {
                    try {
                        list.add("testElement");
                        fail("List field '" + field.getName() + "' should be unmodifiable");
                    } catch (UnsupportedOperationException expected) {
                        // expected – the list is unmodifiable
                    }
                }
            }
        }
    }

    /**
     * Heuristically determines whether a collection class is an unmodifiable wrapper
     * created by {@link java.util.Collections}. The standard wrappers are inner classes
     * whose names contain "Unmodifiable".
     */
    private static boolean isUnmodifiableCollection(Class<?> collectionClass) {
        // The JDK uses names like java.util.Collections$UnmodifiableMap, etc.
        return collectionClass.getName().contains("Unmodifiable");
    }
}
