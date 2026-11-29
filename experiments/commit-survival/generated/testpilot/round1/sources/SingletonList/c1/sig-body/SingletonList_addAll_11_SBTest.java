package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class SingletonList_addAll_11_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Create a SingletonList with a single element
        SingletonList<String> singleton = new SingletonList<>("first");

        // Prepare a collection to attempt to add
        List<String> toAdd = Arrays.asList("second", "third");

        // This call must throw UnsupportedOperationException
        singleton.addAll(0, toAdd);
    }
}
