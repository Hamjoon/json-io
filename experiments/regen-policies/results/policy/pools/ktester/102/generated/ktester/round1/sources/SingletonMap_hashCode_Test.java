package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class SingletonMap_hashCode_Test {

    // but we keep a reference field for readability in the tests.
    private SingletonMap<String, Integer> map;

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

    @BeforeEach
    void setupBeforeEach() {
        map = null;
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Uses reflection to set the private {@code key} and {@code value}
     * fields of a {@link SingletonMap}.  This is required for a few
     * edge‑case tests where we want a non‑null {@code value} while the
     * internal {@code key} stays {@code UNINITIALIZED}.
     */
    private static <K, V> void setInternalFields(SingletonMap<K, V> map, K key, V value) {
        try {
            Field keyField = SingletonMap.class.getDeclaredField("key");
            keyField.setAccessible(true);
            keyField.set(map, key);
            Field valueField = SingletonMap.class.getDeclaredField("value");
            valueField.setAccessible(true);
            valueField.set(map, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<ArgumentsHolder> hashCodeMatrixProvider() {
        return Stream.of(new ArgumentsHolder(null, null, 0, "Default map (both UNINITIALIZED) → 0"), new ArgumentsHolder(null, null, 0, "null key & null value → 0"), new ArgumentsHolder("testKey", null, "testKey".hashCode(), "non‑null key & null value → key.hashCode()"), new ArgumentsHolder(null, 123, NullPointerException.class, "null key & non‑null value → NPE"), new ArgumentsHolder("key", 99, "key".hashCode() ^ Integer.valueOf(99).hashCode(), "non‑null key & non‑null value → XOR"));
    }

    @Test
    @DisplayName("hashCode returns 0 when map is uninitialized (default constructor)")
    void hashCode_UninitializedMap_ReturnsZero() {
        map = new SingletonMap();
        int result = map.hashCode();
        assertEquals(0, result, "hashCode should be 0 when key is UNINITIALIZED");
    }

    @Test
    @DisplayName("hashCode returns 0 when map is constructed with null key and null value")
    void hashCode_NullKeyAndValue_ReturnsZero() {
        map = new SingletonMap(null, null);
        int result = map.hashCode();
        assertEquals(0, result, "hashCode should be 0 when key is UNINITIALIZED (null key)");
    }

    @Test
    @DisplayName("hashCode combines key and value hash codes when both are non‑null")
    void hashCode_NonNullKeyAndValue_CombinesHashes() {
        String key = "testKey";
        Integer value = 42;
        map = new SingletonMap(key, value);
        int result = map.hashCode();
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, result, "hashCode should be key.hashCode() XOR value.hashCode() when both are present");
    }

    @Test
    @DisplayName("hashCode returns 0 when key is UNINITIALIZED even if value is non‑null")
    void hashCode_UninitializedKey_NonNullValue_ReturnsZero() {
        // default constructor gives an UNINITIALIZED key
        map = new SingletonMap();
        map.put("anyKey", 99);
        // now create a map where the key is null (treated as UNINITIALIZED) and value is non‑null
        map = new SingletonMap(null, 99);
        int result = map.hashCode();
        assertEquals(0, result, "hashCode should be 0 when key is UNINITIALIZED, even if value is non‑null");
    }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("hashCodeMatrixProvider")
//     void hashCode_VariousKeyValueCombinations(ArgumentsHolder args) {
//         map = new SingletonMap();
//         setInternalFields(map, args.key, args.value);
//         if (args.expectedException != null) {
//             assertThrows(args.expectedException, map::hashCode, "Expected exception for key=" + args.key + ", value=" + args.value);
//         } else {
//             int result = map.hashCode();
//             assertEquals(args.expectedInt, result, "Unexpected hashCode for key=" + args.key + ", value=" + args.value);
//         }
//     }

    @Test
    @DisplayName("hashCode after clear() returns 0")
    void hashCode_AfterClear_ReturnsZero() {
        map = new SingletonMap("k", 1);
        assertNotEquals(0, map.hashCode(), "pre‑condition: hashCode should be non‑zero after put");
        map.clear();
        assertEquals(0, map.hashCode(), "hashCode should be 0 after clear()");
    }

//     @Test
//     @DisplayName("hashCode propagates RuntimeException from key.hashCode()")
//     void hashCode_KeyHashCodeThrowsRuntimeException() {
//         Object badKey = Mockito.mock(Object.class);
//         Mockito.when(badKey.hashCode()).thenThrow(new RuntimeException("bad key"));
//         map = new SingletonMap();
//         // value non‑null to force key hashing first
//         setInternalFields(map, badKey, 10);
//         RuntimeException ex = assertThrows(RuntimeException.class, map::hashCode, "Exception from key.hashCode() should propagate");
//         assertEquals("bad key", ex.getMessage());
//     }

//     @Test
//     @DisplayName("hashCode propagates RuntimeException from value.hashCode()")
//     void hashCode_ValueHashCodeThrowsRuntimeException() {
//         Object badValue = Mockito.mock(Object.class);
//         Mockito.when(badValue.hashCode()).thenThrow(new RuntimeException("bad value"));
//         map = new SingletonMap();
//         // key non‑null, value throws
//         setInternalFields(map, "goodKey", badValue);
//         RuntimeException ex = assertThrows(RuntimeException.class, map::hashCode, "Exception from value.hashCode() should propagate");
//         assertEquals("bad value", ex.getMessage());
//     }

//     @Test
//     @DisplayName("hashCode when key hash is 0 and value hash is non‑zero")
//     void hashCode_KeyHashZero_ValueHashNonZero() {
//         Object zeroKey = new Object() {
// 
//             @Override
//             public int hashCode() {
//                 return 0;
//             }
//         };
//         Object value = new Object() {
// 
//             @Override
//             public int hashCode() {
//                 return 0x5A5A;
//             }
//         };
//         map = new SingletonMap();
//         setInternalFields(map, zeroKey, value);
//         int result = map.hashCode();
//         assertEquals(0x5A5A, result, "0 ^ valueHash should equal valueHash");
//     }

//     @Test
//     @DisplayName("hashCode when value hash is 0 and key hash is non‑zero")
//     void hashCode_ValueHashZero_KeyHashNonZero() {
//         Object key = new Object() {
// 
//             @Override
//             public int hashCode() {
//                 return 0x3C3C;
//             }
//         };
//         Object zeroValue = new Object() {
// 
//             @Override
//             public int hashCode() {
//                 return 0;
//             }
//         };
//         map = new SingletonMap();
//         setInternalFields(map, key, zeroValue);
//         int result = map.hashCode();
//         assertEquals(0x3C3C, result, "keyHash ^ 0 should equal keyHash");
//     }

//     @Test
//     @DisplayName("hashCode when key and value are the same object")
//     void hashCode_SameObjectForKeyAndValue() {
//         Object same = new Object() {
// 
//             @Override
//             public int hashCode() {
//                 return 0x7F7F;
//             }
//         };
//         map = new SingletonMap();
//         setInternalFields(map, same, same);
//         int result = map.hashCode();
//         assertEquals(0, result, "XOR of identical hash codes must be 0");
//     }

//     @Test
//     @DisplayName("hashCode with Integer key and String value")
//     void hashCode_IntegerKey_StringValue() {
//         Integer key = 42;
//         String value = "test";
//         int expected = key.hashCode() ^ value.hashCode();
//         map = new SingletonMap();
//         setInternalFields(map, key, value);
//         assertEquals(expected, map.hashCode(), "42 ^ \"test\".hashCode() should match expected XOR");
//     }
}