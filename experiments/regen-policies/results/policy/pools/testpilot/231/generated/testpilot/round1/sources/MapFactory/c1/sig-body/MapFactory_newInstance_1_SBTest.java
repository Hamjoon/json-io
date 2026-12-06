package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class MapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        MapFactory factory = new MapFactory();

        // The method does not use the JsonObject or Resolver, so we can safely pass null.
        JsonObject dummyJson = null;
        Resolver dummyResolver = null;

        // 1. NavigableMap should produce a TreeMap
        Object navMap = factory.newInstance(NavigableMap.class, dummyJson, dummyResolver);
        assertThat(navMap, Matchers.instanceOf(TreeMap.class));

        // 2. SortedMap (but not NavigableMap) should also produce a TreeMap
        Object sortedMap = factory.newInstance(SortedMap.class, dummyJson, dummyResolver);
        assertThat(sortedMap, Matchers.instanceOf(TreeMap.class));

        // 3. General Map should produce a LinkedHashMap
        Object map = factory.newInstance(Map.class, dummyJson, dummyResolver);
        assertThat(map, Matchers.instanceOf(LinkedHashMap.class));

        // 4. A non‑map type should cause a JsonIoException
        try {
            factory.newInstance(List.class, dummyJson, dummyResolver);
            fail("Expected JsonIoException for non‑map class");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("MapFactory handed Class for which it was not expecting"));
        }
    }
}
