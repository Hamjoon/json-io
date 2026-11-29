package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SingletonList_get_15_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create an empty SingletonList instance (using the default constructor)
        SingletonList<String> list = new SingletonList<>();

        // Use reflection to set the private 'element' field to a known value.
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        elementField.set(list, "test-value");

        // Verify that get(0) returns the value we set.
        assertEquals("test-value", list.get(0));

        // Verify that any index other than 0 throws IndexOutOfBoundsException.
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Also verify that a negative index throws the same exception.
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
