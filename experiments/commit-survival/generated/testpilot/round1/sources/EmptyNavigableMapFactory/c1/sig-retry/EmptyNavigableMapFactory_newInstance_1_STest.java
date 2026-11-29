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
public class EmptyNavigableMapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();
        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(NavigableMap.class, jsonObject, resolver);

        // Assert type
        assertTrue("Result should be a NavigableMap", result instanceof NavigableMap);
        NavigableMap<?, ?> map = (NavigableMap<?, ?>) result;

        // Assert it is empty
        assertTrue("Map should be empty", map.isEmpty());

        // Assert it is the canonical empty navigable map instance (immutable)
        assertSame("Should return Collections.emptyNavigableMap()", Collections.emptyNavigableMap(), map);

        // Verify immutability – any mutating operation must throw UnsupportedOperationException
        try {
            // Use a raw cast to bypass generic type restrictions for the test
            ((NavigableMap) map).put("key", "value");
            fail("Expected UnsupportedOperationException when modifying the empty navigable map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify that the JsonObject and Resolver were not interacted with
        Mockito.verifyNoInteractions(jsonObject, resolver);
    }
}
