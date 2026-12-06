package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

public class SingletonList_subList_23_STest {

    @Test
    public void testSubList() {
        // Create a SingletonList containing a single element
        SingletonList<Integer> list = new SingletonList<>(42);

        // subList(0,0) should be an empty list
        List<Integer> emptyFromStart = list.subList(0, 0);
        assertThat(emptyFromStart, Matchers.empty());

        // subList(0,1) should contain the sole element
        List<Integer> full = list.subList(0, 1);
        assertThat(full, Matchers.hasSize(1));
        assertThat(full.get(0), Matchers.equalTo(42));

        // subList(1,1) should also be empty (the tail after the single element)
        List<Integer> emptyFromEnd = list.subList(1, 1);
        assertThat(emptyFromEnd, Matchers.empty());

        // subList with an out‑of‑bounds toIndex should throw IndexOutOfBoundsException
        try {
            list.subList(0, 2);
            fail("Expected IndexOutOfBoundsException for toIndex > size");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // subList with fromIndex > toIndex should also throw IndexOutOfBoundsException
        try {
            list.subList(1, 0);
            fail("Expected IndexOutOfBoundsException for fromIndex > toIndex");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
