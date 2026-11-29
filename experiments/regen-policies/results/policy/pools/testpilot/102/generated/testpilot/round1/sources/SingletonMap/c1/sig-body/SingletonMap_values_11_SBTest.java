package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

public class SingletonMap_values_11_SBTest {

    @Test
    public void testValues() {
        // --- case 1: empty SingletonMap (key == UNINITIALIZED) ---
        SingletonMap<String, String> emptyMap = new SingletonMap<>();
        Collection<String> emptyValues = emptyMap.values();
        // should be an empty collection
        assertThat(emptyValues, Matchers.empty());

        // --- case 2: SingletonMap containing a single entry ---
        SingletonMap<String, Integer> map = new SingletonMap<>("myKey", 123);
        Collection<Integer> values = map.values();

        // should contain exactly the single value we supplied
        assertThat(values, Matchers.contains(123));
        // collection size must be 1
        assertEquals(1, values.size());
    }
}
