package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SingletonList_toArray_6_SBTest {

    @Test
    public void testToArray() throws Exception {
        // ---------- Normal (initialized) SingletonList ----------
        SingletonList<String> list = new SingletonList<>("hello");

        // a) array length > 0 (larger than needed)
        String[] larger = new String[2];
        larger[0] = "shouldBeOverwritten";
        larger[1] = "shouldStay";
        String[] returnedLarger = list.toArray(larger);
        // should return the same array instance
        assertSame(larger, returnedLarger);
        // first element must be the list element, second must be null per implementation
        assertEquals("hello", returnedLarger[0]);
        assertNull(returnedLarger[1]);

        // b) array length == 0  -> new array of size 1 is created
        String[] empty = new String[0];
        String[] returnedEmpty = list.toArray(empty);
        assertNotSame(empty, returnedEmpty);
        assertEquals(1, returnedEmpty.length);
        assertEquals("hello", returnedEmpty[0]);

        // ---------- Uninitialized SingletonList ----------
        // Create a list and force its internal element to UNINITIALIZED via reflection
        SingletonList<Object> uninitList = new SingletonList<>(null);
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        Field uninitField = SingletonList.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object UNINITIALIZED = uninitField.get(null);
        elementField.set(uninitList, UNINITIALIZED);

        // c) array length > 0  -> first slot set to null, same array returned
        Object[] arrWithSpace = new Object[3];
        arrWithSpace[0] = "old";
        arrWithSpace[1] = "old1";
        arrWithSpace[2] = "old2";
        Object[] returnedArrWithSpace = uninitList.toArray(arrWithSpace);
        assertSame(arrWithSpace, returnedArrWithSpace);
        assertNull(returnedArrWithSpace[0]);
        // other positions are untouched by the method
        assertEquals("old1", returnedArrWithSpace[1]);
        assertEquals("old2", returnedArrWithSpace[2]);

        // d) array length == 0  -> returns the same zero‑length array
        Object[] zeroLength = new Object[0];
        Object[] returnedZero = uninitList.toArray(zeroLength);
        assertSame(zeroLength, returnedZero);
        assertEquals(0, returnedZero.length);
    }
}
