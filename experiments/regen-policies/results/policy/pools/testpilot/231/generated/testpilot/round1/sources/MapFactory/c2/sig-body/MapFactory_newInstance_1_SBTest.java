package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.Map;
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
        JsonObject dummyJson = new JsonObject(); // not used by the method
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act & Assert – NavigableMap should produce a TreeMap
        Object navResult = factory.newInstance(NavigableMap.class, dummyJson, resolver);
        assertTrue("NavigableMap should yield a TreeMap", navResult instanceof TreeMap);
        // Act & Assert – SortedMap should also produce a TreeMap
        Object sortedResult = factory.newInstance(SortedMap.class, dummyJson, resolver);
        assertTrue("SortedMap should yield a TreeMap", sortedResult instanceof TreeMap);
        // Act & Assert – generic Map should produce a LinkedHashMap
        Object mapResult = factory.newInstance(Map.class, dummyJson, resolver);
        assertTrue("Map should yield a LinkedHashMap", mapResult instanceof LinkedHashMap);

        // Act & Assert – unsupported class should throw JsonIoException
        try {
            factory.newInstance(String.class, dummyJson, resolver);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("MapFactory handed Class for which it was not expecting"));
        }
    }
}
