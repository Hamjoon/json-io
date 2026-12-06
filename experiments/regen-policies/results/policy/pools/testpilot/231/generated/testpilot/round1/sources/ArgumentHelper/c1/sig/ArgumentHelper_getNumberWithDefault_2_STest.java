package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_getNumberWithDefault_2_STest {

    @Test
    public void testGetNumberWithDefault() {
        // default returned when the object is null
        Number resultNull = ArgumentHelper.getNumberWithDefault(null, Integer.valueOf(42));
        assertEquals(Integer.valueOf(42), resultNull);

        // when the object is a Number, it is returned unchanged
        Number resultInt = ArgumentHelper.getNumberWithDefault(Integer.valueOf(5), Integer.valueOf(42));
        assertEquals(Integer.valueOf(5), resultInt);

        Number resultDouble = ArgumentHelper.getNumberWithDefault(Double.valueOf(3.14), Integer.valueOf(0));
        assertEquals(Double.valueOf(3.14), resultDouble);

        // non‑Number objects (String, Boolean, etc.) cause the default to be returned
        Number resultString = ArgumentHelper.getNumberWithDefault("123", Integer.valueOf(7));
        assertEquals(Integer.valueOf(7), resultString);

        Number resultBoolean = ArgumentHelper.getNumberWithDefault(Boolean.TRUE, Long.valueOf(9L));
        assertEquals(Long.valueOf(9L), resultBoolean);

        // default can be null; null should be returned when the object is null
        Number resultBothNull = ArgumentHelper.getNumberWithDefault(null, null);
        assertNull(resultBothNull);
    }
}
