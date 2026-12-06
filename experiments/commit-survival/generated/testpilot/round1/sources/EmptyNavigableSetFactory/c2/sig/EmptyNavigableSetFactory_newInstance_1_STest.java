package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.NavigableSet;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class EmptyNavigableSetFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();
        JsonObject mockJson = mock(JsonObject.class);
        Resolver mockResolver = mock(Resolver.class);
        Class<?> targetClass = NavigableSet.class;

        // Act
        Object result = factory.newInstance(targetClass, mockJson, mockResolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertThat("Result should be a NavigableSet", result, instanceOf(NavigableSet.class));

        @SuppressWarnings("unchecked")
        NavigableSet<Object> set = (NavigableSet<Object>) result;

        assertTrue("Returned set should be empty", set.isEmpty());
        assertEquals("Returned set size should be 0", 0, set.size());

        // The set returned by EmptyNavigableSetFactory is expected to be immutable.
        // Adding an element should throw UnsupportedOperationException.
        try {
            set.add(new Object());
            fail("Adding an element to the empty NavigableSet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Verify that the JsonObject and Resolver are not interacted with (factory should ignore them)
        verifyNoInteractions(mockJson, mockResolver);
    }
}
