package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonList_clear_14_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClear() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");
        // The clear method is expected to throw UnsupportedOperationException
        list.clear();
    }
}
