package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SingletonList#contains(Object)}.
 */
public class SingletonList_contains_3_SBTest {

    @Test
    public void testContains() throws Exception {
        // ------------------------------------------------------------
        // 1. When the list is uninitialized, contains must return false
        // ------------------------------------------------------------
        SingletonList<Object> uninitList = new SingletonList<>();
        // The internal element field should be the sentinel UNINITIALIZED.
        // Verify that contains returns false for any argument (including null).
        assertFalse("Uninitialized list should not contain null", uninitList.contains(null));
        assertFalse("Uninitialized list should not contain a random object", uninitList.contains("anything"));

        // ------------------------------------------------------------
        // 2. When the list holds a concrete element, contains must return true
        //    for an equal object and false for a different one.
        // ------------------------------------------------------------
        String element = "test-element";
        SingletonList<String> listWithElement = new SingletonList<>();
        // Use reflection to set the private 'element' field to our test value.
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        elementField.set(listWithElement, element);

        // Same instance – should be true
        assertTrue("List should contain the exact element instance", listWithElement.contains(element));

        // Equal but different instance – should be true because String.equals works
        assertTrue("List should contain an equal string value", listWithElement.contains(new String("test-element")));

        // Different object – should be false
        assertFalse("List should not contain a different string", listWithElement.contains("different"));

        // ------------------------------------------------------------
        // 3. Verify that contains correctly handles null argument when element is set.
        // ------------------------------------------------------------
        // Since the internal element is never null (UNINITIALIZED is a sentinel),
        // passing null should simply return false.
        assertFalse("List should not contain null when element is non‑null", listWithElement.contains(null));
    }
}
