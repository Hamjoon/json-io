package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import java.util.Collections;
import java.util.NavigableMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class EmptyNavigableMapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);
        Class<?> targetClass = NavigableMap.class;

        // Act
        Object result = factory.newInstance(targetClass, mockJson, mockResolver);

        // Assert
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be a NavigableMap", result instanceof NavigableMap);
        @SuppressWarnings("unchecked")
        NavigableMap<Object, Object> map = (NavigableMap<Object, Object>) result;
        assertTrue("Map should be empty", map.isEmpty());

        // The factory returns Collections.emptyNavigableMap(), which is a singleton.
        assertSame("Should return the singleton empty navigable map",
                Collections.emptyNavigableMap(), map);

        // Verify immutability
        try {
            // Use raw Map to avoid generic capture issues
            ((Map) map).put("key", "value");
            fail("Expected UnsupportedOperationException when modifying the map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that the parameters are not used (no interactions)
        Mockito.verifyNoInteractions(mockJson, mockResolver);
    }
}
