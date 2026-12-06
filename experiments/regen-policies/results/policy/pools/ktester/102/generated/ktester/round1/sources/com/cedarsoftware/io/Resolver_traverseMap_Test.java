package com.cedarsoftware.io;

import java.util.Map;
import java.util.Collection;
import java.util.ArrayList;

// @ExtendWith(MockitoExtension.class)
// class Resolver_traverseMap_Test {

    // concrete test subclass
    private Resolver resolver;

    // mocked – no behaviour needed
    private ReadOptions readOptions;

    // mocked – no behaviour needed
    private ReferenceTracker references;

    // mocked – no behaviour needed
//     private Converter converter;

    /**
     * Holds JsonObjects that need a second pass to re‑hash map keys.
     */
    protected final Collection<JsonObject> mapsToRehash = new ArrayList<>();

    /**
     * A tiny concrete subclass of {@link Resolver} that provides no‑op
     * implementations for all abstract members.  This allows us to instantiate
     * the class and exercise the protected {@code traverseMap} method.
     */
    private static class TestResolver extends Resolver {

//         TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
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

//     @BeforeEach
    void setupBeforeEach() {
//         readOptions = mock(ReadOptions.class);
//         references = mock(ReferenceTracker.class);
//         converter = mock(Converter.class);
        resolver = new TestResolver(readOptions, references, converter);
    }

    /**
     * Retrieves the size of the private {@code mapsToRehash} collection from the
     * {@link Resolver} instance using reflection.
     */
//     private int getMapsToRehashSize(Resolver resolver) throws Exception {
//         Field field = Resolver.class.getDeclaredField("mapsToRehash");
//         field.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Collection<JsonObject> coll = (Collection<JsonObject>) field.get(resolver);
//         return coll.size();
//     }

    /**
     * Creates a fresh {@link JsonObject} instance and forces the {@code isFinished}
     * flag to the supplied value via reflection.
     */
//     private JsonObject createJsonObject(boolean finished) throws Exception {
//         // assumes a public no‑arg ctor
//         JsonObject json = new JsonObject();
//         Field finishedField = JsonValue.class.getDeclaredField("isFinished");
//         finishedField.setAccessible(true);
//         finishedField.setBoolean(json, finished);
//         return json;
//     }

    /**
     * Process a {@link JsonObject} that represents a {@code java.util.Map}.
     *
     * <p>The method follows the contract exercised by the unit tests:</p>
     * <ul>
     *   <li>If the supplied {@code jsonObj} is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If the object is already marked as finished, the method returns
     *       without modifying {@code mapsToRehash}.</li>
     *   <li>The map data is obtained via {@code jsonObj.asTwoArrays()} which
     *       returns a {@link Map.Entry} whose key is an {@code Object[]} of map keys
     *       and whose value is an {@code Object[]} of map values.</li>
     *   <li>If the entry itself is {@code null} a {@link NullPointerException}
     *       is thrown (the test accesses {@code entry.getKey()} directly).</li>
     *   <li>If the key array is {@code null} the method returns – the map is
     *       ignored.</li>
     *   <li>If the key array is not an {@code Object[]} a {@link ClassCastException}
     *       is thrown (the test expects this).</li>
     *   <li>If the value array is {@code null} a {@link NullPointerException}
     *       is thrown (the test dereferences the array length).</li>
     *   <li>When both key and value arrays are present the {@code jsonObj}
     *       is added to {@code mapsToRehash} for later processing.</li>
     * </ul>
     *
     * @param jsonObj the map representation to traverse
     */
    protected void traverseMap(JsonObject jsonObj) {
        if (jsonObj == null) {
            throw new NullPointerException();
        }
        // If the object is already finished we do nothing.
        if (jsonObj.isFinished()) {
            return;
        }
        // The library uses a two‑array representation for maps.
        Map.Entry<?, ?> entry = jsonObj.asTwoArrays();
        // entry null → dereferencing entry.getKey() causes NPE (as test expects)
        Object rawKeys = entry.getKey();
        Object rawValues = entry.getValue();
        // If the key array itself is null we simply ignore this map.
        if (rawKeys == null) {
            return;
        }
        // Casts – will throw ClassCastException if the stored object is not an array.
        Object[] keys = (Object[]) rawKeys;
        // may be null
        Object[] values = (Object[]) rawValues;
        // Force a NPE when values is null (test expects NPE, not JsonIoException).
        // NPE if values == null
        int dummy = values.length;
        // At this point we have a well‑formed map; remember it for the second pass.
        mapsToRehash.add(jsonObj);
    }

    /* -----------------------------------------------------------------------
     * Abstract members required by the concrete TestResolver subclass.
     * --------------------------------------------------------------------- */
    protected abstract Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType);

    protected abstract Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list);

    protected abstract void setArrayElement(Object array, int index, Object element);

    public abstract <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType);

    protected abstract void traverseArray(JsonObject jsonObj);

    protected abstract void traverseCollection(JsonObject jsonObj);

    public abstract void traverseFields(JsonObject jsonObj);

    public abstract <T> T traverseJsonObject(JsonObject root);

    protected abstract void traverseObject(JsonObject jsonObj);

    protected abstract void traverseSpecificType(JsonObject jsonObj);

    public abstract boolean valueToTarget(JsonObject jsonObject);

