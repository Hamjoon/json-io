package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SDTest {

    // Simple class used for the test – it has a non‑standard setter named "setValueCustom"
    public static class TestClass {
        private String value;

        // non‑standard setter (does not follow the usual "setValue" naming)
        public void setValueCustom(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Ensure the internal map does not already contain an entry for TestClass
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_SETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);
        assertFalse("Map should not contain TestClass before the call", permanentMap.containsKey(TestClass.class));

        // Add a non‑standard setter mapping for TestClass
        ReadOptionsBuilder.addPermanentNonStandardSetter(TestClass.class, "value", "setValueCustom");

        // Verify that the mapping was stored correctly
        assertTrue("Map should now contain TestClass after the call", permanentMap.containsKey(TestClass.class));
        Map<String, String> fieldMap = permanentMap.get(TestClass.class);
        assertNotNull("Inner field map must not be null", fieldMap);
        assertEquals("Alias for field 'value' must be 'setValueCustom'", "setValueCustom", fieldMap.get("value"));

        // Adding a second alias for the same field should overwrite the previous one
        ReadOptionsBuilder.addPermanentNonStandardSetter(TestClass.class, "value", "setValueAlt");
        assertEquals("Alias should be overwritten with the new method name",
                "setValueAlt", permanentMap.get(TestClass.class).get("value"));
    }
}
