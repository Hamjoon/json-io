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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class MapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        MapFactory factory = new MapFactory();
        Resolver resolver = Mockito.mock(Resolver.class);
        JsonObject dummy = new JsonObject(); // not used by the implementation

        // Act & Assert – NavigableMap should give a TreeMap
        Object navResult = factory.newInstance(NavigableMap.class, dummy, resolver);
        assertTrue("NavigableMap should produce a TreeMap", navResult instanceof TreeMap);
        // Act & Assert – SortedMap should give a TreeMap
        Object sortedResult = factory.newInstance(SortedMap.class, dummy, resolver);
        assertTrue("SortedMap should produce a TreeMap", sortedResult instanceof TreeMap);
        // Act & Assert – Map should give a LinkedHashMap
        Object mapResult = factory.newInstance(Map.class, dummy, resolver);
        assertTrue("Map should produce a LinkedHashMap", mapResult instanceof LinkedHashMap);

        // Act & Assert – non‑map class should throw JsonIoException
        try {
            factory.newInstance(String.class, dummy, resolver);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    containsString("MapFactory handed Class for which it was not expecting"));
        }
    }
}
