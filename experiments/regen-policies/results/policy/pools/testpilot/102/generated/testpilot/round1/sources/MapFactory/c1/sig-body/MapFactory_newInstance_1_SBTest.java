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
import static org.hamcrest.Matchers.instanceOf;

public class MapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        MapFactory factory = new MapFactory();
        Resolver resolver = Mockito.mock(Resolver.class);
        JsonObject jObj = new JsonObject();

        // Act & Assert – NavigableMap should give a TreeMap
        Object navResult = factory.newInstance(NavigableMap.class, jObj, resolver);
        assertThat(navResult, instanceOf(TreeMap.class));

        // Act & Assert – SortedMap should give a TreeMap
        Object sortedResult = factory.newInstance(SortedMap.class, jObj, resolver);
        assertThat(sortedResult, instanceOf(TreeMap.class));

        // Act & Assert – Map should give a LinkedHashMap
        Object mapResult = factory.newInstance(Map.class, jObj, resolver);
        assertThat(mapResult, instanceOf(LinkedHashMap.class));

        // Act & Assert – non‑map class should throw JsonIoException
        try {
            factory.newInstance(String.class, jObj, resolver);
            fail("Expected JsonIoException for non‑map class");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("MapFactory handed Class for which it was not expecting"));
        }
    }
}
