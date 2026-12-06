package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_getNumberWithDefault_2_STest {

    @Test
    public void testGetNumberWithDefault() {
        // Case 1: The object is a Number – should be returned unchanged.
        Number resultNumber = ArgumentHelper.getNumberWithDefault(Integer.valueOf(5), Long.valueOf(10L));
        assertEquals("When the object is a Number it should be returned", Integer.valueOf(5), resultNumber);

        // Case 2: The object is null – should return the supplied default.
        Number resultNull = ArgumentHelper.getNumberWithDefault(null, Double.valueOf(3.14));
        assertEquals("When the object is null the default should be returned", Double.valueOf(3.14), resultNull);

        // Case 3: The object is not a Number – should return the supplied default.
        Number resultNonNumber = ArgumentHelper.getNumberWithDefault("not a number", Float.valueOf(2.5f));
        assertEquals("When the object is not a Number the default should be returned", Float.valueOf(2.5f), resultNonNumber);
    }
}
