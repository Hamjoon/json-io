package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class JsonObject_hashCode_Test {

    /**
     * Verify that the hash code for a map‑based {@code JsonObject} is the same as the underlying
     * {@link LinkedHashMap}'s hash code and that the value is cached – subsequent modifications
     * do not affect the returned hash.
     */
    @Test
    void testHashCode_MapCaching() {
        JsonObject jsonObj = new JsonObject();
        // initially empty – hash should be 0 (LinkedHashMap empty hashCode)
        int firstHash = jsonObj.hashCode();
        assertEquals(0, firstHash, "Empty JsonObject should have hash 0");
        // add an entry and compute hash again – should be cached (still 0)
        jsonObj.put("key", "value");
        int secondHash = jsonObj.hashCode();
        assertEquals(firstHash, secondHash, "Hash should be cached after first calculation");
        // add another entry – cached value must stay the same
        jsonObj.put("another", 123);
        int thirdHash = jsonObj.hashCode();
        assertEquals(firstHash, thirdHash, "Cached hash must not change after modifications");
    }

    /**
     * Verify that two {@code JsonObject}s containing identical array contents produce the same
     * hash code and that the hash code is cached.
     */
    @Test
    void testHashCode_ArrayConsistency() {
        Object[] data = new Object[] { "alpha", 42, true };
        JsonObject obj1 = new JsonObject();
        obj1.setJsonArray(data.clone());
        JsonObject obj2 = new JsonObject();
        obj2.setJsonArray(data.clone());
        int hash1First = obj1.hashCode();
        int hash2First = obj2.hashCode();
        assertEquals(hash1First, hash2First, "Identical array contents should yield identical hash codes");
        // call again to ensure caching does not change the value
        int hash1Second = obj1.hashCode();
        int hash2Second = obj2.hashCode();
        assertEquals(hash1First, hash1Second, "Hash code should be cached for obj1");
        assertEquals(hash2First, hash2Second, "Hash code should be cached for obj2");
    }

    /**
     * Verify that an array which references itself does not cause a StackOverflowError
     * and still returns a deterministic hash code.
     */
    @Test
    void testHashCode_ArraySelfReference() {
        // create a self‑referencing array: arr[0] == arr
        Object[] selfRef = new Object[1];
        selfRef[0] = selfRef;
        JsonObject jsonObj = new JsonObject();
        jsonObj.setJsonArray(selfRef);
        // The call must complete without throwing an exception
        int hash = jsonObj.hashCode();
        // The hash should be cached – a second call must return the same value
        assertEquals(hash, jsonObj.hashCode(), "Hash code must be cached even for self‑referencing arrays");
    }

    /**
     * Verify that an empty {@code JsonObject} that is not an array or collection uses the
     * underlying map's hash code (which is 0 for an empty map).
     */
    @Test
    void testHashCode_EmptyMap() {
        JsonObject empty = new JsonObject();
        assertFalse(empty.isArray(), "New JsonObject should not be an array");
        assertFalse(empty.isCollection(), "New JsonObject should not be a collection");
        // The class does not expose an explicit isMap flag; the JSON representation is a map.
        // The test simply ensures the public contract works for a plain map.
        int hash = empty.hashCode();
        assertEquals(0, hash, "Hash code for an empty JsonObject should be 0");
    }

    /**
     * Force {@code JsonObject} to behave as an array while {@code getJsonArray()} returns {@code null}.
     * The public {@code hashCode()} should then invoke the private helper with a {@code null}
     * argument, resulting in a {@link NullPointerException}.
     */
    @Test
    void testHashCode_NullArray_NullPointerException() {
        // Subclass to override the two methods that influence the control flow.
        JsonObject obj = new JsonObject() {

            @Override
            public boolean isArray() {
                // pretend we are an array
                return true;
            }

            @Override
            public Object[] getJsonArray() {
                // actual array is null
                return null;
            }
        };
        assertThrows(NullPointerException.class, obj::hashCode, "hashCode() should throw NPE when isArray() is true but getJsonArray() returns null");
    }

    /**
     * Verify that a key whose {@code hashCode()} throws a {@link RuntimeException}
     * propagates that exception from {@code JsonObject#hashCode()}.
     */
    @Test
    void testHashCode_KeyHashCodeThrowsRuntimeException() {
        // key that throws when hashCode() is called
        Object badKey = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("bad key");
            }
        };
        JsonObject jsonObj = new JsonObject();
        jsonObj.put(badKey, "value");
        RuntimeException ex = assertThrows(RuntimeException.class, jsonObj::hashCode, "Exception from key.hashCode() must propagate");
        assertEquals("bad key", ex.getMessage());
    }

    /**
     * Verify that a value whose {@code hashCode()} throws a {@link RuntimeException}
     * propagates that exception from {@code JsonObject#hashCode()}.
     */
    @Test
    void testHashCode_ValueHashCodeThrowsRuntimeException() {
        // value that throws when hashCode() is called
        Object badValue = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("bad value");
            }
        };
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("key", badValue);
        RuntimeException ex = assertThrows(RuntimeException.class, jsonObj::hashCode, "Exception from value.hashCode() must propagate");
        assertEquals("bad value", ex.getMessage());
    }

    /**
     * Directly invoke the private {@code hashCode(Object,Map)} helper with a non‑array
     * argument. The implementation validates the argument type and should throw an
     * {@link IllegalArgumentException}.
     */
    @Test
    void testHashCode_PrivateHelper_NonArray_IllegalArgumentException() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        JsonObject jsonObj = new JsonObject();
        // Locate the private helper method
        Method privateHash = JsonObject.class.getDeclaredMethod("hashCode", Object.class, Map.class);
        privateHash.setAccessible(true);
        // Pass a non‑array object (e.g., a plain String) as the first argument
        Object nonArray = "I am not an array";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> privateHash.invoke(jsonObj, nonArray, new IdentityHashMap<>()), "Calling private hashCode with a non‑array should throw IllegalArgumentException");
        // The reflective invocation wraps the original exception in InvocationTargetException.
        // Unwrap to verify the cause type.
        assertTrue(ex.getCause() instanceof IllegalArgumentException, "Root cause must be IllegalArgumentException");
    }
}
