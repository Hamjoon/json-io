package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBDTest {

    @Test
    public void testLoadClassToSetOfStrings() {
        // Prepare a fake definition map that the private static loadMapDefinition method would normally read.
        Map<String, String> fakeDefinition = new HashMap<>();
        fakeDefinition.put("java.lang.String", "alpha,beta,gamma");
        fakeDefinition.put("java.util.List", "first,second");
        // Include a non‑existent class name to verify it is ignored.
        fakeDefinition.put("non.existent.Class", "ignore,me");

        // Mock the static loadMapDefinition method to return our fake map.
        try (MockedStatic<ReadOptionsBuilder> mocked = Mockito.mockStatic(ReadOptionsBuilder.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> ReadOptionsBuilder.loadMapDefinition(Mockito.anyString()))
                  .thenReturn(fakeDefinition);

            // Call the method under test.
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("anyFileName");

            // Verify that the map contains the expected classes.
            assertEquals(2, result.size());

            // Verify entries for java.lang.String
            Class<?> stringClass = Class.forName("java.lang.String");
            assertTrue(result.containsKey(stringClass));
            Set<String> stringSet = result.get(stringClass);
            assertEquals(3, stringSet.size());
            assertTrue(stringSet.contains("alpha"));
            assertTrue(stringSet.contains("beta"));
            assertTrue(stringSet.contains("gamma"));

            // Verify entries for java.util.List
            Class<?> listClass = Class.forName("java.util.List");
            assertTrue(result.containsKey(listClass));
            Set<String> listSet = result.get(listClass);
            assertEquals(2, listSet.size());
            assertTrue(listSet.contains("first"));
            assertTrue(listSet.contains("second"));

            // Verify that the non‑existent class was ignored.
            try {
                Class<?> bogus = Class.forName("non.existent.Class");
                // If the class somehow exists, ensure it is not in the result.
                assertFalse(result.containsKey(bogus));
            } catch (ClassNotFoundException ignored) {
                // Expected – the class does not exist, so nothing to assert.
            }
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }
}
