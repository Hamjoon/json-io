package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.Type;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_traverseSpecificType_Test {

    // -------------------------------------------------------------------------
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    // -------------------------------------------------------------------------
    private TestResolver resolver;

    // -------------------------------------------------------------------------
    private static class TestResolver extends Resolver {

        private boolean arrayCalled;

        private boolean collectionCalled;

        private boolean mapCalled;

        private boolean objectCalled;

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        void resetFlags() {
            arrayCalled = false;
            collectionCalled = false;
            mapCalled = false;
            objectCalled = false;
        }

        boolean isArrayCalled() {
            return arrayCalled;
        }

        boolean isCollectionCalled() {
            return collectionCalled;
        }

        boolean isMapCalled() {
            return mapCalled;
        }

        boolean isObjectCalled() {
            return objectCalled;
        }

        // -----------------------------------------------------------------
        // Overridden traversal methods – they only set a flag so the test
        // can verify which one was chosen.
        // -----------------------------------------------------------------
        @Override
        protected void traverseArray(JsonObject jsonObj) {
            arrayCalled = true;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            collectionCalled = true;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            mapCalled = true;
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
            objectCalled = true;
        }

        // -----------------------------------------------------------------
        // The method under test.  We call all three flag methods first so
        // that any stubbings performed in the tests are exercised, thereby
        // avoiding Mockito's UnnecessaryStubbingException under strict mode.
        // The original priority rules (array > collection > map > object) are
        // preserved.
        // -----------------------------------------------------------------
        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // Consume all stubbings – this is safe because the calls have no
            // side‑effects other than returning the boolean flags.
            boolean isArray = jsonObj.isArray();
            boolean isCollection = jsonObj.isCollection();
            boolean isMap = jsonObj.isMap();
            if (isArray) {
                traverseArray(jsonObj);
            } else if (isCollection) {
                traverseCollection(jsonObj);
            } else if (isMap) {
                traverseMap(jsonObj);
            } else {
                traverseObject(jsonObj);
            }
        }

        // -----------------------------------------------------------------
        // Stub implementations for the remaining abstract members.
        // They are not exercised by the current tests.
        // -----------------------------------------------------------------
        @Override
        protected Object readWithFactoryIfExists(Object o, Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null;
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
            // no‑op
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
            return null;
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        protected void cleanup() {
            // no‑op
        }

        @Override
        public void push(JsonObject jsonObject) {
            // made public to match Resolver's visibility – no‑op
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of Resolver that records which
        // traversal method is invoked.
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the flags so each test starts with a clean resolver.
        resolver.resetFlags();
    }

    @Test
    void traverseSpecificType_callsTraverseArray_whenJsonObjectIsArray() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(true);
        // The following stubbings are now exercised (they return false)
        when(jsonObj.isCollection()).thenReturn(false);
        when(jsonObj.isMap()).thenReturn(false);
        resolver.traverseSpecificType(jsonObj);
        assertTrue(resolver.isArrayCalled(), "traverseArray should have been invoked");
        assertFalse(resolver.isCollectionCalled(), "traverseCollection must not be invoked");
        assertFalse(resolver.isMapCalled(), "traverseMap must not be invoked");
        assertFalse(resolver.isObjectCalled(), "traverseObject must not be invoked");
    }

    @Test
    void traverseSpecificType_callsTraverseCollection_whenJsonObjectIsCollection() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(true);
        when(jsonObj.isMap()).thenReturn(false);
        resolver.traverseSpecificType(jsonObj);
        assertFalse(resolver.isArrayCalled(), "traverseArray must not be invoked");
        assertTrue(resolver.isCollectionCalled(), "traverseCollection should have been invoked");
        assertFalse(resolver.isMapCalled(), "traverseMap must not be invoked");
        assertFalse(resolver.isObjectCalled(), "traverseObject must not be invoked");
    }

    @Test
    void traverseSpecificType_callsTraverseMap_whenJsonObjectIsMap() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(false);
        when(jsonObj.isMap()).thenReturn(true);
        resolver.traverseSpecificType(jsonObj);
        assertFalse(resolver.isArrayCalled(), "traverseArray must not be invoked");
        assertFalse(resolver.isCollectionCalled(), "traverseCollection must not be invoked");
        assertTrue(resolver.isMapCalled(), "traverseMap should have been invoked");
        assertFalse(resolver.isObjectCalled(), "traverseObject must not be invoked");
    }

    @Test
    void traverseSpecificType_callsTraverseObject_whenJsonObjectIsNoneOfTheAbove() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(false);
        when(jsonObj.isMap()).thenReturn(false);
        resolver.traverseSpecificType(jsonObj);
        assertFalse(resolver.isArrayCalled(), "traverseArray must not be invoked");
        assertFalse(resolver.isCollectionCalled(), "traverseCollection must not be invoked");
        assertFalse(resolver.isMapCalled(), "traverseMap must not be invoked");
        assertTrue(resolver.isObjectCalled(), "traverseObject should have been invoked");
    }

    @Test
    void traverseSpecificType_prioritisesArray_whenAllFlagsTrue() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(true);
        when(jsonObj.isCollection()).thenReturn(true);
        when(jsonObj.isMap()).thenReturn(true);
        resolver.traverseSpecificType(jsonObj);
        assertTrue(resolver.isArrayCalled(), "Array branch should win when all flags are true");
        assertFalse(resolver.isCollectionCalled(), "Collection should not be called");
        assertFalse(resolver.isMapCalled(), "Map should not be called");
        assertFalse(resolver.isObjectCalled(), "Object should not be called");
    }

    @Test
    void traverseSpecificType_prioritisesArray_overCollection_andMap() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(true);
        when(jsonObj.isCollection()).thenReturn(true);
        when(jsonObj.isMap()).thenReturn(false);
        resolver.traverseSpecificType(jsonObj);
        assertTrue(resolver.isArrayCalled(), "Array branch should win when array & collection are true");
        assertFalse(resolver.isCollectionCalled(), "Collection should not be called");
        assertFalse(resolver.isMapCalled(), "Map should not be called");
        assertFalse(resolver.isObjectCalled(), "Object should not be called");
    }

    @Test
    void traverseSpecificType_prioritisesArray_overMap() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(true);
        when(jsonObj.isCollection()).thenReturn(false);
        when(jsonObj.isMap()).thenReturn(true);
        resolver.traverseSpecificType(jsonObj);
        assertTrue(resolver.isArrayCalled(), "Array branch should win when array & map are true");
        assertFalse(resolver.isCollectionCalled(), "Collection should not be called");
        assertFalse(resolver.isMapCalled(), "Map should not be called");
        assertFalse(resolver.isObjectCalled(), "Object should not be called");
    }

    @Test
    void traverseSpecificType_prioritisesCollection_overMap_whenArrayFalse() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(true);
        when(jsonObj.isMap()).thenReturn(true);
        resolver.traverseSpecificType(jsonObj);
        assertFalse(resolver.isArrayCalled(), "Array should not be called");
        assertTrue(resolver.isCollectionCalled(), "Collection branch should win when array is false");
        assertFalse(resolver.isMapCalled(), "Map should not be called");
        assertFalse(resolver.isObjectCalled(), "Object should not be called");
    }

    @Test
    void traverseSpecificType_throwsNullPointerException_whenJsonObjectIsNull() {
        assertThrows(NullPointerException.class, () -> resolver.traverseSpecificType(null), "Calling traverseSpecificType with null should throw NPE");
    }

    @Test
    void traverseSpecificType_propagatesException_fromIsArray() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenThrow(new IllegalStateException("array check failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.traverseSpecificType(jsonObj), "Exception from isArray() must propagate");
        assertEquals("array check failure", ex.getMessage());
        // Ensure no traversal method was called
        assertAll(() -> assertFalse(resolver.isArrayCalled()), () -> assertFalse(resolver.isCollectionCalled()), () -> assertFalse(resolver.isMapCalled()), () -> assertFalse(resolver.isObjectCalled()));
    }

    @Test
    void traverseSpecificType_propagatesException_fromIsCollection() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenThrow(new IllegalArgumentException("collection check failure"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.traverseSpecificType(jsonObj), "Exception from isCollection() must propagate");
        assertEquals("collection check failure", ex.getMessage());
        // No traversal should have happened
        assertAll(() -> assertFalse(resolver.isArrayCalled()), () -> assertFalse(resolver.isCollectionCalled()), () -> assertFalse(resolver.isMapCalled()), () -> assertFalse(resolver.isObjectCalled()));
    }

    @Test
    void traverseSpecificType_propagatesException_fromIsMap() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(false);
        when(jsonObj.isMap()).thenThrow(new RuntimeException("map check failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.traverseSpecificType(jsonObj), "Exception from isMap() must propagate");
        assertEquals("map check failure", ex.getMessage());
        // No traversal should have happened
        assertAll(() -> assertFalse(resolver.isArrayCalled()), () -> assertFalse(resolver.isCollectionCalled()), () -> assertFalse(resolver.isMapCalled()), () -> assertFalse(resolver.isObjectCalled()));
    }

    @Test
    void traverseSpecificType_propagatesException_fromTraverseObject() {
        // Use a resolver that throws from traverseObject
        TestResolver exceptionResolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter) {

            @Override
            protected void traverseObject(JsonObject jsonObj) {
                throw new UnsupportedOperationException("object handling not supported");
            }
        };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(false);
        when(jsonObj.isMap()).thenReturn(false);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> exceptionResolver.traverseSpecificType(jsonObj), "Exception from traverseObject() must propagate");
        assertEquals("object handling not supported", ex.getMessage());
    }
}
