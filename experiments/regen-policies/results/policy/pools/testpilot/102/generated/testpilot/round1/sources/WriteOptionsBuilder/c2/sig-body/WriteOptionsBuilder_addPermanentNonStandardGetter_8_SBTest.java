package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBTest {

    // Simple bean used only for the test
    private static class TestBean {
        private String myField;
        private String other;

        public String getMyField() { return myField; }
        public String getOther()   { return other; }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Invoke the method under test
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(TestBean.class, "myField", "getMyField");
        WriteOptionsBuilder.addPermanentNonStandardGetter(TestBean.class, "other",   "getOther");

        // -----------------------------------------------------------------
        // 2. Reach into the private static map to verify the side‑effect
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentMap<Class<?>, Map<String, String>>) mapField.get(null);

        // The map must contain an entry for TestBean
        assertTrue("BASE_NONSTANDARD_GETTERS should contain TestBean entry", baseMap.containsKey(TestBean.class));

        Map<String, String> gettersForBean = baseMap.get(TestBean.class);
        assertNotNull("Inner map for TestBean must not be null", gettersForBean);

        // Verify both field‑to‑method mappings are present
        assertEquals("getMyField", gettersForBean.get("myField"));
        assertEquals("getOther",   gettersForBean.get("other"));
        assertEquals("Inner map should contain exactly 2 entries", 2, gettersForBean.size());

        // -----------------------------------------------------------------
        // 3. Clean up – remove the test entry so other tests are not affected
        // -----------------------------------------------------------------
        baseMap.remove(TestBean.class);
    }
}
