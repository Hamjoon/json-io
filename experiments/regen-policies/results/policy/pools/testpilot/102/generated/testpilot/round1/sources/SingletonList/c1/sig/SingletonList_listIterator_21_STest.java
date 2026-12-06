package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.UnsupportedOperationException;

public class SingletonList_listIterator_21_STest {

    @Test
    public void testListIterator() {
        // Arrange: a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Act: obtain a ListIterator
        ListIterator<String> it = list.listIterator();

        // Assert initial state
        assertTrue("Iterator should have next element initially", it.hasNext());
        assertFalse("Iterator should not have previous element initially", it.hasPrevious());
        assertThat(it.nextIndex(), Matchers.is(0));
        assertThat(it.previousIndex(), Matchers.is(-1));

        // Retrieve the element
        String next = it.next();
        assertEquals("element", next);

        // State after moving forward
        assertFalse("Iterator should have no further next element", it.hasNext());
        assertTrue("Iterator should have previous element after next()", it.hasPrevious());
        assertThat(it.nextIndex(), Matchers.is(1));
        assertThat(it.previousIndex(), Matchers.is(0));

        // next() now should throw NoSuchElementException
        try {
            it.next();
            fail("Calling next() when no element is available should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Move back to the element
        String prev = it.previous();
        assertEquals("element", prev);

        // State after moving back
        assertTrue("Iterator should have next element after previous()", it.hasNext());
        assertFalse("Iterator should not have previous element after moving back to start", it.hasPrevious());
        assertThat(it.nextIndex(), Matchers.is(0));
        assertThat(it.previousIndex(), Matchers.is(-1));

        // Verify that mutation operations are unsupported
        try {
            it.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.set("new");
            fail("set() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.add("another");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
