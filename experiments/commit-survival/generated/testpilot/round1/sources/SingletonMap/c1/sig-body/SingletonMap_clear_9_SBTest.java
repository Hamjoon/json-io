package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonMap_clear_9_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClear() {
        SingletonMap<String, String> map = new SingletonMap<>("key", "value");
        map.clear();
    }
}
