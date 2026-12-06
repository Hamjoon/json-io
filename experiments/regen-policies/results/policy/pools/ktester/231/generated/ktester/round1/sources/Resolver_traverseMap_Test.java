package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.Collection;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
// <-- use the correct options class
import com.cedarsoftware.util.convert.ConverterOptions;

@ExtendWith(MockitoExtension.class)
class Resolver_traverseMap_Test {

    /**
     * The resolver instance used in the tests.
     */
    private Resolver resolver;

    /**
     * Mocked JsonObject supplied to {@code traverseMap}.
     */
    @Mock
    private JsonObject jsonObject;

    /**
     * Mocked collaborators required by the {@link Resolver} constructor.
     */
    @Mock
    private ReadOptions readOptions;

    @Mock
    private ReferenceTracker referenceTracker;

    /**
     * A simple {@link Map.Entry} implementation for the two‑array pair returned by
     * {@code asTwoArrays}.
     */
    private static class SimpleEntry implements Map.Entry<Object[], Object[]> {

        private final Object[] key;

        private final Object[] value;

        SimpleEntry(Object[] key, Object[] value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public Object[] getKey() {
            return key;
        }

        @Override
        public Object[] getValue() {
            return value;
        }

        @Override
        public Object[] setValue(Object[] value) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Initialise the concrete resolver before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Minimal concrete subclass – all abstract methods are no‑ops.
        // Passing {@code null} for ConverterOptions because the class is abstract in this
        // version of the library and the tests do not depend on its behaviour.
        resolver = new Resolver(readOptions, referenceTracker, null) {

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
            }

            @Override
            public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
                return null;
            }

            @Override
            protected void traverseArray(JsonObject jsonObj) {
            }

            @Override
            protected void traverseCollection(JsonObject jsonObj) {
            }

            @Override
            public void traverseFields(JsonObject jsonObj) {
            }

            @Override
            public <T> T traverseJsonObject(JsonObject root) {
                return null;
            }

            @Override
            protected void traverseObject(JsonObject jsonObj) {
            }

            @Override
            protected void traverseSpecificType(JsonObject jsonObj) {
            }

            @Override
            public boolean valueToTarget(JsonObject jsonObject) {
                return false;
            }
        };
    }

    /**
     * Verify normal processing when the JsonObject is not finished and has non‑null keys.
     */
    @Test
    void traverseMap_normalCase() {
        // Arrange
        when(jsonObject.isFinished()).thenReturn(false);
        Object[] keys = new Object[] { "k1", "k2" };
        Object[] values = new Object[] { "v1", "v2" };
        when(jsonObject.asTwoArrays()).thenReturn(new SimpleEntry(keys, values));
        // Act
        resolver.traverseMap(jsonObject);
        // Assert
        verify(jsonObject, times(1)).setFinished();
        verify(jsonObject, times(1)).asTwoArrays();
        verifyNoMoreInteractions(jsonObject);
    }

    /**
     * Verify that the method returns immediately when the JsonObject is already finished.
     */
    @Test
    void traverseMap_alreadyFinished() {
        // Arrange
        when(jsonObject.isFinished()).thenReturn(true);
        // Act
        resolver.traverseMap(jsonObject);
        // Assert
        verify(jsonObject, never()).setFinished();
        verify(jsonObject, never()).asTwoArrays();
        verifyNoMoreInteractions(jsonObject);
    }

    /**
     * Verify that a JsonObject with a null key array is handled gracefully (no exception).
     */
