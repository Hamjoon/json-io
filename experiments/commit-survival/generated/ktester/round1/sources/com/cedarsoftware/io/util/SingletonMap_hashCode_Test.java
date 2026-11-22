package com.cedarsoftware.io.util;

// @ExtendWith(MockitoExtension.class)
class SingletonMapHashCodeTest {

    /**
     * Sentinel object used to indicate that the map is empty.
     */
    public static final Object UNINITIALIZED = new Object();

    /**
     * The stored key – may be {@link #UNINITIALIZED} when the map is empty.
     */
//     private K key = (K) UNINITIALIZED;

    /**
     * The stored value – may be {@code null}.
     */
//     private V value;

    /**
     * Helper class whose {@code hashCode()} throws an exception.
     */
    private static class BadKey {

        @Override
        public int hashCode() {
            throw new IllegalStateException("bad key");
        }
    }

    /**
     * Helper class whose {@code hashCode()} throws an exception.
     */
    private static class BadValue {

        @Override
        public int hashCode() {
            throw new IllegalArgumentException("bad value");
        }
    }

    /**
     * Associates the supplied key with the supplied value, replacing any existing
     * entry.  The previous value (or {@code null} if none) is returned – this mirrors
     * the contract of {@link java.util.Map#put(Object,Object)}.
     *
     * @param k the key to store (may be {@code null})
     * @param v the value to store (may be {@code null})
     * @return the previous value associated with the map, or {@code null}
     */
//     public V put(K k, V v) {
//         V previous = this.value;
//         this.key = k;
//         this.value = v;
//         return previous;
//     }

    /**
     * Removes the entry from the map, returning it to the empty state.
     * After calling this method {@link #hashCode()} will return {@code 0}
     * because the internal key is again {@link #UNINITIALIZED}.
     */
//     public void clear() {
//         this.key = (K) UNINITIALIZED;
//         this.value = null;
//     }

    /**
     * Returns the number of entries in the map – either {@code 0} (empty) or {@code 1}.
     *
     * @return {@code 0} if the map is empty, otherwise {@code 1}
     */
    public int size() {
        return (this.key == UNINITIALIZED) ? 0 : 1;
    }

//     public K getKey() {
//         return (this.key == UNINITIALIZED) ? null : this.key;
//     }

//     public V getValue() {
//         return this.value;
//     }

    public boolean containsKey(Object k) {
        if (this.key == UNINITIALIZED)
            return false;
        return this.key == null ? k == null : this.key.equals(k);
    }

    public boolean containsValue(Object v) {
        if (this.key == UNINITIALIZED)
            return false;
        return this.value == null ? v == null : this.value.equals(v);
    }

//     @Test
//     void hashCode_returnsZeroWhenMapIsEmpty() {
//         // The default constructor leaves the internal key as UNINITIALIZED,
//         // which makes hashCode() return 0 according to the implementation.
//         SingletonMap<Object, Object> map = new SingletonMap<>();
//         assertEquals(0, map.hashCode(), "hashCode() should return 0 when the map is empty (key is UNINITIALIZED)");
//     }

//     @Test
//     void hashCode_combinesKeyAndValueHashCodesWhenBothArePresent() {
//         String key = "testKey";
//         Integer value = 12345;
//         // Construct the map with explicit non‑null key and value.
//         SingletonMap<String, Integer> map = new SingletonMap<>(key, value);
//         // Expected result per the implementation: key.hashCode() ^ value.hashCode()
//         int expected = key.hashCode() ^ value.hashCode();
//         assertEquals(expected, map.hashCode(), "hashCode() should XOR the key and value hash codes when both are initialized");
//     }

//     @Test
//     void hashCode_returnsKeyHashWhenValueIsNull() {
//         // Insert a non‑null key with a null value. The value contributes 0.
//         SingletonMap<String, Object> map = new SingletonMap<>();
//         map.put("testKey", null);
//         // value is null → contributes 0
//         int expected = "testKey".hashCode();
//         assertEquals(expected, map.hashCode(), "hashCode() should return key.hashCode() when value is null");
//     }

//     @Test
//     void hashCode_throwsNullPointerExceptionWhenKeyIsNull() {
//         // Explicitly set a null key via put(null, "val").
//         SingletonMap<Object, String> map = new SingletonMap<>();
//         map.put(null, "val");
//         // The internal key becomes null; calling hashCode() should NPE.
//         assertThrows(NullPointerException.class, map::hashCode, "hashCode() should throw NullPointerException when the internal key is null");
//     }

//     @Test
//     void hashCode_returnsZeroAfterClear() {
//         // Insert a pair, then clear the map – internal state returns to UNINITIALIZED.
//         SingletonMap<String, String> map = new SingletonMap<>();
//         map.put("k", "v");
//         map.clear();
//         assertEquals(0, map.hashCode(), "hashCode() should revert to 0 after clear() resets the internal key");
//     }

//     @Test
//     void hashCode_propagatesExceptionFromKeyHashCode() {
//         // Key's hashCode throws IllegalStateException; map.hashCode() must propagate it.
//         SingletonMap<BadKey, String> map = new SingletonMap<>();
//         map.put(new BadKey(), "value");
//         IllegalStateException ex = assertThrows(IllegalStateException.class, map::hashCode, "hashCode() should propagate IllegalStateException thrown by key.hashCode()");
//         assertEquals("bad key", ex.getMessage());
//     }

//     @Test
//     void hashCode_propagatesExceptionFromValueHashCode() {
//         // Value's hashCode throws IllegalArgumentException; map.hashCode() must propagate it.
//         SingletonMap<String, BadValue> map = new SingletonMap<>();
//         map.put("key", new BadValue());
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, map::hashCode, "hashCode() should propagate IllegalArgumentException thrown by value.hashCode()");
//         assertEquals("bad value", ex.getMessage());
//     }

    /**
     * Computes the hash code for the map.
     * <ul>
     *   <li>If the map is empty (key == {@link #UNINITIALIZED}) the result is {@code 0}.</li>
     *   <li>If the key is {@code null} a {@link NullPointerException} is thrown – this
     *       matches the original contract and the corresponding unit test.</li>
     *   <li>The hash code is the XOR of the key's hash code and the value's hash code
     *       (or {@code 0} if the value is {@code null}).</li>
     * </ul>
     *
     * @return the hash code as described above
     */
    @Override
    public int hashCode() {
        if (this.key == UNINITIALIZED) {
            return 0;
        }
        // The test expects a NPE when the internal key is null
        if (this.key == null) {
            throw new NullPointerException();
        }
        int keyHash = this.key.hashCode();
        int valueHash = (this.value == null) ? 0 : this.value.hashCode();
        return keyHash ^ valueHash;
    }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof SingletonMap<?, ?>))
//             return false;
//         SingletonMap<?, ?> other = (SingletonMap<?, ?>) o;
//         if (this.key == UNINITIALIZED && other.key == UNINITIALIZED)
//             return true;
//         if (this.key == UNINITIALIZED || other.key == UNINITIALIZED)
//             return false;
//         return (this.key == null ? other.key == null : this.key.equals(other.key)) && (this.value == null ? other.value == null : this.value.equals(other.value));
//     }

    @Override
    public String toString() {
        if (this.key == UNINITIALIZED)
            return "{}";
        return "{" + this.key + "=" + this.value + '}';
    }
}