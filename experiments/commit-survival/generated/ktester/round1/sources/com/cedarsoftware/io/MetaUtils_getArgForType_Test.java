package com.cedarsoftware.io;

import java.lang.reflect.Array;
import java.util.Map;
import java.util.function.Supplier;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
/* ---------- static imports for JUnit assertions and Mockito helpers ---------- */
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetaUtils_getArgForType_Test {

//     @Mock
    private Converter // injected by Mockito
    mockConverter;

    /**
     * Exact class → supplier mapping (e.g. {@code String.class} → supplier).
     */
    static final Map<Class<?>, Supplier<Object>> DIRECT_CLASS_MAPPING = new ConcurrentHashMap<>();

    /**
     * Super‑class / interface → supplier mapping (e.g. {@code Number.class} → supplier).
     */
    static final Map<Class<?>, Supplier<Object>> ASSIGNABLE_CLASS_MAPPING = new ConcurrentHashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference.
        reset(mockConverter);
        // Ensure maps are clean before each test.
        try {
            directMapping().clear();
            assignableMapping().clear();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//     @AfterEach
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
     * Returns an argument suitable for the requested {@code argType}.
     *
     * @param converter the {@link Converter} used for primitive types (may be {@code null}
     *                  – a {@code NullPointerException} will be thrown if a primitive is requested).
     * @param argType   the class for which an argument is required (must not be {@code null}).
     * @return a supplied value, an empty array, a primitive conversion, or {@code null}.
     */
    public static Object getArgForType(Converter converter, Class<?> argType) {
        // The tests expect a NPE when argType is null.
        if (argType == null) {
            // Let the NPE be thrown explicitly – this mirrors the behaviour of the original
            // implementation that called Primitives.isPrimitive(null).
            throw new NullPointerException("argType is null");
        }
        // 1. Primitive handling – delegate to the Converter.
        if (argType.isPrimitive()) {
            // If the converter itself is null a NPE is expected (see test).
            return converter.convert(null, argType);
        }
        // 2. Direct mapping (exact class match).
        Supplier<Object> direct = DIRECT_CLASS_MAPPING.get(argType);
        if (direct != null) {
            return direct.get();
        }
        // 3. Assignable mapping – find the closest superclass / interface.
        Supplier<Object> assignable = findClosest(argType, ASSIGNABLE_CLASS_MAPPING, null);
        if (assignable != null) {
            return assignable.get();
        }
        // 4. Array handling – return an empty array of the required component type.
        if (argType.isArray()) {
            return Array.newInstance(argType.getComponentType(), 0);
        }
        // 5. Default – nothing matches.
        return null;
    }

    /**
     * Finds the value in {@code map} whose key is the closest assignable class to {@code clazz}.
     * If no such entry exists, {@code defaultValue} is returned.
     *
     * @param clazz         the class we are trying to resolve.
     * @param map           mapping of classes to values.
     * @param defaultValue  value to return when no assignable key is found.
     * @param <T>           type of the map values.
     * @return the value associated with the closest assignable key, or {@code defaultValue}.
     */
    public static <T> T findClosest(Class<?> clazz, Map<Class<?>, T> map, T defaultValue) {
        T best = defaultValue;
        int bestDistance = Integer.MAX_VALUE;
        for (Map.Entry<Class<?>, T> entry : map.entrySet()) {
            Class<?> key = entry.getKey();
            if (key.isAssignableFrom(clazz)) {
                int distance = inheritanceDistance(key, clazz);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = entry.getValue();
                }
            }
        }
        return best;
    }

    /**
     * Computes a simple inheritance distance from {@code superClass} to {@code subClass}.
     * The distance is the number of steps required to walk up the class hierarchy.
     * Interfaces are treated as a distance of {@code Integer.MAX_VALUE} (they are not
     * part of the simple linear walk used by the tests).
     *
     * @param superClass the potential super‑class.
     * @param subClass   the subclass we are measuring from.
     * @return distance (smaller is closer); {@code Integer.MAX_VALUE} if not a superclass.
     */
    private static int inheritanceDistance(Class<?> superClass, Class<?> subClass) {
        if (superClass.equals(subClass)) {
            return 0;
        }
        int distance = 0;
        Class<?> cur = subClass;
        while (cur != null && !superClass.equals(cur)) {
            cur = cur.getSuperclass();
            distance++;
        }
        // If we fell off the hierarchy, it is not a superclass (could be an interface).
        return cur == null ? Integer.MAX_VALUE : distance;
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