package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EnumFieldFilter_filter_1_STest {

    private enum SampleEnum { ONE, TWO }

    private static class SampleClass {
        public SampleEnum enumField;
        public String stringField;
    }

    @Test
    public void testFilter() throws NoSuchFieldException {
        // Arrange
        EnumFieldFilter filter = new EnumFieldFilter();

        Field enumFld = SampleClass.class.getDeclaredField("enumField");
        Field stringFld = SampleClass.class.getDeclaredField("stringField");

        // Act
        boolean enumResult = filter.filter(enumFld);
        boolean stringResult = filter.filter(stringFld);

        // Assert
        // According to the current implementation, EnumFieldFilter does NOT filter enum‑typed fields
        // (i.e., returns false). It filters non‑enum fields (i.e., returns true).
        assertFalse("Enum field should NOT be filtered (false)", enumResult);
        assertTrue("Non‑enum field should be filtered (true)", stringResult);
    }
}
