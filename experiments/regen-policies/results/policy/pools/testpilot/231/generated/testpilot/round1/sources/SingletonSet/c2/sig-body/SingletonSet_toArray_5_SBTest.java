package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_5_SBTest {

    @Test
    public void testToArray() {
        // Empty SingletonSet should return an empty array
        SingletonSet<Object> emptySet = new SingletonSet<>();
        Object[] emptyArray = emptySet.toArray();
        assertEquals("Empty set should produce an array of length 0", 0, emptyArray.length);

        // After adding a single element, toArray should return an array containing that element
        SingletonSet<String> singletonSet = new SingletonSet<>();
        String element = "singleton";
        assertTrue("add() should return true for the first element", singletonSet.add(element));

        Object[] resultArray = singletonSet.toArray();
        assertEquals("Singleton set should produce an array of length 1", 1, resultArray.length);
        assertSame("The array's sole element should be the one added", element, resultArray[0]);
    }
}
