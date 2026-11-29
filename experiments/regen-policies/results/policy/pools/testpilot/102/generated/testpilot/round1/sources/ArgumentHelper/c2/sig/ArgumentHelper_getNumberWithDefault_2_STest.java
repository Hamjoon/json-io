package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_getNumberWithDefault_2_STest {

    @Test
    public void testGetNumberWithDefault() {
        Number defaultNum = Integer.valueOf(100);

        // 1. null input should return the default value
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultNum);
        assertSame("When the object is null the default should be returned", defaultNum, result);

        // 2. When the object is already a Number it should be returned unchanged
        Number intNum = Integer.valueOf(5);
        result = ArgumentHelper.getNumberWithDefault(intNum, defaultNum);
        // The method may return the same instance or an equal one; we check equality of value
        assertEquals("A Number argument should be returned unchanged (value check)", intNum.intValue(), result.intValue());

        // 3. A numeric String should be parsed to a Number
        result = ArgumentHelper.getNumberWithDefault("42", defaultNum);
        assertEquals("String \"42\" should be parsed to the integer 42", 42, result.intValue());

        // 4. A floating‑point String should be parsed to a Number preserving the fraction
        result = ArgumentHelper.getNumberWithDefault("3.14", defaultNum);
        assertEquals("String \"3.14\" should be parsed to the double 3.14", 3.14, result.doubleValue(), 0.000001);

        // 5. A non‑numeric String should cause the default to be returned
        result = ArgumentHelper.getNumberWithDefault("not-a-number", defaultNum);
        assertSame("Non‑numeric strings should result in the default being returned", defaultNum, result);
    }
}
