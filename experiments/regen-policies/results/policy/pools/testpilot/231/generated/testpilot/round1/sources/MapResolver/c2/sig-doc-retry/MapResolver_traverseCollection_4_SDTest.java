package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;
import java.util.Arrays;
import java.lang.reflect.Field;

/**
 * Unit test for {@link MapResolver#traverseCollection(com.cedarsoftware.io.JsonObject)}.
 * The test creates a mock {@code JsonObject} that represents a JSON array with two elements.
 * A concrete subclass of {@code MapResolver} is used to expose the protected method.
 * After invoking the method we verify that the internal collection was populated with the
 * objects returned by the mocked {@code JsonReader#resolve(JsonObject)} calls.
 */
public class MapResolver_traverseCollection_4_SDTest {

    /**
     * Concrete subclass that makes {@code traverseCollection} public.
     * The constructor forwards the required arguments to the superclass.
     */
    static class TestableMapResolver extends MapResolver {
        TestableMapResolver(ReadOptions options,
                            ReferenceTracker tracker,
                            Converter converter) {
            super(options, tracker, converter);
        }

        // expose the protected method for testing
        public void invokeTraverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }
    }

    @Test
    public void testTraverseCollection() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // create mocks for the three constructor arguments required by MapResolver
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // instantiate the concrete resolver
        TestableMapResolver resolver = new TestableMapResolver(readOptions, referenceTracker, converter);

        // mock two element JsonObjects that would be inside the array
        JsonObject elementA = Mockito.mock(JsonObject.class);
        JsonObject elementB = Mockito.mock(JsonObject.class);

        // create a real JsonObject that will act as the collection container
        JsonObject collectionJson = new JsonObject(); // default constructor exists in json‑io

        // inject the list of element mocks into the collection JsonObject via reflection
        // JsonObject stores its array in a private field named "array"
        Field arrayField = JsonObject.class.getDeclaredField("array");
        arrayField.setAccessible(true);
        arrayField.set(collectionJson, Arrays.asList(elementA, elementB));

        // mock a JsonReader that the MapResolver will delegate to for element resolution
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        Mockito.when(mockReader.resolve(elementA)).thenReturn("first‑resolved");
        Mockito.when(mockReader.resolve(elementB)).thenReturn("second‑resolved");

        // inject the mock JsonReader into the resolver (field name is "reader")
        Field readerField = MapResolver.class.getDeclaredField("reader");
        readerField.setAccessible(true);
        readerField.set(resolver, mockReader);

        // ----- act -------------------------------------------------------------
        resolver.invokeTraverseCollection(collectionJson);

        // ----- assert -----------------------------------------------------------
        // The MapResolver stores the deserialized collection in a private field named "collection".
        Field collField = MapResolver.class.getDeclaredField("collection");
        collField.setAccessible(true);
        Object internalColl = collField.get(resolver);
        assertTrue("Internal collection should be a List", internalColl instanceof List);

        @SuppressWarnings("unchecked")
        List<Object> resultList = (List<Object>) internalColl;

        // Verify that the collection contains exactly the two resolved objects
        assertThat(resultList, Matchers.contains("first‑resolved", "second‑resolved"));

        // Verify that JsonReader.resolve() was called exactly once for each element
        Mockito.verify(mockReader, Mockito.times(1)).resolve(elementA);
        Mockito.verify(mockReader, Mockito.times(1)).resolve(elementB);
    }
}
