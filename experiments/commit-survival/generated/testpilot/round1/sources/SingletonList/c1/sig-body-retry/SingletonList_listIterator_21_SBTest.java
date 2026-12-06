package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SingletonList#listIterator()}.
 */
public class SingletonList_listIterator_21_SBTest {

    @Test
    public void testListIterator() {
        // Arrange: create a SingletonList with a known element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: obtain a ListIterator via the no‑arg method
        ListIterator<String> it = list.listIterator();

        // Initial state checks
        assertThat("initial nextIndex", it.nextIndex(), is(0));
        assertThat("initial previousIndex", it.previousIndex(), is(-1));
        assertTrue("hasNext should be true before iteration", it.hasNext());
        assertFalse("hasPrevious should be false before iteration", it.hasPrevious());

        // Retrieve the element
        String next = it.next();
        assertThat("next() should return the stored element", next, is(element));

        // State after one next()
        assertThat("nextIndex after next()", it.nextIndex(), is(1));
        assertThat("previousIndex after next()", it.previousIndex(), is(0));
        assertFalse("hasNext should be false after consuming the only element", it.hasNext());
        assertTrue("hasPrevious should be true after next()", it.hasPrevious());

        // previous() should bring us back to the element
        String prev = it.previous();
        assertThat("previous() should return the same element", prev, is(element));

        // State after previous()
        assertThat("nextIndex after previous()", it.nextIndex(), is(0));
        assertThat("previousIndex after previous()", it.previousIndex(), is(-1));
        assertTrue("hasNext should be true after previous()", it.hasNext());
        assertFalse("hasPrevious should be false after previous()", it.hasPrevious());

        // Verify that calling next() again works
        assertThat(it.next(), is(element));

        // Verify that iterator throws NoSuchElementException when over‑stepping
        assertFalse("hasNext should now be false", it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() past the end");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Verify that iterator throws NoSuchElementException when calling previous() before start
        it = list.listIterator(); // reset iterator
        try {
            it.previous();
            fail("Expected NoSuchElementException when calling previous() before the start");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Verify that remove() is unsupported
        it = list.listIterator();
        it.next(); // move to the element
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that set() *is* supported (it should replace the stored element)
        it = list.listIterator();
        it.next(); // move to the element
        it.set("new"); // should not throw
        assertThat("element should be replaced after set()", list.get(0), is("new"));
        // Reset iterator to verify the new value is returned
        it = list.listIterator();
        assertThat(it.next(), is("new"));

        // Verify that add() is unsupported
        it = list.listIterator();
        try {
            it.add("new");
            fail("Expected UnsupportedOperationException from add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
