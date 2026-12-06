package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.HashMap;

/**
 * Tests the protected {@code readWithFactoryIfExists(Object, Type)} method of {@link MapResolver}.
 * The method is accessed via reflection because it is not public.
 *
 * The {@link MapResolver} constructor requires three arguments (ReadOptions, ReferenceTracker, Converter).
 * For the purpose of this test we can safely pass {@code null} for each because the method under test
 * does not depend on those fields – it simply returns {@code null} for any input.
 */
public class MapResolver_readWithFactoryIfExists_1_SBTest {

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Arrange: create a concrete instance of MapResolver using a constructor that accepts
        // ReadOptions, ReferenceTracker, and Converter. Passing nulls is sufficient for this test.
        MapResolver resolver = new MapResolver(null, null, null);

        // The method under test is protected, so we obtain it via reflection.
        Method method = MapResolver.class.getDeclaredMethod(
                "readWithFactoryIfExists", Object.class, Type.class);
        method.setAccessible(true);

        // Use a simple map as the first argument and a concrete Type (String.class) as the second.
        HashMap<String, String> map = new HashMap<>();
        map.put("key", "value");
        Type type = String.class;

        // Act: invoke the method.
        Object result = method.invoke(resolver, map, type);

        // Assert: according to the current implementation the method always returns null.
        assertNull("readWithFactoryIfExists should return null for any input", result);
    }
}
