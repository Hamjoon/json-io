package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_6_STest {

    @Test
    public void testToArray() {
        // Create a SingletonSet containing a single Integer element.
        SingletonSet<Integer> set = new SingletonSet<>(123);

        // 1) Pass an empty array – a new array of the correct runtime type should be created.
        Integer[] empty = new Integer[0];
        Integer[] resultFromEmpty = set.toArray(empty);
        assertEquals("Result array should have size 1", 1, resultFromEmpty.length);
        assertSame("Component type must be Integer", Integer.class,
                resultFromEmpty.getClass().getComponentType());
        assertEquals(Integer.valueOf(123), resultFromEmpty[0]);

        // 2) Pass an array of exact size – the same array instance should be returned, filled with the element.
        Integer[] exactSize = new Integer[1];
        Integer[] resultExact = set.toArray(exactSize);
        assertSame("Should return the supplied array when it fits exactly", exactSize, resultExact);
        assertEquals(Integer.valueOf(123), resultExact[0]);

        // 3) Pass an array larger than needed – the same array should be returned,
        // the first slot filled and the element after the last filled slot set to null.
        Integer[] larger = new Integer[2];
        Integer[] resultLarger = set.toArray(larger);
        assertSame("Should return the supplied array when it is larger than needed", larger, resultLarger);
        assertEquals(Integer.valueOf(123), resultLarger[0]);
        assertNull("The element after the last filled slot must be null", resultLarger[1]);

        // 4) Pass an array of a supertype (Number) – a new array of the supertype should be created.
        Number[] numberArray = new Number[0];
        Number[] resultNumber = set.toArray(numberArray);
        assertEquals("Result array should have size 1 for supertype array", 1, resultNumber.length);
        assertSame("Component type must be Number", Number.class,
                resultNumber.getClass().getComponentType());
        assertEquals(Integer.valueOf(123), resultNumber[0]);
    }
}
