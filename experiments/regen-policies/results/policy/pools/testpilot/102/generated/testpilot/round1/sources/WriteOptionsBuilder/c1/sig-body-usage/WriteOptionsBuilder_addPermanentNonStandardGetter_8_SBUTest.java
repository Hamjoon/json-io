package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // ------------------------------------------------------------
        // Arrange – pick a class that is unlikely to be used elsewhere
        // ------------------------------------------------------------
        Class<?> targetClass = java.time.Instant.class;
        String fieldName1 = "testField1";
        String methodName1 = "testMethod1";

        // Ensure the static map is clean for the target class before we start
        clearBaseNonStandardGettersFor(targetClass);

        // ------------------------------------------------------------
        // Act – add a permanent non‑standard getter
        // ------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(targetClass, fieldName1, methodName1);

        // ------------------------------------------------------------
        // Assert – the internal map contains the expected entry
        // ------------------------------------------------------------
        Map<Class<?>, Map<String, String>> baseMap = getBaseNonStandardGettersMap();

        // The outer map must contain an entry for the target class
        assertTrue("BASE_NONSTANDARD_GETTERS should contain the target class",
                baseMap.containsKey(targetClass));

        // The inner map must contain the field → method mapping we added
        Map<String, String> inner = baseMap.get(targetClass);
        assertNotNull("Inner map for target class must not be null", inner);
        assertEquals("Method name for the added field is incorrect",
                methodName1, inner.get(fieldName1));

        // ------------------------------------------------------------
        // Act – add a second getter for the same class and verify both exist
        // ------------------------------------------------------------
        String fieldName2 = "testField2";
        String methodName2 = "testMethod2";
        WriteOptionsBuilder.addPermanentNonStandardGetter(targetClass, fieldName2, methodName2);

        // Re‑fetch the inner map (it is the same instance, but we read again for clarity)
        inner = baseMap.get(targetClass);
        assertEquals("First field mapping was lost after adding second", methodName1, inner.get(fieldName1));
        assertEquals("Second field mapping is incorrect", methodName2, inner.get(fieldName2));

        // ------------------------------------------------------------
        // Clean‑up – remove the test entries so other tests are not affected
        // ------------------------------------------------------------
        clearBaseNonStandardGettersFor(targetClass);
    }

    /**
     * Uses reflection to obtain the private static field {@code BASE_NONSTANDARD_GETTERS}
     * from {@link WriteOptionsBuilder}.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Map<String, String>> getBaseNonStandardGettersMap() throws Exception {
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        f.setAccessible(true);
        return (Map<Class<?>, Map<String, String>>) f.get(null);
    }

    /**
     * Removes any entry for the supplied class from the internal map.
     */
    private static void clearBaseNonStandardGettersFor(Class<?> clazz) throws Exception {
        Map<Class<?>, Map<String, String>> baseMap = getBaseNonStandardGettersMap();
        baseMap.remove(clazz);
    }
}
