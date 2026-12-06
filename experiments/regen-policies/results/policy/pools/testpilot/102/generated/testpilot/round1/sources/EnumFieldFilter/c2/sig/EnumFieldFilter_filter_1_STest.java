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
        // EnumFieldFilter is expected to filter (i.e., return true) for enum-typed fields
        assertTrue("Enum field should be filtered (true)", enumResult);
        // Non‑enum fields should not be filtered (i.e., return false)
        assertFalse("Non‑enum field should not be filtered (false)", stringResult);
    }
}
