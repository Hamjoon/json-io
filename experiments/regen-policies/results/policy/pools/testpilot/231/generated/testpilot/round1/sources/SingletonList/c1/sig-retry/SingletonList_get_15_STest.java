package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_get_15_STest {

    @Test
    public void testGetNonNullElement() {
        // Test with a non‑null element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);
        assertEquals("Element at index 0 should be returned", element, list.get(0));
    }

    @Test
    public void testGetOutOfBoundsPositiveIndex() {
        // Test out‑of‑bounds positive index
        SingletonList<String> list = new SingletonList<>("singleton");
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testGetOutOfBoundsNegativeIndex() {
        // Test out‑of‑bounds negative index
        SingletonList<String> list = new SingletonList<>("singleton");
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testGetWithNullElement() {
        // When the stored element is null the list is considered empty,
        // therefore any get(0) should throw IndexOutOfBoundsException.
        SingletonList<Object> nullList = new SingletonList<>(null);
        try {
            nullList.get(0);
            fail("Expected IndexOutOfBoundsException for index 0 when element is null");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
