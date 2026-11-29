package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClear() {
        // Create a SingletonMap with a single entry
        SingletonMap<String, String> map = new SingletonMap<>("key", "value");
        // Attempt to clear the map, which should throw UnsupportedOperationException
        map.clear();
    }
}
