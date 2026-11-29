package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link EmptyMapFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EmptyMapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create the factory and the (unused) collaborators
        EmptyMapFactory factory = new EmptyMapFactory();
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act – ask the factory for an empty instance of a concrete Map type
        Object result = factory.newInstance(HashMap.class, mockJson, mockResolver);

        // Assert – the result must be a Map, must be empty, and must be assignable to the requested type
        assertNotNull("Factory returned null", result);
        assertThat("Result is not a Map", result, Matchers.instanceOf(Map.class));
        assertTrue("Map is not empty", ((Map<?, ?>) result).isEmpty());
        assertTrue("Result is not assignable to HashMap", HashMap.class.isAssignableFrom(result.getClass()));
    }
}
