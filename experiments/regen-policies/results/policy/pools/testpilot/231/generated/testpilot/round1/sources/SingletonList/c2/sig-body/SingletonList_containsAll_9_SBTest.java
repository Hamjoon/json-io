package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.Collection;

public class SingletonList_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // Create a SingletonList containing a single element "a"
        SingletonList<String> singleton = new SingletonList<>("a");

        // 1. Collection size == 1 and element is present -> should return true
        Collection<String> present = Collections.singleton("a");
        assertThat("containsAll should return true when the single element matches",
                singleton.containsAll(present), is(true));

        // 2. Collection size == 1 but element is different -> should return false
        Collection<String> absent = Collections.singleton("b");
        assertThat("containsAll should return false when the single element does not match",
                singleton.containsAll(absent), is(false));

        // 3. Collection size > 1 -> should always return false regardless of contents
        List<String> larger = new ArrayList<>();
        larger.add("a");
        larger.add("b");
        assertThat("containsAll should return false for collections larger than size 1",
                singleton.containsAll(larger), is(false));
    }
}
