package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;

/**
 * Unit test for the protected {@code traverseCollection(JsonObject)} method of {@link MapResolver}.
 * The test uses reflection to invoke the method and Mockito to verify that each element of the
 * supplied {@link JsonObject} array is processed via {@code resolveValue}.  After traversal the
 * internal collection built by {@code MapResolver} is inspected to ensure the resolved values
 * were added.
 */
public class MapResolver_traverseCollection_4_SDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ----------------------------------------------------------------------
        // 1. Build a mock JsonObject that represents a JSON array with two elements
        // ----------------------------------------------------------------------
        JsonObject jsonArray = Mockito.mock(JsonObject.class);
        JsonObject elementA = Mockito.mock(JsonObject.class);
        JsonObject elementB = Mockito.mock(JsonObject.class);

        // The MapResolver implementation expects the JsonObject to behave like a list:
        //   - isArray()  -> true
        //   - size()     -> number of elements
        //   - get(index) -> element at index
        Mockito.when(jsonArray.isArray()).thenReturn(true);
        Mockito.when(jsonArray.size()).thenReturn(2);
        Mockito.when(jsonArray.get(0)).thenReturn(elementA);
        Mockito.when(jsonArray.get(1)).thenReturn(elementB);

        // ----------------------------------------------------------------------
        // 2. Create a spy of MapResolver so we can stub/verify resolveValue()
        // ----------------------------------------------------------------------
        MapResolver resolver = Mockito.spy(new MapResolver());

        // Stub resolveValue() to return deterministic values for each element
        Mockito.doReturn("resolved‑A").when(resolver).resolveValue(elementA);
        Mockito.doReturn("resolved‑B").when(resolver).resolveValue(elementB);

        // ----------------------------------------------------------------------
        // 3. Invoke the protected method via reflection
        // ----------------------------------------------------------------------
        Method traverseMethod = MapResolver.class.getDeclaredMethod(
                "traverseCollection", JsonObject.class);
        traverseMethod.setAccessible(true);
        traverseMethod.invoke(resolver, jsonArray);

        // ----------------------------------------------------------------------
        // 4. Verify that resolveValue() was called for each array element
        // ----------------------------------------------------------------------
        Mockito.verify(resolver, Mockito.times(1)).resolveValue(elementA);
        Mockito.verify(resolver, Mockito.times(1)).resolveValue(elementB);

        // ----------------------------------------------------------------------
        // 5. Inspect the internal collection that MapResolver builds while
        //    traversing.  The field name is "collection" in the current library
        //    version (it is a protected List<Object>).
        // ----------------------------------------------------------------------
        Field collectionField = MapResolver.class.getDeclaredField("collection");
        collectionField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Object> internalCollection = (Collection<Object>) collectionField.get(resolver);

        // The collection should contain the two resolved values, order is not guaranteed.
        assertThat(internalCollection, containsInAnyOrder("resolved‑A", "resolved‑B"));
    }
}
