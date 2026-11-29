package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;

public class MetaUtils_getClassIfEnum_2_STest {

    // Simple enum for testing
    private enum TestEnum {
        ONE, TWO
    }

    // Simple non‑enum class for testing
    private static class TestClass {
    }

    @Test
    public void testGetClassIfEnum() {
        // When the class is an enum, the Optional should contain the class itself
        Optional<Class<?>> enumResult = MetaUtils.getClassIfEnum(TestEnum.class);
        assertTrue("Enum result should be present", enumResult.isPresent());
        assertEquals("Enum result should be the enum class", TestEnum.class, enumResult.get());

        // When the class is not an enum, the Optional should be empty
        Optional<Class<?>> nonEnumResult = MetaUtils.getClassIfEnum(TestClass.class);
        assertFalse("Non‑enum result should be empty", nonEnumResult.isPresent());

        // Also verify that passing Object.class (which is not an enum) yields empty
        Optional<Class<?>> objectResult = MetaUtils.getClassIfEnum(Object.class);
        assertFalse("Object result should be empty", objectResult.isPresent());
    }
}
