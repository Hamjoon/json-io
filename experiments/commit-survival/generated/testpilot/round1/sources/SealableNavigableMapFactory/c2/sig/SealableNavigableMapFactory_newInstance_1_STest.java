package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.factory.SealableNavigableMapFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.NavigableMap;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableNavigableMapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create a JsonObject with a couple of entries
        JsonObject json = new JsonObject();
        json.put("apple", "red");
        json.put("banana", "yellow");

        // Mock a Resolver that simply returns the supplied value unchanged
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.resolve(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the factory
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();
        Object result = factory.newInstance(NavigableMap.class, json, resolver);

        // Assert – the result is a NavigableMap containing the expected entries
        assertTrue("Result should be a NavigableMap", result instanceof NavigableMap);
        @SuppressWarnings("unchecked")
        NavigableMap<String, Object> map = (NavigableMap<String, Object>) result;

        assertThat(map, aMapWithSize(2));
        assertEquals("red", map.get("apple"));
        assertEquals("yellow", map.get("banana"));

        // The map must be sealed – any mutating operation should throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> map.put("cherry", "red"));
        assertThrows(UnsupportedOperationException.class, () -> map.remove("apple"));
        assertThrows(UnsupportedOperationException.class, () -> map.clear());
    }
}
