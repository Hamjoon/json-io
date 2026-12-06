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
        // Scenario 1: map is uninitialized – values() should be empty
        SingletonMap<String, String> emptyMap = new SingletonMap<>();
        Collection<String> emptyValues = emptyMap.values();
        assertTrue("Values should be empty for an uninitialized SingletonMap", emptyValues.isEmpty());

        // Scenario 2: map contains a single entry – values() should return a singleton collection
        SingletonMap<String, String> map = new SingletonMap<>("key", "value");
        Collection<String> values = map.values();
        assertEquals("Values collection should contain exactly one element", 1, values.size());
        assertThat(values, Matchers.contains("value"));
    }
}
