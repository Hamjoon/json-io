package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_lastIndexOf_20_SBTest {

    @Test
    public void testLastIndexOf() {
        // Normal element
        SingletonList<String> list = new SingletonList<>("foo");
        assertThat(list.lastIndexOf("foo"), Matchers.is(0));
        assertThat(list.lastIndexOf("bar"), Matchers.is(-1));

        // Null element handling
        SingletonList<Object> nullList = new SingletonList<>(null);
        assertThat(nullList.lastIndexOf(null), Matchers.is(0));
        assertThat(nullList.lastIndexOf("anything"), Matchers.is(-1));
    }
}
