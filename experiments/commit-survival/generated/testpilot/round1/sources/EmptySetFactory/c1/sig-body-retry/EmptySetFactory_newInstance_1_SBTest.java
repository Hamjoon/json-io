package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import java.util.Collections;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class EmptySetFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptySetFactory factory = new EmptySetFactory();
        Class<?> targetClass = Set.class;
        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(targetClass, jsonObject, resolver);

        // Assert
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be a Set", result instanceof Set);
        Set<?> resultSet = (Set<?>) result;
        assertTrue("Set should be empty", resultSet.isEmpty());

        // The factory returns the canonical empty set instance
        assertSame("Should return Collections.emptySet()", Collections.emptySet(), resultSet);

        // Verify immutability of the returned set
        try {
            // Use a raw Set reference to bypass the wildcard capture restriction
            ((Set) resultSet).add("test");
            fail("Empty set should be immutable and throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }
    }
}
