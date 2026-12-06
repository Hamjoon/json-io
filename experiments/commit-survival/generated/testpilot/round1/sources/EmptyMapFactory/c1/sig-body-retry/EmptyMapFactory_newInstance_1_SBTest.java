package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class EmptyMapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange: create the factory and dummy arguments
        EmptyMapFactory factory = new EmptyMapFactory();
        JsonObject dummyJson = mock(JsonObject.class);
        Resolver dummyResolver = mock(Resolver.class);
        Class<?> targetClass = Map.class; // any class, the factory ignores it

        // Act: invoke the method twice to check singleton behavior
        Object result1 = factory.newInstance(targetClass, dummyJson, dummyResolver);
        Object result2 = factory.newInstance(targetClass, dummyJson, dummyResolver);

        // Assert: the result is the standard empty map singleton
        assertNotNull("Factory should never return null", result1);
        assertTrue("Result should be a Map", result1 instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Object> map1 = (Map<Object, Object>) result1;
        assertTrue("Map should be empty", map1.isEmpty());
        assertSame("EmptyMapFactory should return the same singleton instance", Collections.emptyMap(), map1);
        assertSame("Subsequent calls should return the same instance", result1, result2);

        // Assert: the map is immutable – any mutating operation must throw UnsupportedOperationException
        try {
            map1.put("key", "value");
            fail("Expected UnsupportedOperationException when modifying the empty map");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Verify that the factory does not interact with the JsonObject or Resolver
        verifyNoInteractions(dummyJson, dummyResolver);
    }
}
