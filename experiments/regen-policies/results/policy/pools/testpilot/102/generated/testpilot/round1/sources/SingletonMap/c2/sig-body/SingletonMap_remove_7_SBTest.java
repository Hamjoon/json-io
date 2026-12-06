package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonMap_remove_7_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemove() {
        // Create a SingletonMap with a single entry.
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 123);
        // Attempt to remove the entry – should throw UnsupportedOperationException.
        map.remove("key");
    }
}
