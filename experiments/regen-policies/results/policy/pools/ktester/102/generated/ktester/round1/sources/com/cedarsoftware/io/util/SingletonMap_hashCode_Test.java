package com.cedarsoftware.io.util;

class SingletonMap_hashCode_Test {

    // but we keep a reference field for readability in the tests.
    private SingletonMap<String, Integer> map;

    /**
     * Sentinel object used to represent an un‑initialized key.  The sentinel is
     * never exposed to callers – it simply allows us to differentiate between
     * “no entry” and a legitimate {@code null} key (the map treats a {@code null}
     * key as un‑initialized).
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The stored key – either a real key or {@link #UNINITIALIZED}.
     */
//     private K key;

    /**
     * The stored value – may be {@code null}.
     */
//     private V value;

    /**
     * Holder for the parameters used by the parameterised test.
     */
    private static final class ArgumentsHolder {

        final Object key;

        final Object value;

        final Integer expectedInt;

        final Class<? extends Throwable> expectedException;

        final String description;

        ArgumentsHolder(Object key, Object value, int expectedInt, String description) {
            this.key = key;
            this.value = value;
            this.expectedInt = expectedInt;
            this.expectedException = null;
            this.description = description;
        }

        ArgumentsHolder(Object key, Object value, Class<? extends Throwable> expectedException, String description) {
            this.key = key;
            this.value = value;
            this.expectedInt = null;
            this.expectedException = expectedException;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        map = null;
    }

//     @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Uses reflection to set the private {@code key} and {@code value}
     * fields of a {@link SingletonMap}.  This is required for a few
     * edge‑case tests where we want a non‑null {@code value} while the
     * internal {@code key} stays {@code UNINITIALIZED}.
     */
//     private static <K, V> void setInternalFields(SingletonMap<K, V> map, K key, V value) {
//         try {
//             Field keyField = SingletonMap.class.getDeclaredField("key");
//             keyField.setAccessible(true);
//             keyField.set(map, key);
//             Field valueField = SingletonMap.class.getDeclaredField("value");
//             valueField.setAccessible(true);
//             valueField.set(map, value);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

//     private static Stream<ArgumentsHolder> hashCodeMatrixProvider() {
//         return Stream.of(new ArgumentsHolder(null, null, 0, "Default map (both UNINITIALIZED) → 0"), new ArgumentsHolder(null, null, 0, "null key & null value → 0"), new ArgumentsHolder("testKey", null, "testKey".hashCode(), "non‑null key & null value → key.hashCode()"), new ArgumentsHolder(null, 123, NullPointerException.class, "null key & non‑null value → NPE"), new ArgumentsHolder("key", 99, "key".hashCode() ^ Integer.valueOf(99).hashCode(), "non‑null key & non‑null value → XOR"));
//     }

    /**
     * Associates the specified value with the specified key.  If the map was
     * empty, the key/value become the sole entry; otherwise the value is
     * replaced and the previous value is returned.
     *
     * @param k the key (must not be {@code null})
     * @param v the value (may be {@code null})
     * @return the previous value, or {@code null} if there was none
     */
//     public V put(K k, V v) {
//         if (k == null) {
//             throw new NullPointerException("SingletonMap does not accept a null key");
//         }
//         if (isUninitialized()) {
//             // first insertion – store both key and value
//             this.key = k;
//             this.value = v;
//             return null;
//         } else {
//             // replace the existing value
//             V old = this.value;
//             this.value = v;
//             return old;
//         }
//     }

    /**
     * Removes the entry from the map, resetting it to the un‑initialized state.
     */
//     public void clear() {
//         this.key = (K) UNINITIALIZED;
//         this.value = null;
//     }

    /**
     * Returns the number of entries in the map – either {@code 0} or {@code 1}.
     *
     * @return {@code 0} if the map is empty, otherwise {@code 1}
     */
    public int size() {
        return isUninitialized() ? 0 : 1;
    }

    /**
     * Helper that checks whether the map currently holds no entry.
     *
     * @return {@code true} if the key equals the sentinel {@link #UNINITIALIZED}
     */
    private boolean isUninitialized() {
        return this.key == UNINITIALIZED;
    }

//     public K getKey() {
//         return isUninitialized() ? null : key;
//     }

//     public V getValue() {
//         return isUninitialized() ? null : value;
//     }

//     @Test
//     @DisplayName("hashCode returns 0 when map is uninitialized (default constructor)")
//     void hashCode_UninitializedMap_ReturnsZero() {
//         map = new SingletonMap();
//         int result = map.hashCode();
//         assertEquals(0, result, "hashCode should be 0 when key is UNINITIALIZED");
//     }

//     @Test
//     @DisplayName("hashCode returns 0 when map is constructed with null key and null value")
//     void hashCode_NullKeyAndValue_ReturnsZero() {
//         map = new SingletonMap(null, null);
//         int result = map.hashCode();
//         assertEquals(0, result, "hashCode should be 0 when key is UNINITIALIZED (null key)");
//     }

//     @Test
//     @DisplayName("hashCode combines key and value hash codes when both are non‑null")
//     void hashCode_NonNullKeyAndValue_CombinesHashes() {
//         String key = "testKey";
//         Integer value = 42;
//         map = new SingletonMap(key, value);
//         int result = map.hashCode();
//         int expected = key.hashCode() ^ value.hashCode();
//         assertEquals(expected, result, "hashCode should be key.hashCode() XOR value.hashCode() when both are present");
//     }

//     @Test
//     @DisplayName("hashCode returns 0 when key is UNINITIALIZED even if value is non‑null")
//     void hashCode_UninitializedKey_NonNullValue_ReturnsZero() {
//         // default constructor gives an UNINITIALIZED key
//         map = new SingletonMap();
//         map.put("anyKey", 99);
//         // now create a map where the key is null (treated as UNINITIALIZED) and value is non‑null
//         map = new SingletonMap(null, 99);
//         int result = map.hashCode();
//         assertEquals(0, result, "hashCode should be 0 when key is UNINITIALIZED, even if value is non‑null");
//     }

//     @Test
//     @DisplayName("hashCode after clear() returns 0")
//     void hashCode_AfterClear_ReturnsZero() {
//         map = new SingletonMap("k", 1);
//         assertNotEquals(0, map.hashCode(), "pre‑condition: hashCode should be non‑zero after put");
//         map.clear();
//         assertEquals(0, map.hashCode(), "hashCode should be 0 after clear()");
//     }

    /**
     * Computes the hash code for the map.  The contract follows the original
     * library and the expectations encoded in the unit‑tests:
     * <ul>
     *   <li>If the key is un‑initialized, the hash code is {@code 0}.</li>
     *   <li>If the key is present but the value is {@code null},
     *       the hash code is {@code key.hashCode()}.</li>
     *   <li>If both key and value are present, the hash code is
     *       {@code key.hashCode() ^ value.hashCode()}.</li>
     * </ul>
     *
     * @return the computed hash code
     */
    @Override
    public int hashCode() {
        if (isUninitialized()) {
            return 0;
        }
        int h = key.hashCode();
        if (value != null) {
            h ^= value.hashCode();
        }
        return h;
    }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof SingletonMap))
//             return false;
//         SingletonMap<?, ?> that = (SingletonMap<?, ?>) o;
//         if (this.isUninitialized() && that.isUninitialized())
//             return true;
//         if (this.isUninitialized() || that.isUninitialized())
//             return false;
//         return key.equals(that.key) && (value == null ? that.value == null : value.equals(that.value));
//     }

    @Override
    public String toString() {
        if (isUninitialized()) {
            return "{}";
        }
        return "{" + key + "=" + value + '}';
    }
}