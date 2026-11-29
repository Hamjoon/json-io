package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.junit.Assert.*;

/**
 * Unit test for {@link Resolver#traverseJsonObject(JsonObject)}.
 *
 * <p>The test creates a minimal {@code JsonObject} instance whose {@code target}
 * field is pre‑populated with a known value. The {@code Resolver} is then asked
 * to traverse the object. Because the {@code JsonObject} contains no nested
 * structure, no special type handling is required and the method should simply
 * return the original {@code target} value.</p>
 */
public class Resolver_traverseJsonObject_5_SBDTest {

    @Test
    public void testTraverseJsonObject() throws Exception {
        // ------------------------------------------------------------
        // Arrange – build a JsonObject with the required internal state.
        // ------------------------------------------------------------
        JsonObject root = new JsonObject();

        // The fields of JsonObject are package‑private / private in the
        // library, so we set them via reflection.
        setField(root, "isFinished", false);
        setField(root, "map", new HashMap<String, Object>());
        setField(root, "type", null);
        setField(root, "target", "expectedResult");

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        // Resolver is abstract; the library provides a concrete implementation
        // called ResolverImpl.  If that class ever changes, the test will still
        // compile because we only rely on the public API of Resolver.
        Resolver resolver = new ResolverImpl();
        Object result = resolver.traverseJsonObject(root);

        // ------------------------------------------------------------
        // Assert – the returned object must be the pre‑populated target.
        // ------------------------------------------------------------
        assertEquals("The resolver should return the original target object",
                     "expectedResult", result);
    }

    /**
     * Utility method that uses reflection to set a field (even if it is
     * private) on the given instance.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
