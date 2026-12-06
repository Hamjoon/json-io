package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@link Resolver#traverseJsonObject(JsonObject)} method.
 */
public class Resolver_traverseJsonObject_5_SBTest {

    @Test
    public void testTraverseJsonObject() {
        // Arrange – create a mock JsonObject that behaves like a simple leaf node.
        JsonObject root = Mockito.mock(JsonObject.class);
        // The object is not a reference and is not finished.
        Mockito.when(root.isReference()).thenReturn(false);
        // The target that should be returned after traversal.
        String expectedTarget = "traversal-result";
        Mockito.when(root.getTarget()).thenReturn(expectedTarget);

        // Create a mock of the abstract Resolver that calls real methods.
        // This allows us to spy on protected methods while still providing a concrete instance.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // Stub the protected method that {@code traverseJsonObject} delegates to.
        Mockito.doReturn(expectedTarget).when(resolver).traverseSpecificType(root);

        // Act – invoke the method under test.
        Object actual = resolver.traverseJsonObject(root);

        // Assert – the returned value must be the target we set on the mock.
        assertThat(actual, is((Object) expectedTarget));

        // Verify that the resolver attempted to traverse the specific type of the root object.
        // The method is protected, but the test class is in the same package, so Mockito can see it.
        Mockito.verify(resolver, Mockito.times(1)).traverseSpecificType(root);
    }
}
