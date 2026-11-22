package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import com.cedarsoftware.util.convert.Converter;
import org.mockito.junit.jupiter.MockitoSettings;
// <-- added
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// <-- make unused stubs acceptable
@MockitoSettings(strictness = Strictness.LENIENT)
class Resolver_traverseSpecificType_Test {

    // ----------------------------------------------------------------------
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferences;

    @Mock
    private Converter mockConverter;

    // ----------------------------------------------------------------------
    private TestResolver resolver;

    /**
     * Minimal concrete subclass of {@link Resolver} that records which traversal
     * method is invoked.  All abstract methods are implemented with simple
     * flag‑setting logic; the actual traversal work is not required for the
     * purpose of these unit tests.
     */
    private static class TestResolver extends Resolver {

        boolean arrayCalled = false;

        boolean collectionCalled = false;

        boolean mapCalled = false;

        boolean objectCalled = false;

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            arrayCalled = true;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            collectionCalled = true;
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // Not needed for these tests
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            mapCalled = true;
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
            objectCalled = true;
        }

        // ------------------------------------------------------------------
        // Stub implementations for other abstract members – they are not
        // exercised by the tests but must be present to make the class
        // concrete.
        // ------------------------------------------------------------------
        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
            // no‑op
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
            return null;
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }

        @Override
        public void cleanup() {
            // no‑op
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        public Object createInstanceUsingClassFactory(Class c, JsonObject jsonObj) {
            return null;
        }

        @Override
        public Converter getConverter() {
            return null;
        }

        @Override
        public ReadOptions getReadOptions() {
            return null;
        }

        @Override
        public ReferenceTracker getReferences() {
            return null;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return null;
        }

        @Override
        public void push(JsonObject jsonObject) {
            // no‑op
        }
    }

    // ----------------------------------------------------------------------
    private static final class OverlapCase {

        final String description;

        final boolean isArray;

        final boolean isCollection;

        final boolean isMap;

        final boolean expectArray;

        final boolean expectCollection;

        final boolean expectMap;

        final boolean expectObject;

        OverlapCase(String description, boolean isArray, boolean isCollection, boolean isMap, boolean expectArray, boolean expectCollection, boolean expectMap, boolean expectObject) {
            this.description = description;
            this.isArray = isArray;
            this.isCollection = isCollection;
            this.isMap = isMap;
            this.expectArray = expectArray;
            this.expectCollection = expectCollection;
            this.expectMap = expectMap;
            this.expectObject = expectObject;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test so that state does not leak
        resolver = new TestResolver(mockReadOptions, mockReferences, mockConverter);
    }

    // ----------------------------------------------------------------------
    private static Stream<OverlapCase> overlappingCases() {
        return Stream.of(new OverlapCase("array wins over collection and map", true, true, true, true, false, false, false), new OverlapCase("collection wins over map when array is false", false, true, true, false, true, false, false), new OverlapCase("array wins over map when collection is false", true, false, true, true, false, false, false));
    }

    // ----------------------------------------------------------------------
    @Test
    void traverseSpecificType_callsTraverseArray_whenJsonObjectIsArray() {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenReturn(true);
        when(json.isCollection()).thenReturn(false);
        when(json.isMap()).thenReturn(false);
        resolver.traverseSpecificType(json);
        assertTrue(resolver.arrayCalled, "traverseArray should have been called");
        assertFalse(resolver.collectionCalled, "traverseCollection should NOT have been called");
        assertFalse(resolver.mapCalled, "traverseMap should NOT have been called");
        assertFalse(resolver.objectCalled, "traverseObject should NOT have been called");
    }

    @Test
    void traverseSpecificType_callsTraverseCollection_whenJsonObjectIsCollection() {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenReturn(false);
        when(json.isCollection()).thenReturn(true);
        when(json.isMap()).thenReturn(false);
        resolver.traverseSpecificType(json);
        assertTrue(resolver.collectionCalled, "traverseCollection should have been called");
        assertFalse(resolver.arrayCalled, "traverseArray should NOT have been called");
        assertFalse(resolver.mapCalled, "traverseMap should NOT have been called");
        assertFalse(resolver.objectCalled, "traverseObject should NOT have been called");
    }

    @Test
    void traverseSpecificType_callsTraverseMap_whenJsonObjectIsMap() {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenReturn(false);
        when(json.isCollection()).thenReturn(false);
        when(json.isMap()).thenReturn(true);
        resolver.traverseSpecificType(json);
        assertTrue(resolver.mapCalled, "traverseMap should have been called");
        assertFalse(resolver.arrayCalled, "traverseArray should NOT have been called");
        assertFalse(resolver.collectionCalled, "traverseCollection should NOT have been called");
        assertFalse(resolver.objectCalled, "traverseObject should NOT have been called");
    }

    @Test
    void traverseSpecificType_callsTraverseObject_whenJsonObjectIsNoneOfTheAbove() {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenReturn(false);
        when(json.isCollection()).thenReturn(false);
        when(json.isMap()).thenReturn(false);
        resolver.traverseSpecificType(json);
        assertTrue(resolver.objectCalled, "traverseObject should have been called");
        assertFalse(resolver.arrayCalled, "traverseArray should NOT have been called");
        assertFalse(resolver.collectionCalled, "traverseCollection should NOT have been called");
        assertFalse(resolver.mapCalled, "traverseMap should NOT have been called");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("overlappingCases")
    void traverseSpecificType_shortCircuitsAccordingToFlags(OverlapCase c) {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenReturn(c.isArray);
        when(json.isCollection()).thenReturn(c.isCollection);
        when(json.isMap()).thenReturn(c.isMap);
        resolver.traverseSpecificType(json);
        // verify which traversal method was actually called
        assertEquals(c.expectArray, resolver.arrayCalled, "arrayCalled");
        assertEquals(c.expectCollection, resolver.collectionCalled, "collectionCalled");
        assertEquals(c.expectMap, resolver.mapCalled, "mapCalled");
        assertEquals(c.expectObject, resolver.objectCalled, "objectCalled");
        // verify short‑circuit: later flag methods must not be invoked
        if (c.isArray) {
            verify(json, never()).isCollection();
            verify(json, never()).isMap();
        } else if (c.isCollection) {
            verify(json, never()).isMap();
        }
    }

    // ----------------------------------------------------------------------
    @Test
    void traverseSpecificType_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> resolver.traverseSpecificType(null), "Expected NPE when jsonObj is null");
    }

    // ----------------------------------------------------------------------
    @Test
    void traverseSpecificType_isArrayThrows_propagatesException() {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenThrow(new IllegalStateException("boom"));
        // the other flags are irrelevant – they must never be called
        assertThrows(IllegalStateException.class, () -> resolver.traverseSpecificType(json));
        verify(json, never()).isCollection();
        verify(json, never()).isMap();
    }

    @Test
    void traverseSpecificType_isCollectionThrows_propagatesException() {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenReturn(false);
        when(json.isCollection()).thenThrow(new IllegalArgumentException("bad"));
        assertThrows(IllegalArgumentException.class, () -> resolver.traverseSpecificType(json));
        verify(json, never()).isMap();
    }

    @Test
    void traverseSpecificType_isMapThrows_propagatesException() {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenReturn(false);
        when(json.isCollection()).thenReturn(false);
        when(json.isMap()).thenThrow(new RuntimeException("map error"));
        assertThrows(RuntimeException.class, () -> resolver.traverseSpecificType(json));
    }

    // ----------------------------------------------------------------------
    @Test
    void traverseSpecificType_traverseArrayThrows_propagatesException() {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenReturn(true);
        when(json.isCollection()).thenReturn(false);
        when(json.isMap()).thenReturn(false);
        // spy the resolver so we can make traverseArray throw
        TestResolver spy = spy(resolver);
        doThrow(new UnsupportedOperationException("array not supported")).when(spy).traverseArray(json);
        assertThrows(UnsupportedOperationException.class, () -> spy.traverseSpecificType(json));
        // ensure other branches were not entered
        assertFalse(spy.collectionCalled);
        assertFalse(spy.mapCalled);
        assertFalse(spy.objectCalled);
    }

    @Test
    void traverseSpecificType_traverseCollectionThrows_propagatesException() {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenReturn(false);
        when(json.isCollection()).thenReturn(true);
        when(json.isMap()).thenReturn(false);
        TestResolver spy = spy(resolver);
        doThrow(new IllegalStateException("collection broken")).when(spy).traverseCollection(json);
        assertThrows(IllegalStateException.class, () -> spy.traverseSpecificType(json));
        assertFalse(spy.arrayCalled);
        assertFalse(spy.mapCalled);
        assertFalse(spy.objectCalled);
    }

    @Test
    void traverseSpecificType_traverseMapThrows_propagatesException() {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenReturn(false);
        when(json.isCollection()).thenReturn(false);
        when(json.isMap()).thenReturn(true);
        TestResolver spy = spy(resolver);
        doThrow(new NullPointerException("map NPE")).when(spy).traverseMap(json);
        assertThrows(NullPointerException.class, () -> spy.traverseSpecificType(json));
        assertFalse(spy.arrayCalled);
        assertFalse(spy.collectionCalled);
        assertFalse(spy.objectCalled);
    }

    @Test
    void traverseSpecificType_traverseObjectThrows_propagatesException() {
        JsonObject json = mock(JsonObject.class);
        when(json.isArray()).thenReturn(false);
        when(json.isCollection()).thenReturn(false);
        when(json.isMap()).thenReturn(false);
        TestResolver spy = spy(resolver);
        doThrow(new IllegalStateException("object error")).when(spy).traverseObject(json);
        assertThrows(IllegalStateException.class, () -> spy.traverseSpecificType(json));
        assertFalse(spy.arrayCalled);
        assertFalse(spy.collectionCalled);
        assertFalse(spy.mapCalled);
    }
}
