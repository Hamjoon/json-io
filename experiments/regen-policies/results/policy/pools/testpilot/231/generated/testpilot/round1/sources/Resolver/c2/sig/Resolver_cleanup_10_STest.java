package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import static org.junit.Assert.*;

public class Resolver_cleanup_10_STest {

    @Test
    public void testCleanup() throws Exception {
        // Create a Resolver instance and add a reference so internal state is non‑empty.
        Resolver resolver = new Resolver();
        resolver.addReference("firstReference");

        // Locate the first Map field inside Resolver – this is the internal reference cache.
        Field mapField = null;
        for (Field f : Resolver.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Resolver should contain a Map field for references", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Integer, Object> refMap = (Map<Integer, Object>) mapField.get(resolver);
        // Verify that the map contains the reference we just added.
        assertTrue("Reference map should contain at least one entry after addReference", refMap.size() > 0);

        // Invoke the protected cleanup() method via reflection.
        Method cleanup = Resolver.class.getDeclaredMethod("cleanup");
        cleanup.setAccessible(true);
        cleanup.invoke(resolver);

        // After cleanup the internal map must be empty.
        assertEquals("Reference map should be empty after cleanup()", 0, refMap.size());
    }
}
