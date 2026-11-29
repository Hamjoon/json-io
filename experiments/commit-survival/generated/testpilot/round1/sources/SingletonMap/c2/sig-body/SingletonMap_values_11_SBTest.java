package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;

/**
 * Tests for {@link SingletonMap#values()}.
 */
public class SingletonMap_values_11_SBTest {

    @Test
    public void testValues() {
        // Create an empty SingletonMap – it should report no values.
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Collection<Integer> emptyValues = map.values();
        assertTrue("Values collection should be empty when map is uninitialized", emptyValues.isEmpty());

        // Add a single entry.
        map.put("one", 1);
        Collection<Integer> singletonValues = map.values();

        // The collection must contain exactly one element – the value we just put.
        assertEquals("Values collection should contain exactly one element after a put", 1, singletonValues.size());
        assertTrue("Values collection should contain the inserted value", singletonValues.contains(1));

        // Verify that the collection returned is the expected singleton list (not a mutable list).
        // Attempting to modify it should throw an UnsupportedOperationException.
        try {
            singletonValues.add(2);
            fail("Values collection should be immutable and not allow add operation");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
