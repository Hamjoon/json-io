package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import java.util.Collection;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonMap_values_11_SBTest {

    @Test
    public void testValues() {
        // Test the empty SingletonMap – values() should return an empty collection
        SingletonMap<String, String> emptyMap = new SingletonMap<>();
        Collection<String> emptyValues = emptyMap.values();
        assertTrue("Values collection should be empty for an uninitialized map", emptyValues.isEmpty());

        // Test a populated SingletonMap – values() should return a singleton collection containing the value
        SingletonMap<String, String> populatedMap = new SingletonMap<>("key", "value");
        Collection<String> populatedValues = populatedMap.values();
        assertEquals("Values collection should contain exactly one element", 1, populatedValues.size());
        assertThat("Values collection should contain the stored value", populatedValues, Matchers.contains("value"));
    }
}
