package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArgumentHelper_getNumberWithDefault_2_SBTest {

    @Test
    public void testGetNumberWithDefault() {
        Number defaultNum = 42;

        // When the object is null, the default should be returned (same instance)
        assertSame("Null input should return the default instance", defaultNum,
                ArgumentHelper.getNumberWithDefault(null, defaultNum));

        // When the object is a Number, it should be returned unchanged
        Integer intVal = 7;
        Number result = ArgumentHelper.getNumberWithDefault(intVal, defaultNum);
        assertEquals("Integer value should be returned unchanged", intVal, result);

        Double doubleVal = 3.14;
        result = ArgumentHelper.getNumberWithDefault(doubleVal, defaultNum);
        assertEquals("Double value should be returned unchanged", doubleVal, result);

        // When the object is not a Number, a ClassCastException is expected
        try {
            ArgumentHelper.getNumberWithDefault("not a number", defaultNum);
            fail("Expected ClassCastException when non‑Number is supplied");
        } catch (ClassCastException expected) {
            // Expected exception
        }
    }
}
