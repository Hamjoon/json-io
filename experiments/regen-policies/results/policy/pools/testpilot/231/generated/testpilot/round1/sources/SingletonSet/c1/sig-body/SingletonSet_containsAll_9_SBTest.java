package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        String element = "only";
        SingletonSet<String> set = new SingletonSet<>(element);

        // collection with the same single element -> should be true
        Collection<String> same = Collections.singleton(element);
        assertTrue(set.containsAll(same));

        // collection with a different single element -> should be false
        Collection<String> different = Collections.singleton("other");
        assertFalse(set.containsAll(different));

        // collection with more than one element -> should be false
        Collection<String> many = Arrays.asList(element, "other");
        assertFalse(set.containsAll(many));

        // empty collection -> should be false
        Collection<String> empty = Collections.emptyList();
        assertFalse(set.containsAll(empty));
    }
}
