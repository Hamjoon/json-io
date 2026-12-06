package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonMap_get_5_SBTest {

    @Test
    public void testGet() {
        // Normal key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("foo", 42);

        // Exact same key instance
        assertThat(map.get("foo"), equalTo(42));

        // Different instance but equal according to String.equals()
        assertThat(map.get(new String("foo")), equalTo(42));

        // Non‑matching key returns null
        assertThat(map.get("bar"), nullValue());

        // Map with a null key – SingletonMap does not support null keys,
        // so a lookup for null should also return null.
        SingletonMap<Object, String> nullKeyMap = new SingletonMap<>(null, "nullValue");

        // Null key lookup returns null (implementation does not treat null as a valid key)
        assertThat(nullKeyMap.get(null), nullValue());

        // Any non‑null key should also return null
        assertThat(nullKeyMap.get("anything"), nullValue());
    }
}
