package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.*;

public class SingletonList_indexOf_19_SBTest {

    @Test
    public void testIndexOf() throws Exception {
        // 1. Normal usage – element present and equal
        SingletonList list = new SingletonList("alpha");
        assertEquals(0, list.indexOf("alpha"));
        assertEquals(-1, list.indexOf("beta"));

        // 2. Equality with a different but equal instance
        String s = new String("gamma");
        SingletonList list2 = new SingletonList(s);
        assertEquals(0, list2.indexOf(new String("gamma")));

        // 3. Internal element is UNINITIALIZED – should behave like an empty list
        SingletonList empty = (SingletonList) SingletonList.class.getDeclaredConstructor().newInstance();

        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);

        Field uninitField = SingletonList.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object UNINITIALIZED = uninitField.get(null);

        elementField.set(empty, UNINITIALIZED);

        assertEquals(-1, empty.indexOf("anything"));
    }
}
