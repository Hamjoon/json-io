package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link SingletonMap#equals(Object)}.
 */
public class SingletonMap_equals_13_SBTest {

    @Test
    public void testEquals() {
        // 1. Equality with itself
        SingletonMap<String, String> self = new SingletonMap<>("key", "value");
        assertTrue("SingletonMap should be equal to itself", self.equals(self));

        // 2. Equality with another SingletonMap having the same entry
        SingletonMap<String, String> same = new SingletonMap<>("key", "value");
        assertTrue("SingletonMap with identical key/value should be equal", self.equals(same));

        // 3. Equality with a regular Map containing the same entry
        Map<String, String> hashSame = new HashMap<>();
        hashSame.put("key", "value");
        assertTrue("SingletonMap should be equal to a Map with the same single entry", self.equals(hashSame));

        // 4. Inequality when the other Map has a different value
        Map<String, String> hashDiffValue = new HashMap<>();
        hashDiffValue.put("key", "other");
        assertFalse("SingletonMap should not be equal when values differ", self.equals(hashDiffValue));

        // 5. Inequality when the other Map has a different key
        Map<String, String> hashDiffKey = new HashMap<>();
        hashDiffKey.put("otherKey", "value");
        assertFalse("SingletonMap should not be equal when keys differ", self.equals(hashDiffKey));

        // 6. Inequality when the other Map has a different size
        Map<String, String> hashLarger = new HashMap<>();
        hashLarger.put("key", "value");
        hashLarger.put("extra", "extra");
        assertFalse("SingletonMap should not be equal to a larger Map", self.equals(hashLarger));

        // 7. Inequality when the argument is not a Map
        assertFalse("SingletonMap should not be equal to a non‑Map object", self.equals("not a map"));

        // 8. Uninitialized SingletonMap (key == UNINITIALIZED) should compare based on size only
        // Obtain the private UNINITIALIZED marker via reflection.
        Object uninitializedKey;
        try {
            Field f = SingletonMap.class.getDeclaredField("UNINITIALIZED");
            f.setAccessible(true);
            uninitializedKey = f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to access UNINITIALIZED field", e);
        }
        SingletonMap<Object, Object> uninit = new SingletonMap<>(uninitializedKey, null);
        Map<Object, Object> emptyMap = new HashMap<>();
        assertTrue("Uninitialized SingletonMap should be equal to an empty Map (size 0)", uninit.equals(emptyMap));

        // 9. Uninitialized SingletonMap should not be equal to a non‑empty Map (size mismatch)
        Map<Object, Object> nonEmpty = new HashMap<>();
        nonEmpty.put("any", "thing");
        assertFalse("Uninitialized SingletonMap should not be equal to a non‑empty Map", uninit.equals(nonEmpty));
    }
}
