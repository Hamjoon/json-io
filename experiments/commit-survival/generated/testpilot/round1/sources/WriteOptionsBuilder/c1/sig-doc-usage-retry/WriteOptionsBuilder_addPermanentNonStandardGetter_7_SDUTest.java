package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SDUTest {

    // Simple class used for the test
    public static class Dummy {
        public int getFoo() {
            return 42;
        }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that the internal permanent‑non‑standard‑getter map does NOT
        //    already contain an entry for Dummy.class / "foo".
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Accessor>> permanentMap =
                (Map<Class<?>, Map<String, Accessor>>) mapField.get(null);

        // make sure the map is clean for the class we are about to use
        permanentMap.remove(Dummy.class);

        assertFalse("Map should not contain Dummy before the test",
                permanentMap.containsKey(Dummy.class));

        // -----------------------------------------------------------------
        // 2. Add a permanent non‑standard getter for Dummy.foo -> getFoo()
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "foo", "getFoo");

        // -----------------------------------------------------------------
        // 3. Retrieve the accessor that was stored by the method above.
        // -----------------------------------------------------------------
        assertTrue("Map should now contain Dummy after registration",
                permanentMap.containsKey(Dummy.class));

        Map<String, Accessor> classMap = permanentMap.get(Dummy.class);
        assertNotNull("Inner map for Dummy must not be null", classMap);
        Accessor accessor = classMap.get("foo");
        assertNotNull("Accessor for field 'foo' must have been created", accessor);

        // -----------------------------------------------------------------
        // 4. Verify that the accessor actually invokes Dummy.getFoo()
        // -----------------------------------------------------------------
        Dummy dummy = new Dummy();

        // Use reflection to call the accessor's get method – this works even if
        // the concrete Accessor implementation does not expose a compile‑time
        // get(Object) method (e.g., it may be package‑private or generated at
        // runtime).
        Method getMethod = accessor.getClass().getMethod("get", Object.class);
        Object result = getMethod.invoke(accessor, dummy);

        assertEquals("Accessor should return the value from getFoo()", 42, result);

        // -----------------------------------------------------------------
        // 5. Clean up – remove the entry so other tests are not affected.
        // -----------------------------------------------------------------
        permanentMap.remove(Dummy.class);
    }
}
