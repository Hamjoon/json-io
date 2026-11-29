package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClear() {
        // Create a SingletonMap with a single entry.
        SingletonMap<String, String> map = new SingletonMap<>("key", "value");
        // The clear method is expected to throw UnsupportedOperationException.
        map.clear();
        // If no exception is thrown, the test will fail automatically because of the expected attribute.
    }
}
