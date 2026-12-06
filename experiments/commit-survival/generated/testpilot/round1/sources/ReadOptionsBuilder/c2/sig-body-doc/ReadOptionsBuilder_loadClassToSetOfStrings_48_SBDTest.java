package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_48_SBDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // Prepare a fake definition map that the private loadMapDefinition method would return.
        Map<String, String> fakeDefinition = new LinkedHashMap<>();
        fakeDefinition.put("java.lang.String", "alpha,beta,gamma");
        fakeDefinition.put("java.util.ArrayList", "one,two");
        // Include a non‑existent class name to verify it is ignored.
        fakeDefinition.put("com.nonexistent.FooBar", "ignore,me");

        // Mock the static loadMapDefinition method to return our fake map.
        try (MockedStatic<ReadOptionsBuilder> mocked = Mockito.mockStatic(ReadOptionsBuilder.class)) {
            mocked.when(() -> ReadOptionsBuilder.loadMapDefinition(Mockito.anyString()))
                  .thenReturn(fakeDefinition);

            // Use reflection to access the package‑private static method loadClassToSetOfStrings.
            Method method = ReadOptionsBuilder.class.getDeclaredMethod(
                    "loadClassToSetOfStrings", String.class);
            method.setAccessible(true);

            // Invoke the method with any dummy file name (the name is irrelevant because we mocked the loader).
            @SuppressWarnings("unchecked")
            Map<Class<?>, Set<String>> result = (Map<Class<?>, Set<String>>)
                    method.invoke(null, "dummyFileName");

            // Verify that the map contains the expected classes.
            assertNotNull("Result map must not be null", result);
            assertEquals("Result map should contain exactly two valid classes", 2, result.size());

            // Verify entries for java.lang.String
            Class<?> stringClass = Class.forName("java.lang.String");
            assertTrue("Result should contain java.lang.String key", result.containsKey(stringClass));
            Set<String> stringSet = result.get(stringClass);
            assertNotNull(stringSet);
            assertEquals(3, stringSet.size());
            assertTrue(stringSet.contains("alpha"));
            assertTrue(stringSet.contains("beta"));
            assertTrue(stringSet.contains("gamma"));

            // Verify entries for java.util.ArrayList
            Class<?> arrayListClass = Class.forName("java.util.ArrayList");
            assertTrue("Result should contain java.util.ArrayList key", result.containsKey(arrayListClass));
            Set<String> arrayListSet = result.get(arrayListClass);
            assertNotNull(arrayListSet);
            assertEquals(2, arrayListSet.size());
            assertTrue(arrayListSet.contains("one"));
            assertTrue(arrayListSet.contains("two"));

            // Ensure the non‑existent class was ignored.
            try {
                Class<?> bogus = Class.forName("com.nonexistent.FooBar");
                // If the class somehow exists, we still expect it not to be in the map.
                assertFalse("Non‑existent class should not be present in the result map", result.containsKey(bogus));
            } catch (ClassNotFoundException ignored) {
                // Expected path – the class truly does not exist.
            }
        }
    }
}
