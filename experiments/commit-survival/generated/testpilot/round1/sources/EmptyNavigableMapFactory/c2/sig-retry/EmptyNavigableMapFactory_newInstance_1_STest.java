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
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(NavigableMap.class, mockJson, mockResolver);

        // Assert – result must be a NavigableMap
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a NavigableMap", result instanceof NavigableMap);
        NavigableMap<?, ?> map = (NavigableMap<?, ?>) result;

        // It must be empty
        assertTrue("Returned map is not empty", map.isEmpty());

        // The map returned by the factory should be the standard immutable empty navigable map
        // (i.e., Collections.emptyNavigableMap()), so attempts to modify it must fail.
        try {
            // Cast to raw type to bypass generic capture restrictions
            ((NavigableMap) map).put("key", "value");
            fail("Expected UnsupportedOperationException when modifying the empty navigable map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Verify that the instance is exactly the singleton empty map provided by Collections
        assertThat("Factory should return Collections.emptyNavigableMap() instance",
                map, Matchers.sameInstance(Collections.emptyNavigableMap()));
    }
}
