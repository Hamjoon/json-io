package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class MetaUtils_getClassIfEnum_2_STest {

    private enum SampleEnum { A, B }

    @Test
    public void testGetClassIfEnum() {
        // Enum type should yield a present Optional containing the same class
        Optional<Class<?>> enumResult = MetaUtils.getClassIfEnum(SampleEnum.class);
        assertTrue("Enum class should be recognized as enum", enumResult.isPresent());
        assertEquals("Returned class should be the enum class itself", SampleEnum.class, enumResult.get());

        // Non‑enum type should yield an empty Optional
        Optional<Class<?>> stringResult = MetaUtils.getClassIfEnum(String.class);
        assertFalse("Non‑enum class should not be recognized as enum", stringResult.isPresent());
    }
}
