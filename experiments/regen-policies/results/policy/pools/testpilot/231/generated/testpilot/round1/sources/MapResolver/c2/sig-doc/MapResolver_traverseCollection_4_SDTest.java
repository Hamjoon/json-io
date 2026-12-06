package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.lang.reflect.Field;

/**
 * Unit test for {@link MapResolver#traverseCollection(com.cedarsoftware.io.JsonObject)}.
 * The test creates a mock {@code JsonObject} that represents a JSON array with two elements.
 * A concrete subclass of {@code MapResolver} is used to expose the protected method.
 * After invoking the method we verify that the internal collection was populated with the
 * objects returned by the overridden {@code resolve} method.
 */
public class MapResolver_traverseCollection_4_SDTest {

    /**
     * Concrete subclass that makes {@code traverseCollection} public and overrides {@code resolve}
     * so we can control the objects that are produced for each element.
     */
    static class TestableMapResolver extends MapResolver {
        // expose the protected method for testing
        public void invokeTraverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }

        // we will stub this method in the test via a spy
        @Override
        protected Object resolve(JsonObject jsonObj) {
            // default implementation – should never be called directly in this test
            return super.resolve(jsonObj);
        }
    }

    @Test
    public void testTraverseCollection() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // mock the JsonObject that represents the collection (array)
        JsonObject collectionJson = Mockito.mock(JsonObject.class);

        // mock two element JsonObjects that would be inside the array
        JsonObject elementA = Mockito.mock(JsonObject.class);
        JsonObject elementB = Mockito.mock(JsonObject.class);

        // configure the collection mock to return a list of the two element mocks
        // The real JsonObject class in json‑io exposes a method called getArray()
        // which returns a List<JsonObject>.  We stub that method.
        Mockito.when(collectionJson.getArray()).thenReturn(Arrays.asList(elementA, elementB));

        // create a spy of our concrete resolver so we can stub resolve()
        TestableMapResolver resolver = Mockito.spy(new TestableMapResolver());

        // stub resolve() for each element – return distinct marker objects
        Mockito.doReturn("first‑resolved").when(resolver).resolve(elementA);
        Mockito.doReturn("second‑resolved").when(resolver).resolve(elementB);

        // ----- act -------------------------------------------------------------
        resolver.invokeTraverseCollection(collectionJson);

        // ----- assert -----------------------------------------------------------
        // The MapResolver stores the deserialized collection in a private field named
        // "collection".  We retrieve it via reflection.
        Field collField = MapResolver.class.getDeclaredField("collection");
        collField.setAccessible(true);
        Object internalColl = collField.get(resolver);
        assertTrue("Internal collection should be a List", internalColl instanceof List);

        @SuppressWarnings("unchecked")
        List<Object> resultList = (List<Object>) internalColl;

        // Verify that the collection contains exactly the two resolved objects
        assertThat(resultList, Matchers.contains("first‑resolved", "second‑resolved"));

        // Verify that resolve() was called exactly once for each element
        Mockito.verify(resolver, Mockito.times(1)).resolve(elementA);
        Mockito.verify(resolver, Mockito.times(1)).resolve(elementB);
    }
}
