package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.NavigableMap;

/**
 * Tests for {@link EmptyNavigableMapFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EmptyNavigableMapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);
        Class<?> targetClass = NavigableMap.class; // the actual class is irrelevant for this factory

        // Act
        Object result = factory.newInstance(targetClass, mockJson, mockResolver);

        // Assert: result is the singleton empty navigable map
        assertTrue("Result should be a NavigableMap", result instanceof NavigableMap);
        NavigableMap<?, ?> map = (NavigableMap<?, ?>) result;
        assertTrue("Map should be empty", map.isEmpty());
        assertSame("Should return the same singleton instance as Collections.emptyNavigableMap()",
                Collections.emptyNavigableMap(), map);

        // Assert: map is immutable – any mutating operation must throw UnsupportedOperationException
        try {
            // Use a raw cast to avoid wildcard capture issues
            ((NavigableMap) map).put("key", "value");
            fail("Expected UnsupportedOperationException when attempting to modify the map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            ((NavigableMap) map).remove("key");
            fail("Expected UnsupportedOperationException when attempting to remove from the map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Additional sanity check using Hamcrest matcher
        assertThat("Map should be empty", map, Matchers.anEmptyMap());
    }
}