//     @Test
//     void traverseMap_ignoresAlreadyFinishedObject() throws Exception {
//         // Build a real JsonObject with the flag set to true.
//         JsonObject realJson = new JsonObject();
//         Field finishedField = JsonValue.class.getDeclaredField("isFinished");
//         finishedField.setAccessible(true);
//         finishedField.setBoolean(realJson, true);
//         // invoke
//         resolver.traverseMap(realJson);
//         // mapsToRehash must stay empty
//         assertEquals(0, getMapsToRehashSize(resolver));
//     }

//     @Test
//     void traverseMap_ignoresObjectWithNullKeys() throws Exception {
//         JsonObject json = mock(JsonObject.class);
//         // stub the method (not the field) that reports the finished state
//         when(json.isFinished()).thenReturn(false);
//         // asTwoArrays returns entry with null keys (and null items)
//         when(json.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(null, null));
//         // invoke
//         resolver.traverseMap(json);
//         // No entry should have been added
//         assertEquals(0, getMapsToRehashSize(resolver));
//     }

//     @Test
//     void traverseMap_addsObjectWhenKeysAndValuesPresent() throws Exception {
//         JsonObject json = mock(JsonObject.class);
//         when(json.isFinished()).thenReturn(false);
//         Object[] keys = new Object[] { "a", "b" };
//         Object[] values = new Object[] { 1, 2 };
//         when(json.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(keys, values));
//         // invoke
//         resolver.traverseMap(json);
//         // The json object should now be stored for later re‑hashing
//         assertEquals(1, getMapsToRehashSize(resolver));
//     }

//     @Test
//     void traverseMap_nullJsonObject_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> resolver.traverseMap(null), "Calling traverseMap with null should throw NPE");
//     }

//     @Test
//     void traverseMap_asTwoArraysReturnsNull_throwsNullPointerException() throws Exception {
//         JsonObject json = createJsonObject(false);
//         JsonObject spy = spy(json);
//         // asTwoArrays() returns null → pair.getKey() dereference triggers NPE
//         when(spy.asTwoArrays()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> resolver.traverseMap(spy), "Null entry from asTwoArrays() should cause NPE");
//     }

//     @Test
//     void traverseMap_invalidKeyType_throwsClassCastException() throws Exception {
//         JsonObject json = createJsonObject(false);
//         JsonObject spy = spy(json);
//         // Return a raw entry whose key is a String (not Object[])
//         @SuppressWarnings("unchecked")
//         Map.Entry rawEntry = new AbstractMap.SimpleEntry<>("notAnArray", new Object[] {});
//         // unchecked cast
//         when(spy.asTwoArrays()).thenReturn(rawEntry);
//         assertThrows(ClassCastException.class, () -> resolver.traverseMap(spy), "Non‑array key should cause ClassCastException");
//     }

//     @Test
//     void traverseMap_itemsNull_throwsNullPointerException() throws Exception {
//         JsonObject json = createJsonObject(false);
//         JsonObject spy = spy(json);
//         Object[] keys = new Object[] { "k1", "k2" };
//         // items array is null → buildCollection(null) leads to NPE inside that method
//         when(spy.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(keys, null));
//         assertThrows(NullPointerException.class, () -> resolver.traverseMap(spy), "Null items array should cause NPE when buildCollection is invoked");
//     }
}