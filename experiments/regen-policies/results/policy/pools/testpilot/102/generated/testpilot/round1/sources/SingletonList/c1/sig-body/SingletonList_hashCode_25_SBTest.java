package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Arrays;

/**
 * Tests for {@link SingletonList#hashCode()}.
 */
public class SingletonList_hashCode_25_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // ----- case 1: element is initialized -----
        String element = "testValue";
        SingletonList<String> listWithElement = new SingletonList<>(element);
        int expectedHash = Arrays.hashCode(new Object[]{element});
        assertEquals("Hash code should be based on the stored element", expectedHash, listWithElement.hashCode());

        // ----- case 2: element is UNINITIALIZED -----
        // Create a list (any element) and then force its internal element to the sentinel UNINITIALIZED.
        SingletonList<Object> listUninitialized = new SingletonList<>(new Object());

        // Access the private static sentinel field UNINITIALIZED
        Field uninitField = SingletonList.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object uninitializedSentinel = uninitField.get(null); // static field, so instance is null

        // Replace the private instance field 'element' with the sentinel
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        elementField.set(listUninitialized, uninitializedSentinel);

        // Verify that hashCode returns 1 when the element is UNINITIALIZED
        assertEquals("Hash code should be 1 when element is UNINITIALIZED", 1, listUninitialized.hashCode());
    }
}
