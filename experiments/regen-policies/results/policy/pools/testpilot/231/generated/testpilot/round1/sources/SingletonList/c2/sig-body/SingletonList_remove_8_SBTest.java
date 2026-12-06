package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonList_remove_8_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemove() {
        // Create a singleton list containing a single element.
        SingletonList<String> list = new SingletonList<>("element");
        // Attempt to remove the element – should throw UnsupportedOperationException.
        list.remove("element");
    }
}
