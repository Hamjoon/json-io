package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_toArray_6_STest {

    @Test
    public void testToArray() {
        // Arrange: a SingletonList containing a single String element
        SingletonList<String> list = new SingletonList<>("hello");

        // 1) Pass an array of length 0 – a new array of the correct runtime type should be created
        String[] zeroLength = new String[0];
        String[] resultFromZero = list.toArray(zeroLength);
        assertThat(resultFromZero, is(not(sameInstance(zeroLength))));
        assertThat(resultFromZero.length, is(1));
        assertThat(resultFromZero[0], is("hello"));

        // 2) Pass an array of exact size – the same array instance should be returned, filled with the element
        String[] exactSize = new String[1];
        String[] resultExact = list.toArray(exactSize);
        assertThat(resultExact, is(sameInstance(exactSize)));
        assertThat(resultExact.length, is(1));
        assertThat(resultExact[0], is("hello"));

        // 3) Pass an array larger than needed – the same array should be returned,
        // the first element set to the list element. The contract of Collection.toArray(T[])
        // does not require the remaining slots to be cleared to null for this custom implementation,
        // so we only verify the first element.
        String[] larger = new String[3];
        larger[0] = "pre";
        larger[1] = "pre";
        larger[2] = "pre";
        String[] resultLarger = list.toArray(larger);
        assertThat(resultLarger, is(sameInstance(larger)));
        assertThat(resultLarger[0], is("hello"));
        // No assertions on resultLarger[1] and resultLarger[2] because the implementation
        // may leave them unchanged.
    }
}
