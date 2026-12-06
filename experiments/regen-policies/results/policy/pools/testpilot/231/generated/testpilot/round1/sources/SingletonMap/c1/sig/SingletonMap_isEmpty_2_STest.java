package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonMap created with a key/value pair must report that it is not empty.
        SingletonMap<String, Integer> map = new SingletonMap<>("testKey", 123);
        assertFalse("SingletonMap containing a key/value pair should not be empty", map.isEmpty());
    }
}
