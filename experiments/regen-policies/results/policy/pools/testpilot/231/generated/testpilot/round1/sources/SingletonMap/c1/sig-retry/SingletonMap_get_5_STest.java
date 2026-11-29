package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonMap_get_5_STest {

    @Test
    public void testGet() {
        // Create a SingletonMap with a non‑null key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("key1", 42);

        // The stored key should return the associated value
        assertThat(map.get("key1"), is(42));

        // Any other key (including null) should return null
        assertThat(map.get("differentKey"), nullValue());
        assertThat(map.get(null), nullValue());

        // Create a SingletonMap where the key itself is null.
        // SingletonMap does not support null keys, so a null key is treated as absent.
        SingletonMap<Object, String> nullKeyMap = new SingletonMap<>(null, "nullKeyValue");

        // Because null keys are not supported, retrieving with null returns null.
        assertThat(nullKeyMap.get(null), nullValue());

        // Any non‑null key should still return null
        assertThat(nullKeyMap.get("anyKey"), nullValue());
    }
}
