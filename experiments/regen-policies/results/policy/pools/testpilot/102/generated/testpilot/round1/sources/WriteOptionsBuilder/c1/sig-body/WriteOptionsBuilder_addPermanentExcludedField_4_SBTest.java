package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SBTest {

    // Simple test classes used for the assertions
    public static class TestClassA {
        public String foo;
        public String bar;
    }

    public static class TestClassB {
        public String foo;
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Obtain the private static map that stores the permanent exclusions
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Set<String>> baseExcludedMap =
                (ConcurrentMap<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean start for the classes we are about to test
        baseExcludedMap.remove(TestClassA.class);
        baseExcludedMap.remove(TestClassB.class);

        // 1. Add an excluded field for TestClassA
        WriteOptionsBuilder.addPermanentExcludedField(TestClassA.class, "foo");

        // Verify that the map now contains TestClassA with the field "foo"
        assertTrue("Map should contain TestClassA after adding exclusion", baseExcludedMap.containsKey(TestClassA.class));
        Set<String> aFields = baseExcludedMap.get(TestClassA.class);
        assertNotNull("Field set for TestClassA should not be null", aFields);
        assertEquals("Exactly one field should be excluded for TestClassA", 1, aFields.size());
        assertTrue("Excluded field set should contain 'foo'", aFields.contains("foo"));

        // Verify that TestClassB is untouched
        assertFalse("Map should not contain TestClassB yet", baseExcludedMap.containsKey(TestClassB.class));

        // 2. Add another excluded field for the same class and ensure no duplication
        WriteOptionsBuilder.addPermanentExcludedField(TestClassA.class, "foo"); // duplicate
        WriteOptionsBuilder.addPermanentExcludedField(TestClassA.class, "bar"); // new field

        aFields = baseExcludedMap.get(TestClassA.class);
        assertEquals("Two distinct fields should now be excluded for TestClassA", 2, aFields.size());
        assertTrue("Excluded field set should contain 'bar'", aFields.contains("bar"));
        assertTrue("Excluded field set should still contain 'foo'", aFields.contains("foo"));

        // 3. Add an excluded field for TestClassB and verify isolation
        WriteOptionsBuilder.addPermanentExcludedField(TestClassB.class, "foo");
        assertTrue("Map should now contain TestClassB", baseExcludedMap.containsKey(TestClassB.class));
        Set<String> bFields = baseExcludedMap.get(TestClassB.class);
        assertEquals("TestClassB should have exactly one excluded field", 1, bFields.size());
        assertTrue("TestClassB's excluded set should contain 'foo'", bFields.contains("foo"));

        // Clean up – remove the test entries so they do not affect other tests
        baseExcludedMap.remove(TestClassA.class);
        baseExcludedMap.remove(TestClassB.class);
    }
}
