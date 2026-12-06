package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

public class SingletonList_subList_23_SBTest {

    @Test
    public void testSubList() throws Exception {
        // Normal element case
        SingletonList<String> list = new SingletonList<>("foo");

        // subList(0,1) should return a list containing the single element
        List<String> sub = list.subList(0, 1);
        assertEquals("Expected sublist size 1", 1, sub.size());
        assertEquals("Expected element 'foo' in sublist", "foo", sub.get(0));

        // subList(0,0) should return an empty list
        List<String> emptySub = list.subList(0, 0);
        assertTrue("Expected empty sublist", emptySub.isEmpty());

        // Invalid ranges should throw IndexOutOfBoundsException
        try {
            list.subList(1, 1);
            fail("Expected IndexOutOfBoundsException for fromIndex=1, toIndex=1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.subList(0, 2);
            fail("Expected IndexOutOfBoundsException for fromIndex=0, toIndex=2");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Simulate UNINITIALIZED element via reflection
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        // Retrieve the UNINITIALIZED sentinel from the class (assumed to be a static field)
        Field uninitField = SingletonList.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object UNINITIALIZED = uninitField.get(null);
        // Set the element to UNINITIALIZED
        elementField.set(list, UNINITIALIZED);

        // When element is UNINITIALIZED, any subList should return an empty list
        List<String> subWhenUninit = list.subList(0, 1);
        assertTrue("Expected empty sublist when element is UNINITIALIZED", subWhenUninit.isEmpty());

        List<String> emptyWhenUninit = list.subList(0, 0);
        assertTrue("Expected empty sublist when element is UNINITIALIZED", emptyWhenUninit.isEmpty());
    }
}
