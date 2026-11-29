package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_8_SBTest {

    // Dummy classes used for testing
    private static class DummyA {}
    private static class DummyB {}

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // Obtain the private static map that stores the permanent not‑imported fields
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Set<String>> baseMap = (ConcurrentMap<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for the classes we are about to use
        baseMap.remove(DummyA.class);
        baseMap.remove(DummyB.class);

        try {
            // 1. Add a field for DummyA and verify it is stored
            ReadOptionsBuilder.addPermanentNotImportedField(DummyA.class, "fieldOne");
            Set<String> aSet = baseMap.get(DummyA.class);
            assertNotNull("Set for DummyA should have been created", aSet);
            assertTrue("Set should contain the added field", aSet.contains("fieldOne"));
            assertEquals("Set should contain exactly one element", 1, aSet.size());

            // 2. Add the same field again – the set size must stay the same (no duplicates)
            ReadOptionsBuilder.addPermanentNotImportedField(DummyA.class, "fieldOne");
            aSet = baseMap.get(DummyA.class);
            assertEquals("Adding the same field should not create duplicates", 1, aSet.size());

            // 3. Add a second distinct field for DummyA – both should be present
            ReadOptionsBuilder.addPermanentNotImportedField(DummyA.class, "fieldTwo");
            aSet = baseMap.get(DummyA.class);
            assertEquals("Set should now contain two distinct fields", 2, aSet.size());
            assertTrue(aSet.contains("fieldTwo"));

            // 4. Add a field for a different class (DummyB) – it should have its own entry
            ReadOptionsBuilder.addPermanentNotImportedField(DummyB.class, "otherField");
            Set<String> bSet = baseMap.get(DummyB.class);
            assertNotNull("Set for DummyB should have been created", bSet);
            assertEquals("DummyB set should contain exactly one field", 1, bSet.size());
            assertTrue(bSet.contains("otherField"));

            // 5. Verify that the two class entries are independent
            assertFalse("DummyA set should not contain DummyB's field", aSet.contains("otherField"));
            assertFalse("DummyB set should not contain DummyA's fields", bSet.contains("fieldOne"));
        } finally {
            // Clean up – remove the test entries so they do not affect other tests
            baseMap.remove(DummyA.class);
            baseMap.remove(DummyB.class);
        }
    }
}