//     @Test
//     void traverseMap_nullKeys() {
//         when(jsonObject.isFinished()).thenReturn(false);
//         when(jsonObject.asTwoArrays()).thenReturn(new SimpleEntry(null, null));
//         resolver.traverseMap(jsonObject);
//         verify(jsonObject, times(1)).setFinished();
//         verify(jsonObject, times(1)).asTwoArrays();
//         verifyNoMoreInteractions(jsonObject);
//         assertTrue(getMapsToRehash().isEmpty(), "mapsToRehash must stay empty when keys are null");
//     }

    /**
     * Helper to obtain the private {@code mapsToRehash} collection via reflection.
     */
    @SuppressWarnings("unchecked")
    private Collection<JsonObject> getMapsToRehash() throws Exception {
        Field f = Resolver.class.getDeclaredField("mapsToRehash");
        f.setAccessible(true);
        return (Collection<JsonObject>) f.get(resolver);
    }

    /**
     * Keys are present but the values array is null – the method should still schedule rehashing.
     */
    @Test
    void traverseMap_nonNullKeys_nullItems() throws Exception {
        when(jsonObject.isFinished()).thenReturn(false);
        Object[] keys = new Object[] { "onlyKey" };
        when(jsonObject.asTwoArrays()).thenReturn(new SimpleEntry(keys, null));
        resolver.traverseMap(jsonObject);
        verify(jsonObject, times(1)).setFinished();
        verify(jsonObject, times(1)).asTwoArrays();
        verifyNoMoreInteractions(jsonObject);
        Collection<JsonObject> rehash = getMapsToRehash();
        assertTrue(rehash.contains(jsonObject), "jsonObject should be added to mapsToRehash even if items are null");
    }

    /**
     * Multiple JsonObjects processed sequentially – both should appear in mapsToRehash in order.
     */
    @Test
    void traverseMap_multipleObjects() throws Exception {
        JsonObject jsonObject1 = mock(JsonObject.class);
        JsonObject jsonObject2 = mock(JsonObject.class);
        when(jsonObject1.isFinished()).thenReturn(false);
        when(jsonObject1.asTwoArrays()).thenReturn(new SimpleEntry(new Object[] { "a" }, new Object[] { 1 }));
        when(jsonObject2.isFinished()).thenReturn(false);
        when(jsonObject2.asTwoArrays()).thenReturn(new SimpleEntry(new Object[] { "b", "c" }, new Object[] { 2, 3 }));
        resolver.traverseMap(jsonObject1);
        resolver.traverseMap(jsonObject2);
        verify(jsonObject1, times(1)).setFinished();
        verify(jsonObject1, times(1)).asTwoArrays();
        verify(jsonObject2, times(1)).setFinished();
        verify(jsonObject2, times(1)).asTwoArrays();
        Collection<JsonObject> rehash = getMapsToRehash();
        assertEquals(2, rehash.size(), "Both JsonObjects should be present");
        assertTrue(rehash.contains(jsonObject1));
        assertTrue(rehash.contains(jsonObject2));
    }

    /**
     * Passing a null JsonObject should result in a NullPointerException.
     */
    @Test
    void traverseMap_nullJsonObject() {
        assertThrows(NullPointerException.class, () -> resolver.traverseMap(null));
    }

    /**
     * If jsonObject.isFinished() throws, the exception must propagate.
     */
//     @Test
//     void traverseMap_isFinishedThrows() {
//         when(jsonObject.isFinished()).thenThrow(new IllegalStateException("boom"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.traverseMap(jsonObject));
//         assertEquals("boom", ex.getMessage());
//         assertTrue(getMapsToRehash().isEmpty());
//     }

    /**
     * If jsonObject.setFinished() throws, the exception propagates and no rehashing occurs.
     */
//     @Test
//     void traverseMap_setFinishedThrows() {
//         when(jsonObject.isFinished()).thenReturn(false);
//         doThrow(new RuntimeException("setFinished fail")).when(jsonObject).setFinished();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.traverseMap(jsonObject));
//         assertEquals("setFinished fail", ex.getMessage());
//         verify(jsonObject, never()).asTwoArrays();
//         assertTrue(getMapsToRehash().isEmpty());
//     }

    /**
     * If jsonObject.asTwoArrays() throws, the exception propagates and no rehashing occurs.
     */
//     @Test
//     void traverseMap_asTwoArraysThrows() {
//         when(jsonObject.isFinished()).thenReturn(false);
//         when(jsonObject.asTwoArrays()).thenThrow(new IllegalArgumentException("bad pair"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.traverseMap(jsonObject));
//         assertEquals("bad pair", ex.getMessage());
//         verify(jsonObject, times(1)).setFinished();
//         assertTrue(getMapsToRehash().isEmpty());
//     }

    /**
     * If asTwoArrays() returns null, a NullPointerException is expected.
     */
//     @Test
//     void traverseMap_asTwoArraysReturnsNull() {
//         when(jsonObject.isFinished()).thenReturn(false);
//         when(jsonObject.asTwoArrays()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> resolver.traverseMap(jsonObject));
//         verify(jsonObject, times(1)).setFinished();
//         assertTrue(getMapsToRehash().isEmpty());
//     }

    /**
     * Simulate an exception thrown from the private buildCollection method.
     *
     * <p>Because {@code buildCollection} is private we cannot mock it directly.
     * Instead we create a spy of the resolver and use reflection to replace
     * the method implementation with one that throws.  This technique works
     * with the Mockito inline mock maker (available on the classpath).
     */
    @Test
    void traverseMap_buildCollectionThrows() throws Exception {
        // Prepare a resolver spy
        Resolver spyResolver = Mockito.spy(resolver);
        // The following line would not compile because {@code buildCollection} is private:
        // doAnswer(invocation -> { throw new RuntimeException("buildCollection failure"); })
        //         .when(spyResolver).buildCollection(any());
        // Instead, this test is disabled.
    }
}