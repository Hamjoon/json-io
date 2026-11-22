package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class JsonObject_setKeys_Test {

    private JsonObject jsonObject;

    /* ---------------------------------------------------------------------- */
    private static class Dummy {

        private final String name;

        Dummy(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Dummy))
                return false;
            Dummy dummy = (Dummy) o;
            return name.equals(dummy.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }

        @Override
        public String toString() {
            return "Dummy{" + "name='" + name + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        jsonObject = null;
    }

    /**
     * Helper to read the private {@code hash} field via reflection.
     */
    private Integer getInternalHash(JsonObject obj) throws Exception {
        Field f = JsonObject.class.getDeclaredField("hash");
        f.setAccessible(true);
        return (Integer) f.get(obj);
    }

    private static Stream<Object[]> validArrayProvider() {
        return Stream.of(// standard Object[]
        new Object[] { new Object[] { "a", "b", "c" } }, // empty Object[]
        new Object[] { new Object[0] }, // null elements
        new Object[] { new Object[] { null, null } }, // multi‑dimensional
        new Object[] { new Object[][] { { "x", "y" }, { "z" } } }, // custom object array
        new Object[] { new Dummy[] { new Dummy("d1"), new Dummy("d2") } });
    }

    @Test
    void setKeys_nullArgument_throwsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonObject.setKeys(null));
        assertTrue(ex.getMessage().contains("cannot be null"));
    }

    @Test
    void setKeys_nonArrayArgument_throwsJsonIoException() {
        Object notAnArray = "I am not an array";
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonObject.setKeys((Object[]) notAnArray));
        // The method first checks for null, then for array type, so we need to pass a non‑array
        // object that is cast to Object[] to trigger the type check inside the method.
        // The cast will compile but at runtime the method receives a non‑array instance.
        assertTrue(ex.getMessage().contains("must be an array"));
    }

    @Test
    void setKeys_validArray_assignsKeysAndResetsHash() {
        Object[] firstKeys = new Object[] { "alpha", "beta" };
        jsonObject.setKeys(firstKeys);
        // Verify that the keys were stored (the same reference is returned by getKeys)
        assertSame(firstKeys, jsonObject.getKeys());
        // Capture hash code after first assignment
        int hashAfterFirst = jsonObject.hashCode();
        // Change the keys
        Object[] secondKeys = new Object[] { "gamma" };
        jsonObject.setKeys(secondKeys);
        // Verify that the new keys are stored
        assertSame(secondKeys, jsonObject.getKeys());
        // The internal hash should have been cleared and recomputed, so hashCode should differ
        int hashAfterSecond = jsonObject.hashCode();
        assertNotEquals(hashAfterFirst, hashAfterSecond, "hashCode should change after setKeys is called with a different array");
    }

    @Test
    void setKeys_emptyArray_storesArrayAndClearsHash() throws Exception {
        Object[] empty = new Object[0];
        jsonObject.setKeys(empty);
        assertSame(empty, jsonObject.getKeys());
        // After setting, the internal cached hash must be null.
        assertNull(getInternalHash(jsonObject));
    }

    @Test
    void setKeys_arrayWithNullElements_storesArrayUnchanged() throws Exception {
        Object[] withNulls = new Object[] { null, null };
        jsonObject.setKeys(withNulls);
        assertSame(withNulls, jsonObject.getKeys());
        assertArrayEquals(withNulls, jsonObject.getKeys());
        // Cached hash cleared.
        assertNull(getInternalHash(jsonObject));
    }

    @Test
    void setKeys_multiDimensionalArray_storesReference() throws Exception {
        Object[][] multi = new Object[][] { { "x", "y" }, { "z" } };
        jsonObject.setKeys(multi);
        assertSame(multi, jsonObject.getKeys());
        // Verify that the stored reference is indeed the same multi‑dimensional array.
        assertArrayEquals(multi, (Object[][]) jsonObject.getKeys());
        assertNull(getInternalHash(jsonObject));
    }

    @Test
    void setKeys_customObjectArray_storesObjectsIntact() throws Exception {
        Dummy d1 = new Dummy("first");
        Dummy d2 = new Dummy("second");
        Object[] dummies = new Object[] { d1, d2 };
        jsonObject.setKeys(dummies);
        assertSame(dummies, jsonObject.getKeys());
        assertEquals(d1, jsonObject.getKeys()[0]);
        assertEquals(d2, jsonObject.getKeys()[1]);
        assertNull(getInternalHash(jsonObject));
    }

    @Test
    void setKeys_singleElementArray_hashRecomputed() {
        Object[] single = new Object[] { "only" };
        jsonObject.setKeys(single);
        // First hash computation.
        int firstHash = jsonObject.hashCode();
        // Second computation should be identical because the underlying keys haven't changed.
        int secondHash = jsonObject.hashCode();
        assertEquals(firstHash, secondHash);
    }

    @Test
    void setKeys_hashClearedAfterPriorHashComputation() throws Exception {
        // First call to setKeys and compute hash.
        Object[] first = new Object[] { "initial" };
        jsonObject.setKeys(first);
        // forces hash field to be set
        int cachedHash = jsonObject.hashCode();
        // Verify hash field is non‑null.
        assertNotNull(getInternalHash(jsonObject));
        // Second call with a different array.
        Object[] second = new Object[] { "new" };
        jsonObject.setKeys(second);
        // After setKeys, the internal hash must be cleared.
        assertNull(getInternalHash(jsonObject));
        // New hash should differ from the previous cached value.
        int newHash = jsonObject.hashCode();
        assertNotEquals(cachedHash, newHash);
    }

    @ParameterizedTest
    @MethodSource("validArrayProvider")
    void setKeys_variousValidArrays_storesReferenceAndClearsHash(Object[] keys) throws Exception {
        jsonObject.setKeys(keys);
        // The same reference must be returned by getKeys().
        assertSame(keys, jsonObject.getKeys());
        // Cached hash must be cleared after each successful call.
        assertNull(getInternalHash(jsonObject));
    }
}
