package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_addAll_10_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Create a SingletonList with a single element
        SingletonList<String> singleton = new SingletonList<>("first");

        // Prepare a collection to add
        java.util.List<String> toAdd = java.util.Arrays.asList("second", "third");

        // This call must throw UnsupportedOperationException
        singleton.addAll(toAdd);
    }
}
