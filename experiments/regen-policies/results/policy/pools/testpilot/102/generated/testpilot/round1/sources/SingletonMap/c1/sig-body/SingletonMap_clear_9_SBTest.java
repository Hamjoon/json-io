package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClear() {
        // Create a SingletonMap with a single entry.
        SingletonMap<String, String> map = new SingletonMap<>("key", "value");
        // The clear operation is not supported and must throw an exception.
        map.clear();
    }
}
