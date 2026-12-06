package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonList_size_1_SBTest {

    @Test
    public void testSize() {
        // List with a single element should report size 1
        SingletonList<String> list = new SingletonList<>("element");
        assertThat(list.size(), Matchers.is(1));

        // List that has not been initialized should report size 0
        SingletonList<String> emptyList = new SingletonList<>();
        assertThat(emptyList.size(), Matchers.is(0));
    }
}
