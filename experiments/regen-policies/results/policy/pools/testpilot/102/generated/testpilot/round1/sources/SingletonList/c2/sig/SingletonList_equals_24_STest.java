package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#equals(Object)}.
 */
public class SingletonList_equals_24_STest {

    @Test
    public void testEquals() {
        // Create a SingletonList with element 5
        SingletonList<Integer> list = new SingletonList<>(5);

        // Reflexivity
        assertTrue("SingletonList should be equal to itself", list.equals(list));

        // Equality with another SingletonList containing the same element
        SingletonList<Integer> same = new SingletonList<>(5);
        assertTrue("Two SingletonLists with the same element should be equal", list.equals(same));
        assertTrue("Equality should be symmetric", same.equals(list));

        // Inequality with another SingletonList containing a different element
        SingletonList<Integer> different = new SingletonList<>(6);
        assertFalse("SingletonLists with different elements should not be equal", list.equals(different));

        // Equality with a standard List (Collections.singletonList) containing the same element
        List<Integer> javaSingleton = Collections.singletonList(5);
        assertTrue("SingletonList should be equal to a standard singleton List with the same element", list.equals(javaSingleton));
        // Verify the reverse direction as well (List's equals should also succeed)
        assertTrue("Standard singleton List should be equal to SingletonList with the same element", javaSingleton.equals(list));

        // Inequality with a standard List containing a different element
        List<Integer> javaDifferent = Collections.singletonList(6);
        assertFalse("SingletonList should not be equal to a standard singleton List with a different element", list.equals(javaDifferent));

        // Equality with null should be false
        assertFalse("SingletonList should not be equal to null", list.equals(null));

        // Equality with an object of a different type should be false
        assertFalse("SingletonList should not be equal to an object of a different type", list.equals("not a list"));
    }
}
