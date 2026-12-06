package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.HashMap;

/**
 * Tests the protected {@code readWithFactoryIfExists(Object, Type)} method of {@link MapResolver}.
 * The method is accessed via reflection because it is not public.
 */
public class MapResolver_readWithFactoryIfExists_1_SBTest {

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Arrange: create a concrete instance of MapResolver (it is not abstract in the library)
        MapResolver resolver = new MapResolver();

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
