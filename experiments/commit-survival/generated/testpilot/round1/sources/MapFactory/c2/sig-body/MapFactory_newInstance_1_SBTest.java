package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

public class MapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        MapFactory factory = new MapFactory();
        JsonObject mockObj = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // NavigableMap should produce a TreeMap
        Object navResult = factory.newInstance(NavigableMap.class, mockObj, mockResolver);
        assertThat(navResult, instanceOf(TreeMap.class));

        // SortedMap should also produce a TreeMap
        Object sortedResult = factory.newInstance(SortedMap.class, mockObj, mockResolver);
        assertThat(sortedResult, instanceOf(TreeMap.class));

        // General Map should produce a LinkedHashMap
        Object mapResult = factory.newInstance(Map.class, mockObj, mockResolver);
        assertThat(mapResult, instanceOf(LinkedHashMap.class));

        // Non‑map class should trigger JsonIoException
        try {
            factory.newInstance(String.class, mockObj, mockResolver);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("MapFactory handed Class for which it was not expecting"));
        }
    }
}
