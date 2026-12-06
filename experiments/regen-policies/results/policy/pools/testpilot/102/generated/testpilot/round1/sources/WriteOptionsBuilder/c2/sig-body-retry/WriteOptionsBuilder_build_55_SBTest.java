package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Build the WriteOptions instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // -----------------------------------------------------------------
        // Verify that the internal collections are made unmodifiable.
        // The WriteOptions class stores its mutable state in a number of
        // fields (aliasTypeNames, fieldFilters, methodFilters, etc.).
        // After build() each of those fields must be wrapped with an
        // unmodifiable view.  Trying to modify them should therefore throw
        // UnsupportedOperationException.
        // -----------------------------------------------------------------

        // aliasTypeNames – Map<String,String>
        assertUnmodifiableMap(options, "aliasTypeNames");

        // fieldFilters – Map<Class<?>, FieldFilter>
        assertUnmodifiableMap(options, "fieldFilters");

        // methodFilters – Map<Class<?>, MethodFilter>
        assertUnmodifiableMap(options, "methodFilters");

        // accessorFactories – Map<Class<?>, AccessorFactory>
        assertUnmodifiableMap(options, "accessorFactories");

        // customOptions – Map<String,Object>
        assertUnmodifiableMap(options, "customOptions");

        // -----------------------------------------------------------------
        // Verify that the caches have been cleared.  WriteOptions contains a
        // private field named "caches" (type java.util.Map).  After build()
        // this map must be empty.
        // -----------------------------------------------------------------
        Field cachesField = getFieldRecursive(WriteOptions.class, "caches");
        cachesField.setAccessible(true);
        Object cachesObj = cachesField.get(options);
        assertTrue("caches should be a Map", cachesObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Object> caches = (Map<Object, Object>) cachesObj;
        assertTrue("caches must be cleared after build()", caches.isEmpty());
    }

    /**
     * Helper that checks a named Map field of WriteOptions is unmodifiable.
     *
     * @param options   the WriteOptions instance returned by the builder
     * @param fieldName the exact name of the field inside WriteOptions
     * @throws Exception if reflection fails
     */
    private void assertUnmodifiableMap(WriteOptions options, String fieldName) throws Exception {
        Field f = getFieldRecursive(WriteOptions.class, fieldName);
        f.setAccessible(true);
        Object mapObj = f.get(options);
        assertNotNull("Field '" + fieldName + "' should not be null", mapObj);
        assertTrue("Field '" + fieldName + "' should be a Map", mapObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) mapObj;

        try {
            map.put(new Object(), new Object());
            fail("Map field '" + fieldName + "' should be unmodifiable (expected UnsupportedOperationException)");
        } catch (UnsupportedOperationException expected) {
            // expected – the map is correctly unmodifiable
        }
    }

    /**
     * Walks the class hierarchy to find a declared field with the given name.
     *
     * @param clazz     the class to start the search from
     * @param fieldName the name of the field to locate
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field getFieldRecursive(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz.getName());
    }
}
