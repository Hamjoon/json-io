package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;

/**
 * Unit test for {@link Resolver#traverseJsonObject(JsonObject)}.
 * <p>
 * The test creates a minimal {@code JsonObject} instance whose {@code target}
 * field is pre‑populated with a known value.  The {@code Resolver} is then
 * asked to traverse the object.  Because the {@code JsonObject} contains no
 * nested structure, no special type handling is required and the method
 * should simply return the original {@code target} value.
 * </p>
 */
public class Resolver_traverseJsonObject_5_SBDTest {

    @Test
    public void testTraverseJsonObject() {
        // Arrange: create a simple JsonObject with a known target value.
        JsonObject root = new JsonObject();
        root.isFinished = false;                 // indicate it has not been processed yet
        root.map = new HashMap<>();               // empty map – no child elements
        root.type = null;                         // no explicit type information
        root.target = "expectedResult";           // the value we expect to get back

        // Act: invoke the method under test.
        Resolver resolver = new Resolver();
        Object result = resolver.traverseJsonObject(root);

        // Assert: the returned object should be the same as the pre‑populated target.
        assertEquals("The resolver should return the original target object",
                     "expectedResult", result);
    }
}
