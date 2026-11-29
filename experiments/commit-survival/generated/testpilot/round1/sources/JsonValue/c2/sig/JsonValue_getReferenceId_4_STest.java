package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getReferenceId()}.
 */
public class JsonValue_getReferenceId_4_STest {

    @Test
    public void testGetReferenceId() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a JsonValue instance using the no‑arg constructor.
        //    (If the library adds a default constructor later this will
        //    continue to work; otherwise the test will fail early, which is
        //    appropriate because the behaviour under test cannot be exercised.)
        // -----------------------------------------------------------------
        Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance();

        // By default a newly created JsonValue should have no reference id.
        assertNull("Reference id should be null for a fresh JsonValue", jsonValue.getReferenceId());

        // -----------------------------------------------------------------
        // 2. Inject a reference id via reflection and verify that the getter
        //    returns the injected value.
        // -----------------------------------------------------------------
        Long expectedId = 42L;
        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, expectedId);

        assertEquals("Getter should return the injected reference id", expectedId, jsonValue.getReferenceId());
    }
}
