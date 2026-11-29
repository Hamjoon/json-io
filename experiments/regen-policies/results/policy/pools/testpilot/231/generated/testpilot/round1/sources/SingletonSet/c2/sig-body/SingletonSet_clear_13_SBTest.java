package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_clear_13_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClear() {
        // Create a SingletonSet with a sample element
        SingletonSet<String> set = new SingletonSet<>("sample");
        // The clear operation is not supported and should throw an exception
        set.clear();
    }
}
