// Use this package and copy the imports your test needs.
package com.cedarsoftware.io.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.io.util.SingletonList
// public T get(int index)
public class SingletonList_get_15_STest {

    @Test
    public void testGet() {
        // Create a SingletonList containing a known element.
        SingletonList<String> list = new SingletonList<>("testValue");

        // Valid index 0 should return the stored element.
        assertEquals("testValue", list.get(0));
        assertThat(list.get(0), Matchers.is("testValue"));

        // Index greater than 0 must throw IndexOutOfBoundsException.
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception.
        }

        // Negative index must also throw IndexOutOfBoundsException.
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception.
        }
    }
}
