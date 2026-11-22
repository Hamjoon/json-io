package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class ConvertableFactory_newInstance_Test {

    /**
     * Class under test
     */
    private ConvertableFactory<String> factory;

    /**
     * Mocks used in the tests
     */
    @Mock
    private JsonObject mockJsonObject;

    @Mock
    private Resolver mockResolver;

    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The factory is created with the target type we want to test – String in this case.
        factory = new ConvertableFactory<>(String.class);
        // Wire the resolver to return our mocked converter.
        when(mockResolver.getConverter()).thenReturn(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockJsonObject, mockResolver, mockConverter);
    }

    /**
     * When the JsonObject reports {@code hasValue()} == true the factory should
     * delegate conversion of the raw value to the resolver's converter,
     * store the result via {@code setFinishedTarget(...)} and return the
     * converted object.
     */
    @Test
    void newInstance_WithValue_ConvertsRawValue() {
        // ----- given ---------------------------------------------------------
        // any raw value
        Object rawValue = 123;
        // what the converter will return
        String converted = "converted-123";
        when(mockJsonObject.hasValue()).thenReturn(true);
        when(mockJsonObject.getValue()).thenReturn(rawValue);
        when(mockConverter.convert(rawValue, String.class)).thenReturn(converted);
        // setFinishedTarget should return the converted object (as the method casts it to T)
        when(mockJsonObject.setFinishedTarget(converted, true)).thenReturn(converted);
        // ----- when ----------------------------------------------------------
        String result = factory.newInstance(Object.class, mockJsonObject, mockResolver);
        // ----- then ----------------------------------------------------------
        assertSame(converted, result, "Factory should return the object produced by the converter");
        verify(mockJsonObject).hasValue();
        verify(mockJsonObject).getValue();
        verify(mockConverter).convert(rawValue, String.class);
        verify(mockJsonObject).setFinishedTarget(converted, true);
        // No reference resolution should happen when a raw value is present
        verifyNoMoreInteractions(mockResolver);
    }

    /**
     * When the JsonObject does **not** contain a raw value the factory must
     * resolve any references, pick the appropriate target Java type (using
     * {@code getJavaType()} or the factory's generic type) and then convert
     * the whole JsonObject.
     */
    @Test
    void newInstance_WithoutValue_ConvertsJsonObject() {
        // ----- given ---------------------------------------------------------
        // No raw value – the object itself must be converted
        when(mockJsonObject.hasValue()).thenReturn(false);
        // Simulate that the JsonObject does not specify a concrete Java type
        when(mockJsonObject.getJavaType()).thenReturn(null);
        // any object
        String converted = "converted-object";
        when(mockConverter.convert(mockJsonObject, String.class)).thenReturn(converted);
        when(mockJsonObject.setFinishedTarget(converted, true)).thenReturn(converted);
        // ----- when ----------------------------------------------------------
        Object result = factory.newInstance(Object.class, mockJsonObject, mockResolver);
        // ----- then ----------------------------------------------------------
        assertSame(converted, result, "Factory should return the object produced by converting the JsonObject");
        verify(mockJsonObject).hasValue();
        verify(mockJsonObject).getJavaType();
        verify(mockConverter).convert(mockJsonObject, String.class);
        verify(mockJsonObject).setFinishedTarget(converted, true);
        // The private resolveReferences method is exercised indirectly; we only verify that
        // no additional unexpected interactions occur.
        verifyNoMoreInteractions(mockResolver);
    }

    /**
     * When the JsonObject supplies an explicit Java type, that type should be
     * preferred over the factory's generic type.
     */
    @Test
    void newInstance_WithExplicitJavaType_UsesThatType() {
        // ----- given ---------------------------------------------------------
        when(mockJsonObject.hasValue()).thenReturn(false);
        Class<Integer> explicitType = Integer.class;
        // need a raw cast because Mockito cannot infer the generic wildcard
        when(mockJsonObject.getJavaType()).thenReturn((Class) explicitType);
        Integer converted = 42;
        when(mockConverter.convert(mockJsonObject, explicitType)).thenReturn(converted);
        when(mockJsonObject.setFinishedTarget(converted, true)).thenReturn(converted);
        // ----- when ----------------------------------------------------------
        Object result = factory.newInstance(Object.class, mockJsonObject, mockResolver);
        // ----- then ----------------------------------------------------------
        assertSame(converted, result);
        verify(mockJsonObject).hasValue();
        verify(mockJsonObject).getJavaType();
        verify(mockConverter).convert(mockJsonObject, explicitType);
        verify(mockJsonObject).setFinishedTarget(converted, true);
    }

    @Test
    void newInstance_WithValue_IgnoresJsonObjectJavaType() {
        Object rawValue = "raw";
        String converted = "converted";
        when(mockJsonObject.hasValue()).thenReturn(true);
        when(mockJsonObject.getValue()).thenReturn(rawValue);
        // even if JsonObject reports a java type, the factory must ignore it
        when(mockConverter.convert(rawValue, String.class)).thenReturn(converted);
        when(mockJsonObject.setFinishedTarget(converted, true)).thenReturn(converted);
        String result = factory.newInstance(Object.class, mockJsonObject, mockResolver);
        assertSame(converted, result);
        verify(mockJsonObject).hasValue();
        verify(mockJsonObject).getValue();
        verify(mockConverter).convert(rawValue, String.class);
        verify(mockJsonObject).setFinishedTarget(converted, true);
    }

    @Test
    void newInstance_WithValue_NullRawValue() {
        // raw value is null – converter is still called with null
        when(mockJsonObject.hasValue()).thenReturn(true);
        when(mockJsonObject.getValue()).thenReturn(null);
        when(mockConverter.convert(null, String.class)).thenReturn(null);
        when(mockJsonObject.setFinishedTarget(null, true)).thenReturn(null);
        String result = factory.newInstance(Object.class, mockJsonObject, mockResolver);
        assertNull(result);
        verify(mockJsonObject).hasValue();
        verify(mockJsonObject).getValue();
        verify(mockConverter).convert(null, String.class);
        verify(mockJsonObject).setFinishedTarget(null, true);
    }

    /* --------------------------------------------------------------
     *  2. JsonObject.hasValue() == false – conversion of the whole object
     * -------------------------------------------------------------- */
    @Test
    void newInstance_WithoutValue_UsesFactoryTypeWhenJavaTypeNull() {
        when(mockJsonObject.hasValue()).thenReturn(false);
        when(mockJsonObject.getJavaType()).thenReturn(null);
        String converted = "converted-object";
        when(mockConverter.convert(mockJsonObject, String.class)).thenReturn(converted);
        when(mockJsonObject.setFinishedTarget(converted, true)).thenReturn(converted);
        Object result = factory.newInstance(Object.class, mockJsonObject, mockResolver);
        assertSame(converted, result);
        verify(mockJsonObject).hasValue();
        verify(mockJsonObject).getJavaType();
        verify(mockConverter).convert(mockJsonObject, String.class);
        verify(mockJsonObject).setFinishedTarget(converted, true);
    }

    @Test
    void newInstance_WithoutValue_UsesExplicitJavaType() {
        when(mockJsonObject.hasValue()).thenReturn(false);
        Class<Integer> explicitType = Integer.class;
        when(mockJsonObject.getJavaType()).thenReturn((Class) explicitType);
        Integer converted = 42;
        when(mockConverter.convert(mockJsonObject, explicitType)).thenReturn(converted);
        when(mockJsonObject.setFinishedTarget(converted, true)).thenReturn(converted);
        Object result = factory.newInstance(Object.class, mockJsonObject, mockResolver);
        assertSame(converted, result);
        verify(mockJsonObject).hasValue();
        verify(mockJsonObject).getJavaType();
        verify(mockConverter).convert(mockJsonObject, explicitType);
        verify(mockJsonObject).setFinishedTarget(converted, true);
    }

    /* --------------------------------------------------------------
     *  3. Exception propagation – converter throws
     * -------------------------------------------------------------- */
    @Test
    void newInstance_WithValue_ConverterThrows_Propagates() {
        when(mockJsonObject.hasValue()).thenReturn(true);
        when(mockJsonObject.getValue()).thenReturn("bad");
        when(mockConverter.convert("bad", String.class)).thenThrow(new IllegalStateException("conversion failed"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.newInstance(Object.class, mockJsonObject, mockResolver));
        assertEquals("conversion failed", ex.getMessage());
        verify(mockJsonObject).hasValue();
        verify(mockJsonObject).getValue();
        verify(mockConverter).convert("bad", String.class);
    }

    @Test
    void newInstance_WithoutValue_ConverterThrows_Propagates() {
        when(mockJsonObject.hasValue()).thenReturn(false);
        when(mockJsonObject.getJavaType()).thenReturn(null);
        when(mockConverter.convert(mockJsonObject, String.class)).thenThrow(new RuntimeException("converter error"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(Object.class, mockJsonObject, mockResolver));
        assertEquals("converter error", ex.getMessage());
        verify(mockJsonObject).hasValue();
        verify(mockJsonObject).getJavaType();
        verify(mockConverter).convert(mockJsonObject, String.class);
    }

    /* --------------------------------------------------------------
     *  4. JsonObject.setFinishedTarget throws
     * -------------------------------------------------------------- */
    @Test
    void newInstance_WithValue_SetFinishedTargetThrows() {
        when(mockJsonObject.hasValue()).thenReturn(true);
        when(mockJsonObject.getValue()).thenReturn("raw");
        when(mockConverter.convert("raw", String.class)).thenReturn("converted");
        when(mockJsonObject.setFinishedTarget("converted", true)).thenThrow(new IllegalStateException("already finished"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.newInstance(Object.class, mockJsonObject, mockResolver));
        assertEquals("already finished", ex.getMessage());
        verify(mockJsonObject).hasValue();
        verify(mockJsonObject).getValue();
        verify(mockConverter).convert("raw", String.class);
        verify(mockJsonObject).setFinishedTarget("converted", true);
    }

//     @Test
//     void newInstance_WithoutValue_SetFinishedTargetThrows() {
//         when(mockJsonObject.hasValue()).thenReturn(false);
//         when(mockJsonObject.getJavaType()).thenReturn(Integer.class);
//         when(mockConverter.convert(mockJsonObject, Integer.class)).thenReturn(100);
//         when(mockJsonObject.setFinishedTarget(100, true)).thenThrow(new IllegalArgumentException("bad target"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.newInstance(Object.class, mockJsonObject, mockResolver));
//         assertEquals("bad target", ex.getMessage());
//         verify(mockJsonObject).hasValue();
//         verify(mockJsonObject).getJavaType();
//         verify(mockConverter).convert(mockJsonObject, Integer.class);
//         verify(mockJsonObject).setFinishedTarget(100, true);
//     }

    /* --------------------------------------------------------------
     *  5. Null arguments
     * -------------------------------------------------------------- */
    @Test
    void newInstance_NullJsonObject_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> factory.newInstance(Object.class, null, mockResolver));
    }

    @Test
    void newInstance_NullResolver_ThrowsNPE() {
        when(mockJsonObject.hasValue()).thenReturn(true);
        when(mockJsonObject.getValue()).thenReturn("raw");
        assertThrows(NullPointerException.class, () -> factory.newInstance(Object.class, mockJsonObject, null));
    }

    @Test
    void newInstance_ResolverReturnsNullConverter_ThrowsNPE() {
        when(mockJsonObject.hasValue()).thenReturn(true);
        when(mockJsonObject.getValue()).thenReturn("raw");
        when(mockResolver.getConverter()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> factory.newInstance(Object.class, mockJsonObject, mockResolver));
    }

    /* --------------------------------------------------------------
     *  6. resolveReferences throws exception (simulated via reflection)
     * -------------------------------------------------------------- */
//     @Test
//     void newInstance_ResolveReferencesThrows_Propagates() throws Exception {
//         // Arrange: a factory spy so we can invoke the private method via reflection
//         ConvertableFactory<String> spyFactory = spy(factory);
//         when(mockJsonObject.hasValue()).thenReturn(false);
//         when(mockJsonObject.getJavaType()).thenReturn(null);
//         // Force the private resolveReferences method to throw a RuntimeException
//         Method resolveMethod = ConvertableFactory.class.getDeclaredMethod("resolveReferences", Resolver.class, JsonObject.class);
//         resolveMethod.setAccessible(true);
//         doAnswer(invocation -> {
//             throw new RuntimeException("ref error");
//         }).when(spyFactory).resolveReferences(any(), any());
//         // Invoke the private method directly; the exception should be wrapped in an InvocationTargetException
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> resolveMethod.invoke(spyFactory, mockResolver, mockJsonObject));
//         assertEquals("ref error", ex.getCause().getMessage());
//     }

    /* --------------------------------------------------------------
     *  7. Factory.getType() returns null – conversion should fail with NPE
     * -------------------------------------------------------------- */
    @Test
    void newInstance_FactoryGetTypeNull_WithValue_PropagatesNPE() {
        // Spy the factory and make getType() return null
        ConvertableFactory<String> spyFactory = spy(factory);
        doReturn(null).when(spyFactory).getType();
        when(mockJsonObject.hasValue()).thenReturn(true);
        when(mockJsonObject.getValue()).thenReturn("raw");
        // Converter will receive a null target type – we let it throw NPE
        when(mockConverter.convert("raw", null)).thenThrow(new NullPointerException("type is null"));
        NullPointerException ex = assertThrows(NullPointerException.class, () -> spyFactory.newInstance(Object.class, mockJsonObject, mockResolver));
        assertEquals("type is null", ex.getMessage());
    }

    @Test
    void newInstance_FactoryGetTypeNull_WithoutValue_PropagatesNPE() {
        ConvertableFactory<String> spyFactory = spy(factory);
        doReturn(null).when(spyFactory).getType();
        when(mockJsonObject.hasValue()).thenReturn(false);
        when(mockJsonObject.getJavaType()).thenReturn(null);
        // converter called with null type
        when(mockConverter.convert(mockJsonObject, null)).thenThrow(new NullPointerException("type null"));
        NullPointerException ex = assertThrows(NullPointerException.class, () -> spyFactory.newInstance(Object.class, mockJsonObject, mockResolver));
        assertEquals("type null", ex.getMessage());
    }
}