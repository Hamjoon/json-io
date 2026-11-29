package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link MapResolver#traverseCollection(JsonObject)}.
 * The test covers the three distinct branches inside the method:
 * <ul>
 *   <li>Array element inside a collection – a new {@code JsonObject} is created and pushed.</li>
 *   <li>Non‑reference {@code JsonObject} that can be converted – the element is replaced by the conversion result.</li>
 *   <li>Reference {@code JsonObject} – the reference is resolved and the element is replaced by the target.</li>
 * </ul>
 */
public class MapResolver_traverseCollection_3_SBDTest {

    /**
     * Concrete subclass of {@link MapResolver} that exposes the protected
     * {@code traverseCollection} method and allows us to inject mocked collaborators.
     */
    private static class TestMapResolver extends MapResolver {
        private final Map<Long, JsonObject> references;
        final List<JsonObject> pushed = new ArrayList<>();

        TestMapResolver(ReadOptions readOptions,
                        ReferenceTracker referenceTracker,
                        Converter converter,
                        Map<Long, JsonObject> references) {
            super(readOptions, referenceTracker, converter);
            this.references = references;
        }

        @Override
        public Map<Long, JsonObject> getReferences() {
            return references;
        }

        @Override
        public void push(JsonObject obj) {
            pushed.add(obj);
        }

        /** expose the protected method for the test */
        public void callTraverse(JsonObject jsonObj) {
            traverseCollection(jsonObj);
        }
    }

    @Test
    public void testTraverseCollection() {
        // ---------- Mocks & test data ----------
        // Mocked collaborators
        Converter mockConverter = mock(Converter.class);
        ReadOptions mockReadOptions = mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = mock(ReferenceTracker.class);

        // Mocked outer JsonObject (the collection holder)
        JsonObject outer = mock(JsonObject.class);
        // Mocked inner JsonObject that will be converted
        JsonObject convertible = mock(JsonObject.class);
        // Mocked reference holder JsonObject (the element that holds a reference id)
        JsonObject referenceHolder = mock(JsonObject.class);
        // Mocked referenced JsonObject (the actual target of the reference)
        JsonObject referenced = mock(JsonObject.class);

        // Prepare the array that represents the collection contents
        Object[] innerArray = new Object[]{"x", "y"};
        Object[] collectionArray = new Object[3];
        collectionArray[0] = innerArray;          // array element inside collection
        collectionArray[1] = convertible;         // non‑reference JsonObject
        collectionArray[2] = referenceHolder;    // reference JsonObject

        // Configure outer JsonObject to return the collection array
        when(outer.getJsonArray()).thenReturn(collectionArray);

        // ---------- Configure convertible JsonObject ----------
        when(convertible.getReferenceId()).thenReturn(null);
        when(convertible.getJavaType()).thenReturn((Class<?>) String.class);
        // conversion is supported for Map -> String
        when(mockConverter.isConversionSupportedFor(Map.class, String.class)).thenReturn(true);
        when(mockConverter.convert(convertible, String.class)).thenReturn("convertedString");
        // setFinished() is void – just verify later that it was called
        doNothing().when(convertible).setFinished();

        // ---------- Configure reference holder ----------
        when(referenceHolder.getReferenceId()).thenReturn(42L);

        // The reference map will contain the referenced JsonObject under id 42
        Map<Long, JsonObject> references = new HashMap<>();
        references.put(42L, referenced);

        // ---------- Configure referenced JsonObject ----------
        when(referenced.getJavaType()).thenReturn((Class<?>) Integer.class);
        when(mockConverter.isConversionSupportedFor(Map.class, Integer.class)).thenReturn(true);
        when(mockConverter.convert(referenced, Integer.class)).thenReturn(99);
        // After conversion the resolver calls setFinishedTarget(..., true)
        doNothing().when(referenced).setFinishedTarget(99, true);
        // The target that will be placed back into the collection
        when(referenced.getTarget()).thenReturn("resolvedTarget");

        // ---------- Configure outer JsonObject finalisation ----------
        doNothing().when(outer).setFinished();
        doNothing().when(outer).setTarget(null);

        // ---------- Create resolver ----------
        TestMapResolver resolver = new TestMapResolver(
                mockReadOptions,
                mockReferenceTracker,
                mockConverter,
                references);

        // ---------- Execute method under test ----------
        resolver.callTraverse(outer);

        // ---------- Assertions ----------
        // 1. The array element should have been pushed (only one push expected)
        assertEquals("Exactly one JsonObject should be pushed for the inner array element",
                1, resolver.pushed.size());
        JsonObject pushedArrayObj = resolver.pushed.get(0);
        // The pushed object must contain the original inner array
        assertSame("Pushed JsonObject must hold the original inner array",
                innerArray, pushedArrayObj.getJsonArray());

        // 2. The convertible JsonObject should be replaced by the conversion result
        assertEquals("convertedString", collectionArray[1]);

        // 3. The reference holder should be replaced by the resolved target
        assertEquals("resolvedTarget", collectionArray[2]);

        // 4. Verify that setFinished() and setTarget(null) were called on the outer object
        verify(outer).setFinished();
        verify(outer).setTarget(null);

        // 5. Verify that setFinished() was called on the convertible JsonObject
        verify(convertible).setFinished();

        // 6. Verify that conversion and reference‑resolution interactions occurred as expected
        verify(mockConverter).convert(convertible, String.class);
        verify(mockConverter).convert(referenced, Integer.class);
        verify(referenced).setFinishedTarget(99, true);
    }
}
