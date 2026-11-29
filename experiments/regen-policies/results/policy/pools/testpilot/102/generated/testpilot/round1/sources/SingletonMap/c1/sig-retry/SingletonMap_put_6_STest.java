package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonMap_put_6_STest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // First insertion – map is empty, so put should return null
        Integer previous = map.put("firstKey", 10);
        assertNull("First put should return null when map is empty", previous);
        assertThat(map.size(), is(1));
        assertThat(map.get("firstKey"), is(10));

        // Second insertion with the same key – should replace the value and return the old one
        previous = map.put("firstKey", 20);
        assertThat("Second put with same key should return previous value", previous, is(10));
        assertThat(map.size(), is(1));
        assertThat(map.get("firstKey"), is(20));

        // Third insertion with a different key – SingletonMap does NOT allow a second distinct key.
        // It should throw an UnsupportedOperationException.
        try {
            map.put("secondKey", 30);
            fail("Expected UnsupportedOperationException when adding a different key to SingletonMap");
        } catch (UnsupportedOperationException e) {
            // expected exception – verify the map state is unchanged
            assertThat("Map size should remain 1 after failed put", map.size(), is(1));
            assertThat("Original key should still be present", map.get("firstKey"), is(20));
            assertNull("New key should not be present", map.get("secondKey"));
        }
    }
}
