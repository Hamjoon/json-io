package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.UnsupportedOperationException;

public class SingletonList_listIterator_21_SBTest {

    @Test
    public void testListIterator() {
        // Arrange: create a SingletonList with a known element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: obtain a ListIterator via the no‑arg method
        ListIterator<String> it = list.listIterator();

        // Assert initial state
        assertThat(it.hasPrevious(), Matchers.is(false));
        assertThat(it.hasNext(), Matchers.is(true));
        assertThat(it.nextIndex(), Matchers.is(0));
        assertThat(it.previousIndex(), Matchers.is(-1));

        // Retrieve the element
        String next = it.next();
        assertThat(next, Matchers.is(element));

        // After moving forward, iterator should be at the end
        assertThat(it.hasNext(), Matchers.is(false));
        assertThat(it.hasPrevious(), Matchers.is(true));
        assertThat(it.nextIndex(), Matchers.is(1));
        assertThat(it.previousIndex(), Matchers.is(0));

        // Calling next() now should throw NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() at end of list");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Move back to the element
        String prev = it.previous();
        assertThat(prev, Matchers.is(element));

        // After moving back, iterator should be at the start again
        assertThat(it.hasPrevious(), Matchers.is(false));
        assertThat(it.hasNext(), Matchers.is(true));
        assertThat(it.nextIndex(), Matchers.is(0));
        assertThat(it.previousIndex(), Matchers.is(-1));

        // Verify that remove() and set() are unsupported
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.set("new");
            fail("Expected UnsupportedOperationException from set()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that add() is also unsupported (if the implementation follows typical immutable singleton list)
        try {
            it.add("new");
            fail("Expected UnsupportedOperationException from add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
