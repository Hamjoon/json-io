package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;

public class SingletonSet_addAll_10_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Create a SingletonSet with a single element
        SingletonSet<String> set = new SingletonSet<>("onlyElement");

        // Prepare a collection to add
        Collection<String> toAdd = Arrays.asList("first", "second");

        // This call must throw UnsupportedOperationException
        set.addAll(toAdd);
    }
}
