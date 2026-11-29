package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonMap_get_5_SBTest {

    @Test
    public void testGet() {
        // Arrange: create a SingletonMap with a known key/value pair
        String key = "testKey";
        String value = "testValue";
        SingletonMap<String, String> map = new SingletonMap<>(key, value);

        // Act & Assert: retrieving the value with the exact key returns the stored value
        assertThat(map.get(key), is(value));

        // Act & Assert: retrieving the value with an equal but distinct key instance also returns the stored value
        assertThat(map.get(new String("testKey")), is(value));

        // Act & Assert: retrieving with a non‑matching key returns null
        assertThat(map.get("differentKey"), nullValue());

        // Act & Assert: retrieving with null returns null (unless the stored key is null)
        assertThat(map.get(null), nullValue());

        // Additional sanity: the map should still contain the original key/value
        assertTrue(map.containsKey(key));
        assertEquals(value, map.get(key));
    }
}
