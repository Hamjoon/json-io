package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import sun.misc.Unsafe;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_hasId_17_SBTest {

    @Test
    public void testHasId() throws Exception {
        // Obtain the Unsafe instance (allows allocation of abstract classes)
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);

        // Allocate an instance of the abstract JsonValue class without invoking a constructor.
        JsonValue jsonValue = (JsonValue) unsafe.allocateInstance(JsonValue.class);

        // Access the private 'id' field via reflection.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // Case 1: id == 0  → hasId() must return false.
        idField.setLong(jsonValue, 0L);
        assertFalse("hasId() should be false when id is 0", jsonValue.hasId());

        // Case 2: id > 0  → hasId() must return true.
        idField.setLong(jsonValue, 123L);
        assertTrue("hasId() should be true when id is positive", jsonValue.hasId());

        // Case 3: id < 0  → hasId() must return false (defensive check).
        idField.setLong(jsonValue, -5L);
        assertFalse("hasId() should be false when id is negative", jsonValue.hasId());
    }
}
