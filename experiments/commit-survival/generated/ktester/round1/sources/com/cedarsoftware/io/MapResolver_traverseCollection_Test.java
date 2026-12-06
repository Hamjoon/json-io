import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import static org.mockito.Mockito.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// class MapResolver_traverseCollection_Test extends AbstractMap<Long, JsonObject> implements ReferenceTracker {

    /**
     * Mocked collaborators used by the resolver
     */
    @Mock
//     Converter mockConverter;

    @Mock
    com.cedarsoftware.io.ReferenceTracker mockReferences;

    /**
     * The concrete resolver used in the tests
     */
    TestableMapResolver resolver;

//     private final Map<Long, JsonObject> delegate = new HashMap<>();

    /**
     * Helper subclass that makes {@code traverseCollection} public and records pushes.
     */
//     static class TestableMapResolver extends MapResolver {

//         private final Converter injectedConverter;

//         private final SimpleReferenceTracker referenceTracker = new SimpleReferenceTracker();

        /**
         * Captured objects passed to {@code push()}
         */
//         final List<JsonObject> pushed = new ArrayList<>();

//         TestableMapResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
            this.injectedConverter = converter;
        }

//         @Override
//         public Converter getConverter() {
//             return injectedConverter;
//         }

//         @Override
//         public com.cedarsoftware.io.ReferenceTracker getReferences() {
//             // Return the concrete tracker that also implements Map.
//             return referenceTracker;
//         }

        /**
         * Record pushes – we do **not** call super.push() because its behaviour is irrelevant for the unit test.
         */
//         @Override
//         public void push(JsonObject obj) {
//             pushed.add(obj);
//         }

        /**
         * Expose the protected method for testing
         */
//         public void callTraverseCollection(JsonObject jsonObj) {
//             super.traverseCollection(jsonObj);
//         }

        /**
         * expose the internal map for the test code (via the Map interface)
         */
//         Map<Long, JsonObject> getReferenceMap() {
//             return referenceTracker;
//         }
    }

    /* -----------------------------------------------------------------------
     * Dummy classes used to simulate convertible / non‑convertible target types.
     * -----------------------------------------------------------------------
     */
    static class ConvertibleClass {
    }

    static class UnconvertibleClass {
    }

    static class SomeClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the builder to obtain a concrete ReadOptions instance.
