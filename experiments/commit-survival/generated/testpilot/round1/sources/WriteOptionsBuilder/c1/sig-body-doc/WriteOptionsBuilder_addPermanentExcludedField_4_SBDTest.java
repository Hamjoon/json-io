package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SBDTest {

    /**
     * Simple class used for testing the permanent exclusion of a field.
     */
    public static class Sample {
        public String excludedField;
        public String includedField;
    }

    /**
     * Retrieves the private static {@code BASE_EXCLUDED_FIELD_NAMES} map from {@link WriteOptionsBuilder}
     * via reflection. The map holds the permanent excluded field names per class.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Set<String>> getBaseExcludedMap() throws Exception {
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        f.setAccessible(true);
        return (Map<Class<?>, Set<String>>) f.get(null);
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        Class<?> clazz = Sample.class;
        String fieldName = "excludedField";

        // Ensure a clean state before the test runs
        Map<Class<?>, Set<String>> baseMap = getBaseExcludedMap();
        if (baseMap.containsKey(clazz)) {
            baseMap.get(clazz).remove(fieldName);
            if (baseMap.get(clazz).isEmpty()) {
                baseMap.remove(clazz);
            }
        }

        // Call the method under test
        WriteOptionsBuilder.addPermanentExcludedField(clazz, fieldName);

        // Verify that the internal map now contains the class and the field name
        assertTrue("BASE_EXCLUDED_FIELD_NAMES should contain the class after addition",
                baseMap.containsKey(clazz));
        assertTrue("The set of excluded fields for the class should contain the field name",
                baseMap.get(clazz).contains(fieldName));

        // Clean up to avoid side‑effects for other tests
        baseMap.get(clazz).remove(fieldName);
        if (baseMap.get(clazz).isEmpty()) {
            baseMap.remove(clazz);
        }
    }
}
