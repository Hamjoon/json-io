package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonValue_setType_12_SBTest {

    @Test
    public void testSetType() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a fresh JsonValue instance and obtain reflective access to
        //    its private fields: "type" and "typeResolvedCache".
        // -----------------------------------------------------------------
        // JsonValue is abstract, so we instantiate an anonymous subclass.
        JsonValue jsonValue = new JsonValue() {};

        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        Field cacheField = JsonValue.class.getDeclaredField("typeResolvedCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Type, Boolean> cache = (Map<Type, Boolean>) cacheField.get(jsonValue);

        // -----------------------------------------------------------------
        // 2. setType(null) – should be a no‑op, leaving the internal type null.
        // -----------------------------------------------------------------
        jsonValue.setType(null);
        assertNull("type should remain null after setType(null)", typeField.get(jsonValue));

        // -----------------------------------------------------------------
        // 3. setType(String.class) – a resolvable type, should be stored.
        // -----------------------------------------------------------------
        jsonValue.setType(String.class);
        assertEquals("type should be set to String.class", String.class, typeField.get(jsonValue));
        assertTrue("cache must contain String.class as resolved", cache.get(String.class));

        // -----------------------------------------------------------------
        // 4. setType(String.class) again – identical type, should be ignored.
        // -----------------------------------------------------------------
        jsonValue.setType(String.class);
        assertEquals("type should still be String.class after redundant set", String.class, typeField.get(jsonValue));

        // -----------------------------------------------------------------
        // 5. setType(Object.class) when a non‑null type is already present –
        //    the method should ignore the request.
        // -----------------------------------------------------------------
        jsonValue.setType(Object.class);
        assertEquals("type must stay as String.class when Object.class is supplied and type != null",
                String.class, typeField.get(jsonValue));

        // -----------------------------------------------------------------
        // 6. Reset the internal type to null (via reflection) and then set
        //    Object.class – this time it should be accepted.
        // -----------------------------------------------------------------
        typeField.set(jsonValue, null);
        jsonValue.setType(Object.class);
        assertEquals("type should now be Object.class after resetting and setting it",
                Object.class, typeField.get(jsonValue));

        // -----------------------------------------------------------------
        // 7. Attempt to set an unresolved type (a TypeVariable). This must
        //    throw JsonIoException.
        // -----------------------------------------------------------------
        // Create a generic class to obtain a TypeVariable instance.
        class Generic<T> { }
        Type unresolved = Generic.class.getTypeParameters()[0]; // T

        try {
            jsonValue.setType(unresolved);
            fail("Expected JsonIoException for unresolved type variable");
        } catch (JsonIoException e) {
            assertTrue("Exception message should mention 'Unresolved type'",
                    e.getMessage().contains("Unresolved type"));
        }

        // Verify that the cache now contains the unresolved type marked as false.
        assertEquals("Cache should record the unresolved type as false",
                Boolean.FALSE, cache.get(unresolved));
    }
}