//         ReadOptions readOptions = ReadOptions.builder().build();
        resolver = new TestableMapResolver(readOptions, mockReferences, mockConverter);
    }

    /**
     * -----------------------------------------------------------------------
     *  Utility method to read a private field via reflection.
     * -----------------------------------------------------------------------
     */
    private static Object getPrivateField(Object instance, String fieldName) {
        try {
            Field f = instance.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(instance);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * -----------------------------------------------------------------------
     *  Test that an empty collection (null or zero‑length array) results in an early
     *  return – the JsonObject should remain untouched (no call to setFinished()).
     * -----------------------------------------------------------------------
     */
//     @Test
//     void shouldReturnEarlyWhenCollectionIsNullOrEmpty() {
//         // ---- null array -------------------------------------------------------
//         JsonObject nullArrayObj = spy(new JsonObject());
//         // simulate missing array
//         nullArrayObj.setJsonArray(null);
//         resolver.callTraverseCollection(nullArrayObj);
//         verify(nullArrayObj, never()).setFinished();
//         // ---- empty array ------------------------------------------------------
//         JsonObject emptyArrayObj = spy(new JsonObject());
//         // empty collection
//         emptyArrayObj.setJsonArray(new Object[0]);
//         resolver.callTraverseCollection(emptyArrayObj);
//         verify(emptyArrayObj, never()).setFinished();
//     }

    /**
     * -----------------------------------------------------------------------
     *  Test conversion of a JsonObject element inside a collection when:
     *  <ul>
     *      <li>the element has no @ref (referenceId == null)</li>
     *      <li>its declared Java type is convertible from Map</li>
     *  </ul>
     *  The resolver must replace the element with the converted value and invoke
     *  {@code setFinished()} on the element.
     * -----------------------------------------------------------------------
     */
//     @Test
//     void shouldConvertJsonObjectElementWhenConvertible() {
//         // ----- arrange ---------------------------------------------------------
//         JsonObject element = mock(com.cedarsoftware.io.JsonObject.class);
//         when(element.getReferenceId()).thenReturn(null);
//         when(element.getJavaType()).thenReturn(String.class);
//         // The converter claims it can convert Map -> String and returns a dummy value
//         when(mockConverter.isConversionSupportedFor(Map.class, String.class)).thenReturn(true);
//         when(mockConverter.convert(element, String.class)).thenReturn("converted-value");
//         // Collection JsonObject that holds the element
//         JsonObject collection = spy(new JsonObject());
//         collection.setJsonArray(new Object[] { element });
//         // ----- act -------------------------------------------------------------
//         resolver.callTraverseCollection(collection);
//         // ----- assert -----------------------------------------------------------
//         verify(mockConverter).isConversionSupportedFor(Map.class, String.class);
//         verify(mockConverter).convert(element, String.class);
//         verify(element).setFinished();
//         verify(collection).setFinished();
//         assertNull(getPrivateField(collection, "target"));
//         Object[] resulting = collection.getJsonArray();
//         assertEquals(1, resulting.length);
//         assertEquals("converted-value", resulting[0]);
//     }

    /* -----------------------------------------------------------------------
     2. Array element inside collection
    -----------------------------------------------------------------------
     */
//     @Test
//     void shouldPushNewJsonObjectWhenElementIsObjectArray() {
//         Object[] inner = new Object[] { "a", "b" };
//         JsonObject collection = spy(new JsonObject());
//         collection.setJsonArray(new Object[] { inner });
//         resolver.callTraverseCollection(collection);
//         assertEquals(1, resolver.pushed.size(), "push() should be invoked once");
//         JsonObject pushedObj = resolver.pushed.get(0);
//         assertArrayEquals(inner, pushedObj.getJsonArray(), "The pushed JsonObject must contain the original inner array");
//         verify(collection).setFinished();
//         assertNull(getPrivateField(collection, "target"));
//     }

    /* -----------------------------------------------------------------------
     3. JsonObject element without reference and without convertible type
    -----------------------------------------------------------------------
     */
//     @Test
//     void shouldPushWhenJsonObjectHasNoRefAndNoJavaType() {
//         JsonObject element = mock(com.cedarsoftware.io.JsonObject.class);
//         when(element.getReferenceId()).thenReturn(null);
//         when(element.getJavaType()).thenReturn(null);
//         JsonObject collection = spy(new JsonObject());
//         collection.setJsonArray(new Object[] { element });
//         resolver.callTraverseCollection(collection);
//         assertEquals(1, resolver.pushed.size());
//         assertSame(element, resolver.pushed.get(0));
//         verify(mockConverter, never()).isConversionSupportedFor(any(), any());
//         verify(element, never()).setFinished();
//         verify(collection).setFinished();
//         assertNull(getPrivateField(collection, "target"));
//     }

    /* -----------------------------------------------------------------------
     4. JsonObject element without reference but with non‑convertible type
    -----------------------------------------------------------------------
     */
//     @Test
//     void shouldPushWhenJsonObjectHasNonConvertibleJavaType() {
//         JsonObject element = mock(com.cedarsoftware.io.JsonObject.class);
//         when(element.getReferenceId()).thenReturn(null);
//         when(element.getJavaType()).thenReturn(SomeClass.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, SomeClass.class)).thenReturn(false);
//         JsonObject collection = spy(new JsonObject());
//         collection.setJsonArray(new Object[] { element });
//         resolver.callTraverseCollection(collection);
//         assertEquals(1, resolver.pushed.size());
//         assertSame(element, resolver.pushed.get(0));
//         verify(mockConverter).isConversionSupportedFor(Map.class, SomeClass.class);
//         verify(mockConverter, never()).convert(any(), any());
//         verify(element, never()).setFinished();
//         verify(collection).setFinished();
//         assertNull(getPrivateField(collection, "target"));
//     }

    /* -----------------------------------------------------------------------
     5. JsonObject element without reference but with convertible type
    -----------------------------------------------------------------------
     */
//     @Test
//     void shouldConvertWhenJsonObjectHasConvertibleJavaType() {
//         JsonObject element = mock(com.cedarsoftware.io.JsonObject.class);
//         when(element.getReferenceId()).thenReturn(null);
//         when(element.getJavaType()).thenReturn(ConvertibleClass.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, ConvertibleClass.class)).thenReturn(true);
//         ConvertibleClass converted = new ConvertibleClass();
//         when(mockConverter.convert(element, ConvertibleClass.class)).thenReturn(converted);
//         JsonObject collection = spy(new JsonObject());
//         collection.setJsonArray(new Object[] { element });
//         resolver.callTraverseCollection(collection);
//         verify(mockConverter).isConversionSupportedFor(Map.class, ConvertibleClass.class);
//         verify(mockConverter).convert(element, ConvertibleClass.class);
//         verify(element).setFinished();
//         assertTrue(resolver.pushed.isEmpty(), "push() must NOT be invoked for convertible element");
//         verify(collection).setFinished();
//         assertNull(getPrivateField(collection, "target"));
//         Object[] result = collection.getJsonArray();
//         assertEquals(1, result.length);
//         assertSame(converted, result[0]);
//     }

    /* -----------------------------------------------------------------------
     6. JsonObject element with reference – referenced object has no convertible type
    -----------------------------------------------------------------------
     */
//     @Test
//     void shouldReplaceWithReferenceWhenRefHasNoJavaType() {
//         JsonObject element = mock(com.cedarsoftware.io.JsonObject.class);
//         when(element.getReferenceId()).thenReturn(42L);
//         JsonObject refObject = mock(com.cedarsoftware.io.JsonObject.class);
//         when(refObject.getJavaType()).thenReturn(null);
//         resolver.getReferences().put(42L, refObject);
//         JsonObject collection = spy(new JsonObject());
//         collection.setJsonArray(new Object[] { element });
//         resolver.callTraverseCollection(collection);
//         assertTrue(resolver.pushed.isEmpty());
//         Object[] result = collection.getJsonArray();
//         assertSame(refObject, result[0]);
//         verify(mockConverter, never()).isConversionSupportedFor(any(), any());
//         verify(refObject, never()).setFinishedTarget(any(), anyBoolean());
//         verify(collection).setFinished();
//         assertNull(getPrivateField(collection, "target"));
//     }

    /* -----------------------------------------------------------------------
     7. JsonObject element with reference – referenced object has non‑convertible type
    -----------------------------------------------------------------------
     */
//     @Test
//     void shouldReplaceWithReferenceWhenRefHasNonConvertibleJavaType() {
//         JsonObject element = mock(com.cedarsoftware.io.JsonObject.class);
//         when(element.getReferenceId()).thenReturn(99L);
//         JsonObject refObject = mock(com.cedarsoftware.io.JsonObject.class);
//         when(refObject.getJavaType()).thenReturn(UnconvertibleClass.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, UnconvertibleClass.class)).thenReturn(false);
//         resolver.getReferences().put(99L, refObject);
//         JsonObject collection = spy(new JsonObject());
//         collection.setJsonArray(new Object[] { element });
//         resolver.callTraverseCollection(collection);
//         assertTrue(resolver.pushed.isEmpty());
//         Object[] result = collection.getJsonArray();
//         assertSame(refObject, result[0]);
//         verify(mockConverter).isConversionSupportedFor(Map.class, UnconvertibleClass.class);
//         verify(mockConverter, never()).convert(any(), any());
//         verify(refObject, never()).setFinishedTarget(any(), anyBoolean());
//         verify(collection).setFinished();
//         assertNull(getPrivateField(collection, "target"));
//     }

    /* -----------------------------------------------------------------------
     8. JsonObject element with reference – referenced object has convertible type
    -----------------------------------------------------------------------
     */
//     @Test
//     void shouldConvertReferencedObjectWhenConvertible() {
//         JsonObject element = mock(com.cedarsoftware.io.JsonObject.class);
//         when(element.getReferenceId()).thenReturn(7L);
//         JsonObject refObject = mock(com.cedarsoftware.io.JsonObject.class);
//         when(refObject.getJavaType()).thenReturn(ConvertibleClass.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, ConvertibleClass.class)).thenReturn(true);
//         ConvertibleClass converted = new ConvertibleClass();
//         when(mockConverter.convert(refObject, ConvertibleClass.class)).thenReturn(converted);
//         resolver.getReferences().put(7L, refObject);
//         JsonObject collection = spy(new JsonObject());
//         collection.setJsonArray(new Object[] { element });
//         resolver.callTraverseCollection(collection);
//         assertTrue(resolver.pushed.isEmpty());
//         verify(mockConverter).isConversionSupportedFor(Map.class, ConvertibleClass.class);
//         verify(mockConverter).convert(refObject, ConvertibleClass.class);
//         verify(refObject).setFinishedTarget(converted, true);
//         Object[] result = collection.getJsonArray();
//         assertSame(converted, result[0]);
//         verify(collection).setFinished();
//         assertNull(getPrivateField(collection, "target"));
//     }

    /* -----------------------------------------------------------------------
     9. Mixed collection handling
    -----------------------------------------------------------------------
     */
//     @Test
//     void shouldHandleMixedCollectionCorrectly() {
//         Object[] innerArray = new Object[] { 1, 2 };
//         JsonObject elem1 = mock(com.cedarsoftware.io.JsonObject.class);
//         when(elem1.getReferenceId()).thenReturn(null);
//         when(elem1.getJavaType()).thenReturn(SomeClass.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, SomeClass.class)).thenReturn(false);
//         JsonObject elem2 = mock(com.cedarsoftware.io.JsonObject.class);
//         when(elem2.getReferenceId()).thenReturn(55L);
//         JsonObject ref55 = mock(com.cedarsoftware.io.JsonObject.class);
//         when(ref55.getJavaType()).thenReturn(ConvertibleClass.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, ConvertibleClass.class)).thenReturn(true);
//         ConvertibleClass convertedRef55 = new ConvertibleClass();
//         when(mockConverter.convert(ref55, ConvertibleClass.class)).thenReturn(convertedRef55);
//         resolver.getReferences().put(55L, ref55);
//         JsonObject elem3 = mock(com.cedarsoftware.io.JsonObject.class);
//         when(elem3.getReferenceId()).thenReturn(56L);
//         JsonObject ref56 = mock(com.cedarsoftware.io.JsonObject.class);
//         when(ref56.getJavaType()).thenReturn(null);
//         resolver.getReferences().put(56L, ref56);
//         JsonObject collection = spy(new JsonObject());
//         collection.setJsonArray(new Object[] { innerArray, elem1, elem2, elem3 });
//         resolver.callTraverseCollection(collection);
//         // Expected pushes: inner array and elem1 (non‑convertible)
//         assertEquals(2, resolver.pushed.size(), "Two pushes expected");
//         JsonObject pushedArray = resolver.pushed.get(0);
//         assertArrayEquals(innerArray, pushedArray.getJsonArray());
//         assertSame(elem1, resolver.pushed.get(1));
//         verify(mockConverter).convert(ref55, ConvertibleClass.class);
//         verify(ref55).setFinishedTarget(convertedRef55, true);
//         Object[] result = collection.getJsonArray();
//         assertEquals(4, result.length);
//         assertArrayEquals(innerArray, (Object[]) result[0]);
//         assertSame(elem1, result[1]);
//         assertSame(convertedRef55, result[2]);
//         assertSame(ref56, result[3]);
//         verify(collection).setFinished();
//         assertNull(getPrivateField(collection, "target"));
//     }

    /* -----------------------------------------------------------------------
    10. Null jsonObj handling – expect NPE
    -----------------------------------------------------------------------
     */
//     @Test
//     void shouldThrowNPEWhenJsonObjectIsNull() {
//         assertThrows(NullPointerException.class, () -> resolver.callTraverseCollection(null), "Method should throw NPE when passed a null JsonObject");
//     }

    @Override
    public com.cedarsoftware.io.JsonObject get(Object key) {
        return delegate.get(key);
    }

//     @Override
//     public com.cedarsoftware.io.JsonObject put(Long key, JsonObject value) {
//         return delegate.put(key, value);
//     }

//     @Override
//     public Set<Entry<Long, JsonObject>> entrySet() {
//         return delegate.entrySet();
//     }

    // The rest of the Map methods are delegated to the internal map.
    @Override
    public boolean containsKey(Object key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return delegate.containsValue(value);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public void clear() {
        delegate.clear();
    }

    @Override
    public Set<Long> keySet() {
        return delegate.keySet();
    }

//     @Override
//     public Collection<JsonObject> values() {
//         return delegate.values();
//     }

    @Override
    public com.cedarsoftware.io.JsonObject remove(Object key) {
        return delegate.remove(key);
    }
}