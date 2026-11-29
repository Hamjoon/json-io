package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBDTest {

    // Simple dummy class used only for the test
    private static class Dummy {
        public int getBar() { return 42; }
        public String getBaz() { return "baz"; }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Ensure a clean state before the test runs
        clearBaseMapFor(Dummy.class);

        // First registration
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "bar", "getBar");

        // Verify internal map contains the entry
        Map<?, ?> baseMap = getBaseNonStandardGettersMap();
        @SuppressWarnings("unchecked")
        Map<String, String> inner = (Map<String, String>) baseMap.get(Dummy.class);
        assertNotNull("Inner map for Dummy should have been created", inner);
        assertEquals("getBar", inner.get("bar"));

        // Second registration for the same class, different field
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "baz", "getBaz");
        assertEquals("getBar", inner.get("bar"));
        assertEquals("getBaz", inner.get("baz"));
        assertEquals(2, inner.size());

        // Clean up after ourselves so other tests are not affected
        clearBaseMapFor(Dummy.class);
    }

    /** Retrieves the private static BASE_NONSTANDARD_GETTERS field from WriteOptionsBuilder. */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Map<String, String>> getBaseNonStandardGettersMap() throws Exception {
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        f.setAccessible(true);
        return (Map<Class<?>, Map<String, String>>) f.get(null);
    }

    /** Removes any entry for the given class from the internal map, if present. */
    private static void clearBaseMapFor(Class<?> clazz) throws Exception {
        Map<Class<?>, Map<String, String>> baseMap = getBaseNonStandardGettersMap();
        baseMap.remove(clazz);
    }
}
