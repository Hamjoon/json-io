package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SBTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Obtain the private static map that stores the non‑standard getters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentMap<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for the test
        baseMap.clear();

        // A dummy class to use as the key
        class Dummy {}

        // First addition
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "field1", "methodA");

        // Verify that the entry was added
        Map<String, String> innerMap = baseMap.get(Dummy.class);
        assertNotNull("Inner map should exist after first addition", innerMap);
        assertEquals("methodA", innerMap.get("field1"));
        assertEquals(1, innerMap.size());

        // Second addition for the same class but a different field
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "field2", "methodB");

        // Verify both entries are present
        assertEquals("methodB", innerMap.get("field2"));
        assertEquals(2, innerMap.size());
        assertEquals("methodA", innerMap.get("field1"));
    }
}
