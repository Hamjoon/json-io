package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.LinkedHashMap;

/**
 * Tests for {@link MapFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class MapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        MapFactory factory = new MapFactory();
        JsonObject jObj = new JsonObject();               // empty JsonObject is sufficient
        Resolver resolver = Mockito.mock(Resolver.class); // resolver is not used by MapFactory

        // Act & Assert – NavigableMap should give a TreeMap
        Object navResult = factory.newInstance(NavigableMap.class, jObj, resolver);
        assertTrue("NavigableMap should produce a TreeMap", navResult instanceof TreeMap);

        // Act & Assert – SortedMap should give a TreeMap
        Object sortedResult = factory.newInstance(SortedMap.class, jObj, resolver);
        assertTrue("SortedMap should produce a TreeMap", sortedResult instanceof TreeMap);

        // Act & Assert – Map should give a LinkedHashMap
        Object mapResult = factory.newInstance(Map.class, jObj, resolver);
        assertTrue("Map should produce a LinkedHashMap", mapResult instanceof LinkedHashMap);

        // Act & Assert – non‑map class should throw JsonIoException
        try {
            factory.newInstance(String.class, jObj, resolver);
            fail("Expected JsonIoException for non‑map class");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("MapFactory handed Class for which it was not expecting"));
        }
    }
}
