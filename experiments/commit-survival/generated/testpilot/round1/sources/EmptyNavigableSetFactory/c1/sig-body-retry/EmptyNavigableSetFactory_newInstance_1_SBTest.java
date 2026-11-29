package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

import java.util.NavigableSet;

public class EmptyNavigableSetFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();
        JsonObject mockJson = mock(JsonObject.class);
        Resolver mockResolver = mock(Resolver.class);
        Class<?> targetClass = NavigableSet.class; // the actual class is ignored by the factory

        // Act
        Object result1 = factory.newInstance(targetClass, mockJson, mockResolver);
        Object result2 = factory.newInstance(targetClass, mockJson, mockResolver);

        // Assert that the returned object is a NavigableSet
        assertTrue("Result should be a NavigableSet", result1 instanceof NavigableSet);
        NavigableSet<?> set = (NavigableSet<?>) result1;

        // Assert that the set is empty
        assertTrue("Set should be empty", set.isEmpty());

        // Assert that the set is immutable
        try {
            // Adding null is allowed by the compiler for a wildcard collection and will still trigger
            // the UnsupportedOperationException from the immutable implementation.
            set.add(null);
            fail("Expected UnsupportedOperationException when adding to emptyNavigableSet");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Assert that the factory returns the same singleton instance each time
        assertSame("EmptyNavigableSetFactory should return the same singleton instance", result1, result2);

        // Verify that the factory does not interact with the supplied JsonObject or Resolver
        verifyNoInteractions(mockJson, mockResolver);
    }
}
