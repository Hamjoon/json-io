package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests the {@code MapResolver#traverseFields(JsonObject)} method.
 * The test creates a simple map‑of‑map structure that contains an {@code @id}
 * entry and a separate field that contains an {@code @ref} to that id.
 * After invoking {@code traverseFields} the {@code @ref} field must be
 * replaced with the actual map instance that carries the {@code @id}.
 */
public class MapResolver_traverseFields_2_SDTest {

    @Test
    public void testTraverseFields() {
        // Arrange – build a JsonObject that mimics the Map‑of‑Map representation
        JsonObject root = new JsonObject();

        // The target object that has an @id
        JsonObject target = new JsonObject();
        target.put("@id", "123");
        target.put("value", 42);

        // A field that only contains an @ref to the above object
        JsonObject reference = new JsonObject();
        reference.put("@ref", "123");

        // Populate the root object
        root.put("realObject", target);
        root.put("refObject", reference);

        // Mock the dependencies required by MapResolver's constructor
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // Act – run the traversal that should resolve the @ref
        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);
        resolver.traverseFields(root);

        // Assert – the reference should now point to the same map instance as the target
        Object afterRef = root.get("refObject");
        Object afterTarget = root.get("realObject");

        assertSame("The @ref field should be replaced with the actual @id map instance",
                afterTarget, afterRef);

        // The resolved map must still contain its original data
        assertTrue(afterRef instanceof JsonObject);
        JsonObject resolved = (JsonObject) afterRef;
        assertEquals("The resolved map must retain its original content",
                42, resolved.get("value"));
    }
}
