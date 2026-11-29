package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

/**
 * Unit test for the protected {@code traverseCollection(JsonObject)} method of {@link MapResolver}.
 * The test creates a concrete subclass of {@link MapResolver} that overrides {@code resolveValue}
 * so that we can control the returned values and count how many times the method is invoked.
 * The protected method is invoked via reflection and the internal {@code collection} field
 * is inspected to verify that the resolved values were added.
 */
public class MapResolver_traverseCollection_4_SDTest {

    /** Simple subclass that overrides {@code resolveValue} with deterministic behaviour. */
    private static final class TestMapResolver extends MapResolver {
        private final Map<JsonObject, Object> stub;
        private int resolveCalls = 0;

        TestMapResolver(ReadOptions options,
                         ReferenceTracker tracker,
                         Converter converter,
                         Map<JsonObject, Object> stub) {
            super(options, tracker, converter);
            this.stub = stub;
        }

        @Override
        protected Object resolveValue(JsonObject json) {
            resolveCalls++;
            return stub.get(json);
        }

        int getResolveCalls() {
            return resolveCalls;
        }
    }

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
        // 2. Prepare the stub map that the overridden resolveValue will use
        // ----------------------------------------------------------------------
        Map<JsonObject, Object> stub = new HashMap<>();
        stub.put(elementA, "resolved-A");
        stub.put(elementB, "resolved-B");

        // ----------------------------------------------------------------------
        // 3. Create the TestMapResolver instance (constructor requires three args)
        // ----------------------------------------------------------------------
        ReadOptions   readOptions   = Mockito.mock(ReadOptions.class);
        ReferenceTracker tracker    = Mockito.mock(ReferenceTracker.class);
        Converter      converter    = Mockito.mock(Converter.class);

        TestMapResolver resolver = new TestMapResolver(readOptions, tracker, converter, stub);

        // ----------------------------------------------------------------------
        // 4. Invoke the protected method via reflection
        // ----------------------------------------------------------------------
        Method traverseMethod = MapResolver.class.getDeclaredMethod(
                "traverseCollection", JsonObject.class);
        traverseMethod.setAccessible(true);
        traverseMethod.invoke(resolver, jsonArray);

        // ----------------------------------------------------------------------
        // 5. Verify that resolveValue() was called for each array element
        // ----------------------------------------------------------------------
        assertThat("resolveValue should have been called twice",
                resolver.getResolveCalls(), org.hamcrest.Matchers.is(2));

        // ----------------------------------------------------------------------
        // 6. Inspect the internal collection that MapResolver builds while traversing.
        //    The field name is "collection" (protected List<Object> in current version).
        // ----------------------------------------------------------------------
        Field collectionField = MapResolver.class.getDeclaredField("collection");
        collectionField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Object> internalCollection = (Collection<Object>) collectionField.get(resolver);

        // The collection should contain the two resolved values, order is not guaranteed.
        assertThat(internalCollection, containsInAnyOrder("resolved-A", "resolved-B"));
    }
}
