package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import java.util.NavigableMap;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@code SealableNavigableMapFactory#newInstance(Class<?>, JsonObject, Resolver)} method.
 */
public class SealableNavigableMapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();
        JsonObject jsonObject = new JsonObject();               // empty JSON representation
        Resolver resolver = Mockito.mock(Resolver.class);       // resolver is not used for this test

        // Act
        Object result = factory.newInstance(NavigableMap.class, jsonObject, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertThat("Result should be a NavigableMap", result, instanceOf(NavigableMap.class));

        // The concrete implementation created by the factory is a SealableNavigableMap.
        // Verify that the class name contains the expected identifier.
        String className = result.getClass().getSimpleName();
        assertThat("Concrete class should be a SealableNavigableMap implementation",
                className, containsString("SealableNavigableMap"));

        // The map should behave like a normal map (allow put/get) – this also confirms it is not
        // a proxy that throws on mutation at creation time.
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> map = (NavigableMap<String, Integer>) result;
        map.put("one", 1);
        map.put("two", 2);
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(2, map.size());
    }
}
