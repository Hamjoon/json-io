package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link GetMethodAccessorFactory#buildAccessor(java.lang.reflect.Field, java.util.Map, String)}.
 */
public class GetMethodAccessorFactory_buildAccessor_1_SBTest {

    // Simple class used for reflection in the test
    public static class Sample {
        private String value;
        private int other;

        public String getValueCustom() { return value; }
        public int getOther() { return other; }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // Field that has a non‑standard getter name defined in the map
        Field valueField = Sample.class.getDeclaredField("value");

        // Field that does NOT have a non‑standard getter name (default getter expected)
        Field otherField = Sample.class.getDeclaredField("other");

        // Build the nonStandardGetters map: Sample.class -> ("value" -> "getValueCustom")
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        Map<String, String> sampleMap = new HashMap<>();
        sampleMap.put("value", "getValueCustom");
        nonStandardGetters.put(Sample.class, sampleMap);

        // Mock the static Accessor.createMethodAccessor(...) method
        Accessor mockAccessorForValue = Mockito.mock(Accessor.class);
        Accessor mockAccessorForOther = Mockito.mock(Accessor.class);

        try (MockedStatic<Accessor> mockedAccessor = Mockito.mockStatic(Accessor.class)) {
            // First call (value field) returns mockAccessorForValue
            mockedAccessor.when(() -> Accessor.createMethodAccessor(eq(valueField), eq("getValueCustom"), eq("uniqueValue")))
                    .thenReturn(mockAccessorForValue);
            // Second call (other field) returns mockAccessorForOther
            mockedAccessor.when(() -> Accessor.createMethodAccessor(eq(otherField), eq("getOther"), eq("uniqueOther")))
                    .thenReturn(mockAccessorForOther);

            // -----------------------------------------------------------------
            // Act
            // -----------------------------------------------------------------
            Accessor resultValue = factory.buildAccessor(valueField, nonStandardGetters, "uniqueValue");
            Accessor resultOther = factory.buildAccessor(otherField, nonStandardGetters, "uniqueOther");

            // -----------------------------------------------------------------
            // Assert
            // -----------------------------------------------------------------
            // Verify that the static factory method was called with the expected arguments
            mockedAccessor.verify(() -> Accessor.createMethodAccessor(eq(valueField), eq("getValueCustom"), eq("uniqueValue")));
            mockedAccessor.verify(() -> Accessor.createMethodAccessor(eq(otherField), eq("getOther"), eq("uniqueOther")));

            // The returned Accessor instances should be the mocks we supplied
            assertSame("Accessor for 'value' field should be the mocked instance", mockAccessorForValue, resultValue);
            assertSame("Accessor for 'other' field should be the mocked instance", mockAccessorForOther, resultOther);
        }
    }
}
