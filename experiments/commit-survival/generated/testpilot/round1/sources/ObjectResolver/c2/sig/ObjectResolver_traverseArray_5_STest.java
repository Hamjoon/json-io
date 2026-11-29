package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a mock {@link JsonObject} that represents an array containing two child
 * {@code JsonObject}s. By spying on an {@code ObjectResolver} instance we verify that the
 * {@code traverse(JsonObject)} method is invoked exactly once for each child element.
 */
public class ObjectResolver_traverseArray_5_STest {

    @Test
    public void testTraverseArray() throws Exception {
        // ----- arrange ---------------------------------------------------------

        // Mock the JsonReader required by the ObjectResolver constructor.
        JsonReader mockReader = Mockito.mock(JsonReader.class);

        // Create a real ObjectResolver and then spy on it so we can verify internal calls.
        ObjectResolver realResolver = new ObjectResolver(mockReader);
        ObjectResolver resolverSpy = Mockito.spy(realResolver);

        // Stub the protected traverse method to do nothing (we only want to verify the call).
        Mockito.doNothing().when(resolverSpy).traverse(Mockito.any(JsonObject.class));

        // Mock the child JsonObjects that would appear inside the array.
        JsonObject child1 = Mockito.mock(JsonObject.class);
        JsonObject child2 = Mockito.mock(JsonObject.class);

        // Mock the array JsonObject that holds the children.
        JsonObject arrayJson = Mockito.mock(JsonObject.class);
        List<JsonObject> children = Arrays.asList(child1, child2);
        Mockito.when(arrayJson.getArray()).thenReturn(children);
        // Some implementations also check the type; make it look like an array.
        Mockito.when(arrayJson.isArray()).thenReturn(true);

        // ----- act -------------------------------------------------------------

        // Use reflection to call the protected method.
        Method traverseArrayMethod = ObjectResolver.class
                .getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArrayMethod.setAccessible(true);
        traverseArrayMethod.invoke(resolverSpy, arrayJson);

        // ----- assert ----------------------------------------------------------

        // Verify that traverse was called once for each child element.
        Mockito.verify(resolverSpy, Mockito.times(1)).traverse(child1);
        Mockito.verify(resolverSpy, Mockito.times(1)).traverse(child2);
        // No extra traversals should have occurred.
        Mockito.verifyNoMoreInteractions(resolverSpy);
    }
}
