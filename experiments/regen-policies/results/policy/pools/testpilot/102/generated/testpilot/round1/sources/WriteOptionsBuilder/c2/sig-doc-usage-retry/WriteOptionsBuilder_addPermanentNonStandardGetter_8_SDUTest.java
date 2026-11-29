package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SDUTest {

    /**
     * Simple bean used for the test. It contains a method that does NOT follow the
     * standard JavaBean getter naming convention.
     */
    public static class TestBean {
        private final int value = 42;

        // non‑standard getter – not called “getValue”
        public int getValueCustom() {
            return value;
        }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // 1.  Invoke the method under test
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(
                TestBean.class,
                "value",
                "getValueCustom");

        // -----------------------------------------------------------------
        // 2.  Locate the private static map that stores the permanent
        //     non‑standard getters.  The exact field name is an
        //     implementation detail, therefore we locate it by type and a
        //     name hint (contains "nonStandard").
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                // Prefer the field that clearly refers to non‑standard getters
                if (f.getName().toLowerCase().contains("nonstandard")) {
                    mapField = f;
                    break;
                }
                // Fallback – keep the first static Map we encounter
                if (mapField == null) {
                    mapField = f;
                }
            }
        }
        assertNotNull("Could not locate the static Map field inside WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // -----------------------------------------------------------------
        // 3.  Verify that the map now contains an entry for TestBean with the
        //     expected field‑to‑method mapping.
        // -----------------------------------------------------------------
        assertTrue("Permanent map should contain the TestBean class",
                permanentMap.containsKey(TestBean.class));

        Map<String, String> fieldMap = permanentMap.get(TestBean.class);
        assertNotNull("Field map for TestBean should not be null", fieldMap);
        assertEquals("Method name for field 'value' should be 'getValueCustom'",
                "getValueCustom", fieldMap.get("value"));

        // -----------------------------------------------------------------
        // 4.  Clean‑up: remove the entry so that other tests are not affected.
        // -----------------------------------------------------------------
        fieldMap.remove("value");
        if (fieldMap.isEmpty()) {
            permanentMap.remove(TestBean.class);
        }
    }
}
