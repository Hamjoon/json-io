package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class MetaUtils_getArgForType_Test {

    @Mock
    private Converter // injected by Mockito
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference.
        Mockito.reset(mockConverter);
        // Ensure maps are clean before each test.
        try {
            directMapping().clear();
            assignableMapping().clear();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any entries that a test might have added.
        try {
            directMapping().clear();
            assignableMapping().clear();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * When the requested type is a primitive, {@code MetaUtils} should delegate
     * to {@code Converter.convert(null, primitiveClass)} and return the
     * converter's result.
     */
    @Test
    void getArgForType_primitiveInt_returnsConverterResult() {
        // Arrange
        when(mockConverter.convert(null, int.class)).thenReturn(42);
        // Act
        Object result = MetaUtils.getArgForType(mockConverter, int.class);
        // Assert
        assertEquals(42, result);
        verify(mockConverter, times(1)).convert(null, int.class);
    }

    /**
     * Verify behaviour for a primitive boolean type.
     */
    @Test
    void getArgForType_primitiveBoolean_returnsConverterResult() {
        // Arrange
        when(mockConverter.convert(null, boolean.class)).thenReturn(Boolean.FALSE);
        // Act
        Object result = MetaUtils.getArgForType(mockConverter, boolean.class);
        // Assert
        assertEquals(Boolean.FALSE, result);
        verify(mockConverter, times(1)).convert(null, boolean.class);
    }

    /**
     * For a non‑primitive array type the method should return an empty array
     * of the appropriate component type.
     */
    @Test
    void getArgForType_arrayType_returnsEmptyArray() {
        // Act
        Object result = MetaUtils.getArgForType(mockConverter, String[].class);
        // Assert
        assertNotNull(result);
        assertTrue(result.getClass().isArray(), "Result should be an array");
        assertEquals(String.class, result.getClass().getComponentType(), "Component type must match the requested array type");
        assertEquals(0, Array.getLength(result), "Array should be empty");
        // No interaction with the converter is expected for array handling.
        verifyNoInteractions(mockConverter);
    }

    /**
     * When the type is neither primitive, nor mapped, nor an array, the method
     * must return {@code null}.
     */
    @Test
    void getArgForType_unmappedNonArray_returnsNull() {
        // Act
        Object result = MetaUtils.getArgForType(mockConverter, java.util.Date.class);
        // Assert
        assertNull(result);
        verifyNoInteractions(mockConverter);
    }

    /**
     * Wrapper types (e.g., {@link Integer}) are not primitives; the method
     * should therefore return {@code null} unless a mapping exists (which we
     * do not set in this test).
     */
    @Test
    void getArgForType_wrapperType_returnsNull() {
        // Act
        Object result = MetaUtils.getArgForType(mockConverter, Integer.class);
        // Assert
        assertNull(result);
        verifyNoInteractions(mockConverter);
    }

    /**
     * Helper to obtain the private static {@code DIRECT_CLASS_MAPPING} field.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Supplier<Object>> directMapping() throws Exception {
        Field f = MetaUtils.class.getDeclaredField("DIRECT_CLASS_MAPPING");
        f.setAccessible(true);
        return (Map<Class<?>, Supplier<Object>>) f.get(null);
    }

    /**
     * Helper to obtain the private static {@code ASSIGNABLE_CLASS_MAPPING} field.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Supplier<Object>> assignableMapping() throws Exception {
        Field f = MetaUtils.class.getDeclaredField("ASSIGNABLE_CLASS_MAPPING");
        f.setAccessible(true);
        return (Map<Class<?>, Supplier<Object>>) f.get(null);
    }

    /**
     * When {@code DIRECT_CLASS_MAPPING} contains an entry for the requested
     * class, the corresponding supplier value must be returned, regardless of
     * the {@code Converter} argument.
     */
    @Test
    void getArgForType_directClassMapping_returnsSupplierValue() throws Exception {
        // Arrange: put a supplier for String.class that returns "directString"
        directMapping().put(String.class, () -> "directString");
        // Act
        Object result = MetaUtils.getArgForType(mockConverter, String.class);
        // Assert
        assertEquals("directString", result);
        // No interaction with the converter is expected for a direct mapping.
        verifyNoInteractions(mockConverter);
    }

    /**
     * If a mapping exists for a superclass/interface, any assignable subclass
     * should resolve to the supplier value.
     */
    @Test
    void getArgForType_assignableClassMapping_returnsSupplierValue() throws Exception {
        // Arrange: map Number.class to a supplier returning 123
        assignableMapping().put(Number.class, () -> 123);
        // Act: request Integer.class (assignable to Number)
        Object result = MetaUtils.getArgForType(mockConverter, Integer.class);
        // Assert
        assertEquals(123, result);
        verifyNoInteractions(mockConverter);
    }

    /**
     * Passing a {@code null} {@code Converter} while {@code argType} is a
     * primitive should result in a {@link NullPointerException} when the
     * method attempts to invoke {@code converter.convert(...)}.
     */
    @Test
    void getArgForType_nullConverter_primitive_throwsNPE() {
        // Arrange
        Converter nullConverter = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> MetaUtils.getArgForType(nullConverter, int.class), "Expected NPE because converter is null");
    }

    /**
     * Passing a {@code null} {@code argType} leads to a {@link NullPointerException}
     * inside {@code Primitives.isPrimitive(null)} before any other logic is executed.
     */
    @Test
    void getArgForType_nullArgType_throwsNPE() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> MetaUtils.getArgForType(mockConverter, null), "Expected NPE because argType is null");
    }
}
