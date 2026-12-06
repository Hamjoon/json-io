package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemove() {
        // Create a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("singleElement");
        // Attempt to remove the element – should throw UnsupportedOperationException
        list.remove("singleElement");
    }
}
