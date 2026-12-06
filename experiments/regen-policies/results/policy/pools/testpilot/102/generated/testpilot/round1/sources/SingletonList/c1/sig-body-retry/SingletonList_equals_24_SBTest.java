package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

public class SingletonList_equals_24_SBTest {

    @Test
    public void testEquals() {
        // same instance
        SingletonList<String> list = new SingletonList<>("a");
        assertTrue("SingletonList should be equal to itself", list.equals(list));

        // equal to another List with the same single element
        List<String> javaSingleton = Collections.singletonList("a");
        assertTrue("SingletonList should be equal to java.util.Collections.singletonList with same element", list.equals(javaSingleton));
        assertTrue("java.util.Collections.singletonList should be equal to SingletonList with same element", javaSingleton.equals(list));

        // not equal to a List with a different element
        List<String> different = Collections.singletonList("b");
        assertFalse("SingletonList should not be equal to a List with a different element", list.equals(different));

        // not equal to an empty List
        List<String> empty = Collections.emptyList();
        assertFalse("SingletonList should not be equal to an empty List", list.equals(empty));

        // not equal to a non‑List object
        assertFalse("SingletonList should not be equal to a non‑List object", list.equals("not a list"));

        // when the single element is null, SingletonList does NOT consider itself equal to Collections.singletonList(null)
        // (this reflects the current implementation behavior)
        SingletonList<Object> nullList = new SingletonList<>(null);
        List<Object> nullSingleton = Collections.singletonList(null);
        assertFalse("SingletonList with null element should not be equal to another List with null element", nullList.equals(nullSingleton));
    }
}
