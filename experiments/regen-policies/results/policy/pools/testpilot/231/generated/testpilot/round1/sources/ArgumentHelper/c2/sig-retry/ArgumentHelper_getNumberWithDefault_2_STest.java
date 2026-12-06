package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_getNumberWithDefault_2_STest {

    @Test
    public void testObjectIsNumberReturnsItself() {
        // Case 1: The object is a Number – should be returned unchanged.
        Number result = ArgumentHelper.getNumberWithDefault(Integer.valueOf(5), Long.valueOf(10L));
        assertEquals("When the object is a Number it should be returned", Integer.valueOf(5), result);
    }

    @Test
    public void testObjectIsNullReturnsDefault() {
        // Case 2: The object is null – should return the supplied default.
        Number result = ArgumentHelper.getNumberWithDefault(null, Double.valueOf(3.14));
        assertEquals("When the object is null the default should be returned", Double.valueOf(3.14), result);
    }

    @Test
    public void testObjectIsNotNumberThrowsClassCastException() {
        // Case 3: The object is not a Number – the current implementation throws a ClassCastException.
        try {
            ArgumentHelper.getNumberWithDefault("not a number", Float.valueOf(2.5f));
            fail("Expected a ClassCastException when the object is not a Number");
        } catch (ClassCastException e) {
            // Expected exception – test passes.
        }
    }
}
