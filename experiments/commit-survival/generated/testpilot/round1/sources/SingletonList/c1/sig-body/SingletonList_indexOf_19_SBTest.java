package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SingletonList#indexOf(Object)}.
 */
public class SingletonList_indexOf_19_SBTest {

    @Test
    public void testIndexOf() throws Exception {
        // Create a fresh instance via reflection (covers the case where no public ctor exists)
        SingletonList list = (SingletonList) SingletonList.class.getDeclaredConstructor().newInstance();

        // When the internal element is still UNINITIALIZED, indexOf must return -1 for any argument
        assertEquals(-1, list.indexOf("anyObject"));

        // Inject a concrete element into the private field 'element'
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        String stored = "storedValue";
        elementField.set(list, stored);

        // The stored element equals the argument → index 0
        assertEquals(0, list.indexOf("storedValue"));

        // A different object must not be found → -1
        assertEquals(-1, list.indexOf("differentValue"));
    }
}
