package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a {@link JsonObject} that contains a nested {@link JsonObject} and a primitive
 * value. By spying on an {@code ObjectResolver} instance we verify that the nested {@code JsonObject}
 * is passed to {@code resolve(Object)} exactly once, while the primitive value is ignored.
 */
public class ObjectResolver_traverseCollection_4_STest {

    @Test
    public void testTraverseCollection() throws Exception {
        // Prepare a JsonObject that mimics a collection entry.
        JsonObject parent = new JsonObject();

        // Nested JsonObject that should be resolved.
        JsonObject child = new JsonObject();
        child.put("@type", "java.lang.String");
        child.put("value", "hello");
        parent.put("nested", child);

        // Primitive value that should NOT trigger resolve().
        parent.put("primitive", 123);

        // Instantiate ObjectResolver via reflection (no‑arg constructor may be non‑public).
        ObjectResolver realResolver = (ObjectResolver) ObjectResolver.class
                .getDeclaredConstructor()
                .newInstance();

        // Spy on the resolver so we can verify calls to the protected resolve() method.
        ObjectResolver spyResolver = Mockito.spy(realResolver);

        // Access the protected traverseCollection method.
        Method traverseMethod = ObjectResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        traverseMethod.setAccessible(true);

        // Invoke the method under test.
        traverseMethod.invoke(spyResolver, parent);

        // Verify that resolve() was called exactly once for the nested JsonObject.
        Mockito.verify(spyResolver, Mockito.times(1)).resolve(Mockito.eq((Object) child));

        // Verify that resolve() was NOT called for the primitive value.
        Mockito.verify(spyResolver, Mockito.never()).resolve(Mockito.eq((Object) 123));

        // Ensure no other resolve calls were made.
        Mockito.verifyNoMoreInteractions(spyResolver);
    }
}
