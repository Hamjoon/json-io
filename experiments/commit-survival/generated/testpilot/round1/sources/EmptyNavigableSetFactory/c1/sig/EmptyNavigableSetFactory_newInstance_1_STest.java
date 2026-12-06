package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.NavigableSet;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EmptyNavigableSetFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(NavigableSet.class, mockJson, mockResolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a NavigableSet", result instanceof NavigableSet);
        @SuppressWarnings("unchecked")
        NavigableSet<Object> set = (NavigableSet<Object>) result;
        assertTrue("Returned NavigableSet should be empty", set.isEmpty());

        // The set returned by the factory is expected to be immutable.
        try {
            set.add("test");
            fail("Expected UnsupportedOperationException when adding to the empty NavigableSet");
        } catch (UnsupportedOperationException ignored) {
            // expected behavior
        }

        // Verify the concrete implementation is one of the known empty NavigableSet types.
        String className = set.getClass().getName();
        assertThat("Implementation class should be an empty NavigableSet type",
                className, anyOf(containsString("EmptyNavigableSet"), containsString("TreeSet")));
    }
}
