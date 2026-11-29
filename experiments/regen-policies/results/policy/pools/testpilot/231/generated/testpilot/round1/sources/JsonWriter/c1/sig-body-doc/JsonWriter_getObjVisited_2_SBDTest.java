package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_SBDTest {

    @Test
    public void testGetObjVisited() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a JsonWriter instance via the (Object) constructor.
        //    The constructor is package‑private in the library, so we use
        //    reflection to access it.
        // -----------------------------------------------------------------
        Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor(Object.class);
        ctor.setAccessible(true);
        JsonWriter writer = ctor.newInstance(new Object());

        // -----------------------------------------------------------------
        // 2. Obtain the protected getObjVisited() method via reflection.
        // -----------------------------------------------------------------
        Method getObjVisited = JsonWriter.class.getDeclaredMethod("getObjVisited");
        getObjVisited.setAccessible(true);

        // -----------------------------------------------------------------
        // 3. Invoke the method – it should return a non‑null, empty map.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Long> visitedMap1 = (Map<Object, Long>) getObjVisited.invoke(writer);
        assertNotNull("The visited map must not be null", visitedMap1);
        assertTrue("The visited map should be empty initially", visitedMap1.isEmpty());

        // -----------------------------------------------------------------
        // 4. Mutate the returned map and verify that the same instance is
        //    returned on a second call (i.e., the method exposes the internal
        //    map, not a copy).
        // -----------------------------------------------------------------
        Object dummyKey = new Object();
        visitedMap1.put(dummyKey, 42L);

        @SuppressWarnings("unchecked")
        Map<Object, Long> visitedMap2 = (Map<Object, Long>) getObjVisited.invoke(writer);
        assertSame("Both calls must return the same map instance", visitedMap1, visitedMap2);
        assertEquals("Map should contain exactly one entry after mutation", 1, visitedMap2.size());
        assertTrue("Map must contain the dummy key we added", visitedMap2.containsKey(dummyKey));
        assertEquals("Value associated with dummy key must be 42L", Long.valueOf(42L), visitedMap2.get(dummyKey));
    }
}
