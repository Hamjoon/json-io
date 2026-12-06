package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_42_SBDTest {

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a map of excluded fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(String.class, Arrays.asList("value", "hash"));
        // a simple custom class for a second entry
        class Dummy { int x; int y; }
        excludedMap.put(Dummy.class, new HashSet<>(Arrays.asList("x", "y")));

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.addExcludedFields(excludedMap);

        // Assert – the method should return the same builder (fluent API)
        assertSame("addExcludedFields should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal excluded‑fields map
        Field field = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap = (Map<Class<?>, Collection<String>>) field.get(builder);

        // Verify that the internal map contains both class keys
        assertNotNull("Internal excludedFields map should not be null", internalMap);
        assertEquals("Internal map should contain exactly 2 entries", 2, internalMap.size());
        assertTrue("Internal map should contain String.class key", internalMap.containsKey(String.class));
        assertTrue("Internal map should contain Dummy.class key", internalMap.containsKey(Dummy.class));

        // Verify the collections stored for each class
        Collection<String> stringFields = internalMap.get(String.class);
        assertNotNull(stringFields);
        assertEquals(2, stringFields.size());
        assertTrue(stringFields.containsAll(Arrays.asList("value", "hash")));

        Collection<String> dummyFields = internalMap.get(Dummy.class);
        assertNotNull(dummyFields);
        assertEquals(2, dummyFields.size());
        assertTrue(dummyFields.containsAll(Arrays.asList("x", "y")));
    }
}
