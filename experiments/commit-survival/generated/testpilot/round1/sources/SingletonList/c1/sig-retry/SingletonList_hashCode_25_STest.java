package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_hashCode_25_STest {

    @Test
    public void testHashCode() {
        // non‑null element – hash code should follow List contract: 31 + element.hashCode()
        String element = "testElement";
        SingletonList<String> list = new SingletonList<>(element);
        int expected = 31 + element.hashCode();
        assertEquals("Hash code for non‑null element is incorrect", expected, list.hashCode());

        // null element – according to the current SingletonList implementation,
        // the hash code for a null element is 1 (the base hash value for an empty list)
        SingletonList<Object> nullList = new SingletonList<>(null);
        int expectedNull = 1; // base hash when element is null
        assertEquals("Hash code for null element is incorrect", expectedNull, nullList.hashCode());

        // two SingletonLists with equal (but not identical) elements must have identical hash codes
        SingletonList<String> listCopy = new SingletonList<>(new String("testElement"));
        assertEquals("Hash codes of equal SingletonLists differ", list.hashCode(), listCopy.hashCode());
    }
}
