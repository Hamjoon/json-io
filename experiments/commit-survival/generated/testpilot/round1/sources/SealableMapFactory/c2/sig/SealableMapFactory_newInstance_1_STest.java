package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableMapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create a JsonObject with two entries
        JsonObject jObj = new JsonObject();
        jObj.put("key1", "rawValue1");
        jObj.put("key2", 42);

        // Mock a Resolver that transforms the first value and returns the second unchanged
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.resolveValue("rawValue1")).thenReturn("resolvedValue1");
        Mockito.when(resolver.resolveValue(42)).thenReturn(42);

        // Act – invoke the factory
        SealableMapFactory factory = new SealableMapFactory();
        Object result = factory.newInstance(HashMap.class, jObj, resolver);

        // Assert – the result should be a Map
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // The map must contain the resolved entries
        assertEquals("resolvedValue1", map.get("key1"));
        assertEquals(42, map.get("key2"));

        // The map must be unmodifiable (sealed)
        assertTrue("Map should be unmodifiable", map.getClass().getName().contains("Unmodifiable"));
        try {
            map.put("newKey", "newValue");
            fail("Expected UnsupportedOperationException when modifying sealed map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that the resolver was called for each entry
        Mockito.verify(resolver).resolveValue("rawValue1");
        Mockito.verify(resolver).resolveValue(42);
        Mockito.verifyNoMoreInteractions(resolver);
    }
}
