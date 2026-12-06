package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

/**
 * Tests for {@link SingletonMap#values()}.
 */
public class SingletonMap_values_11_SBTest {

    @Test
    public void testValues() {
        // Create an empty SingletonMap – its internal key should be UNINITIALIZED.
        SingletonMap<String, String> map = new SingletonMap<>();

        // When the map is empty, values() must return an empty collection.
        Collection<String> emptyValues = map.values();
        assertTrue("Expected empty collection when map is uninitialized", emptyValues.isEmpty());

        // Add a single entry.
        map.put("myKey", "myValue");

        // After adding an entry, values() must return a collection containing exactly that value.
        Collection<String> singletonValues = map.values();
        assertEquals("Expected collection size of 1 after inserting a value", 1, singletonValues.size());
        assertThat("Collection should contain the inserted value", singletonValues, Matchers.contains("myValue"));
    }
}
