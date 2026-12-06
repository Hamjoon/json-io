package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.util.Optional;
import static org.junit.Assert.*;

public class MetaUtils_getClassIfEnum_2_SBTest {

    // Simple enum for direct enum test
    private enum SimpleEnum {
        ONE, TWO
    }

    // Enum with a constant that has a class body, producing a synthetic subclass
    private enum ComplexEnum {
        CONSTANT {
            @Override
            public String toString() {
                return "custom";
            }
        },
        OTHER
    }

    @Test
    public void testGetClassIfEnum() {
        // 1. Direct enum class should be returned wrapped in Optional
        Optional<Class<?>> direct = MetaUtils.getClassIfEnum(SimpleEnum.class);
        assertTrue("Direct enum should be present", direct.isPresent());
        assertEquals("Returned class should be the enum itself", SimpleEnum.class, direct.get());

        // 2. Non‑enum class should yield an empty Optional
        Optional<Class<?>> nonEnum = MetaUtils.getClassIfEnum(String.class);
        assertFalse("Non‑enum should return empty Optional", nonEnum.isPresent());

        // 3. Synthetic subclass of an enum constant (has class body) should resolve to its enclosing enum
        Class<?> syntheticSubclass = ComplexEnum.CONSTANT.getClass();
        assertFalse("Synthetic subclass is not itself an enum", syntheticSubclass.isEnum());

        Optional<Class<?>> fromSynthetic = MetaUtils.getClassIfEnum(syntheticSubclass);
        assertTrue("Synthetic subclass should resolve to its enclosing enum", fromSynthetic.isPresent());
        assertEquals("Enclosing enum should be ComplexEnum", ComplexEnum.class, fromSynthetic.get());
    }
}
