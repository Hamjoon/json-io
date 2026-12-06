package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonList_listIterator_22_STest {

    @Test
    public void testListIterator() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("one");

        // ----------- iterator starting at index 0 -----------
        ListIterator<String> it0 = list.listIterator(0);

        // initial state
        assertThat(it0.hasPrevious(), is(false));
        assertThat(it0.previousIndex(), is(-1));
        assertThat(it0.hasNext(), is(true));
        assertThat(it0.nextIndex(), is(0));

        // move forward
        assertThat(it0.next(), is("one"));
        assertThat(it0.nextIndex(), is(1));
        assertThat(it0.hasNext(), is(false));
        assertThat(it0.hasPrevious(), is(true));
        assertThat(it0.previousIndex(), is(0));

        // move backward
        assertThat(it0.previous(), is("one"));
        assertThat(it0.previousIndex(), is(-1));
        assertThat(it0.hasPrevious(), is(false));
        assertThat(it0.hasNext(), is(true));
        assertThat(it0.nextIndex(), is(0));

        // ----------- iterator starting at index 1 -----------
        ListIterator<String> it1 = list.listIterator(1);

        // initial state at end of list
        assertThat(it1.hasNext(), is(false));
        assertThat(it1.nextIndex(), is(1));
        assertThat(it1.hasPrevious(), is(true));
        assertThat(it1.previousIndex(), is(0));

        // move backward
        assertThat(it1.previous(), is("one"));
        assertThat(it1.previousIndex(), is(-1));
        assertThat(it1.hasPrevious(), is(false));
        assertThat(it1.hasNext(), is(true));
        assertThat(it1.nextIndex(), is(0));

        // ----------- invalid index should throw IndexOutOfBoundsException -----------
        try {
            list.listIterator(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.listIterator(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }
}
