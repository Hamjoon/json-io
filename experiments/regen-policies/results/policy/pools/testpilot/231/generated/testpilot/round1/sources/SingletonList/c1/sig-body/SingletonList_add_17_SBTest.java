package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_17_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAdd() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("original");
        // Attempt to add another element at index 0 – should throw UnsupportedOperationException
        list.add(0, "newElement");
    }
}
