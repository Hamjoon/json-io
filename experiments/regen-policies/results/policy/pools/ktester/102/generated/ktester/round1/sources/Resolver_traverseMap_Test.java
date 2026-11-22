package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.Map;
import java.util.Collection;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.Converter;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Resolver_traverseMap_Test {

    // concrete test subclass
    private Resolver resolver;

    // mocked – no behaviour needed
    private ReadOptions readOptions;

    // mocked – no behaviour needed
    private ReferenceTracker references;

    // mocked – no behaviour needed
    private Converter converter;

    /**
     * A tiny concrete subclass of {@link Resolver} that provides no‑op
     * implementations for all abstract members.  This allows us to instantiate
     * the class and exercise the protected {@code traverseMap} method.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        // -----------------------------------------------------------------
        // Abstract methods – stubbed with minimal behaviour
        // -----------------------------------------------------------------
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
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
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
        protected void traverseObject(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        readOptions = mock(ReadOptions.class);
        references = mock(ReferenceTracker.class);
        converter = mock(Converter.class);
        resolver = new TestResolver(readOptions, references, converter);
    }

    /**
     * Retrieves the size of the private {@code mapsToRehash} collection from the
     * {@link Resolver} instance using reflection.
     */
    private int getMapsToRehashSize(Resolver resolver) throws Exception {
        Field field = Resolver.class.getDeclaredField("mapsToRehash");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<JsonObject> coll = (Collection<JsonObject>) field.get(resolver);
        return coll.size();
    }

    /**
     * Creates a fresh {@link JsonObject} instance and forces the {@code isFinished}
     * flag to the supplied value via reflection.
     */
    private JsonObject createJsonObject(boolean finished) throws Exception {
        // assumes a public no‑arg ctor
        JsonObject json = new JsonObject();
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(json, finished);
        return json;
    }

    @Test
    void traverseMap_ignoresAlreadyFinishedObject() throws Exception {
        // Build a real JsonObject with the flag set to true.
        JsonObject realJson = new JsonObject();
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(realJson, true);
        // invoke
        resolver.traverseMap(realJson);
        // mapsToRehash must stay empty
        assertEquals(0, getMapsToRehashSize(resolver));
    }

    @Test
    void traverseMap_ignoresObjectWithNullKeys() throws Exception {
        JsonObject json = mock(JsonObject.class);
        // stub the method (not the field) that reports the finished state
        when(json.isFinished()).thenReturn(false);
        // asTwoArrays returns entry with null keys (and null items)
        when(json.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(null, null));
        // invoke
        resolver.traverseMap(json);
        // No entry should have been added
        assertEquals(0, getMapsToRehashSize(resolver));
    }

    @Test
    void traverseMap_addsObjectWhenKeysAndValuesPresent() throws Exception {
        JsonObject json = mock(JsonObject.class);
        when(json.isFinished()).thenReturn(false);
        Object[] keys = new Object[] { "a", "b" };
        Object[] values = new Object[] { 1, 2 };
        when(json.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(keys, values));
        // invoke
        resolver.traverseMap(json);
        // The json object should now be stored for later re‑hashing
        assertEquals(1, getMapsToRehashSize(resolver));
    }

    @Test
    void traverseMap_nullJsonObject_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> resolver.traverseMap(null), "Calling traverseMap with null should throw NPE");
    }

    @Test
    void traverseMap_asTwoArraysReturnsNull_throwsNullPointerException() throws Exception {
        JsonObject json = createJsonObject(false);
        JsonObject spy = spy(json);
        // asTwoArrays() returns null → pair.getKey() dereference triggers NPE
        when(spy.asTwoArrays()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> resolver.traverseMap(spy), "Null entry from asTwoArrays() should cause NPE");
    }

    @Test
    void traverseMap_invalidKeyType_throwsClassCastException() throws Exception {
        JsonObject json = createJsonObject(false);
        JsonObject spy = spy(json);
        // Return a raw entry whose key is a String (not Object[])
        @SuppressWarnings("unchecked")
        Map.Entry rawEntry = new AbstractMap.SimpleEntry<>("notAnArray", new Object[] {});
        // unchecked cast
        when(spy.asTwoArrays()).thenReturn(rawEntry);
        assertThrows(ClassCastException.class, () -> resolver.traverseMap(spy), "Non‑array key should cause ClassCastException");
    }

    @Test
    void traverseMap_itemsNull_throwsNullPointerException() throws Exception {
        JsonObject json = createJsonObject(false);
        JsonObject spy = spy(json);
        Object[] keys = new Object[] { "k1", "k2" };
        // items array is null → buildCollection(null) leads to NPE inside that method
        when(spy.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(keys, null));
        assertThrows(NullPointerException.class, () -> resolver.traverseMap(spy), "Null items array should cause NPE when buildCollection is invoked");
    }
}
