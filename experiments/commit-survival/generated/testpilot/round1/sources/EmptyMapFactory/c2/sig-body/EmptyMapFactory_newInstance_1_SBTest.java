package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import static org.junit.Assert.*;

import static org.mockito.Mockito.mock;

/**
 * Tests for {@link EmptyMapFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EmptyMapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyMapFactory factory = new EmptyMapFactory();
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);

        // Act
        Object result = factory.newInstance(Map.class, jsonObject, resolver);

        // Assert
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) result;

        // The map must be empty
        assertTrue("Map should be empty", map.isEmpty());

        // The map must be the singleton empty map from Collections
        assertSame("Map should be the Collections.emptyMap() singleton", Collections.emptyMap(), map);

        // The map must be immutable – any mutating operation should throw
        try {
            map.put("key", "value");
            fail("Expected UnsupportedOperationException when modifying the empty map");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
