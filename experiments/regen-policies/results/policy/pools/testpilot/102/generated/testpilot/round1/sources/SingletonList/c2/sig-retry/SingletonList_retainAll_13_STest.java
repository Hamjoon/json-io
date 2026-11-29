package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;

public class SingletonList_retainAll_13_STest {

    @Test
    public void testRetainAllWhenElementIsPresentThrowsException() {
        // retainAll is not supported by SingletonList and should throw UnsupportedOperationException
        SingletonList<String> list = new SingletonList<>("foo");
        Collection<String> keep = Arrays.asList("foo", "bar", "baz");

        try {
            list.retainAll(keep);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the list remains unchanged after the failed operation
        assertEquals("List size should remain 1 after failed retainAll", 1, list.size());
        assertEquals("The element should still be 'foo'", "foo", list.get(0));
    }

    @Test
    public void testRetainAllWhenElementIsAbsentThrowsException() {
        // retainAll is not supported by SingletonList and should throw UnsupportedOperationException
        SingletonList<String> list = new SingletonList<>("foo");
        Collection<String> discard = Collections.singleton("baz");

        try {
            list.retainAll(discard);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the list remains unchanged after the failed operation
        assertEquals("List size should remain 1 after failed retainAll", 1, list.size());
        assertFalse("isEmpty() should report false after failed retainAll", list.isEmpty());
        assertEquals("The element should still be 'foo'", "foo", list.get(0));
    }
}
