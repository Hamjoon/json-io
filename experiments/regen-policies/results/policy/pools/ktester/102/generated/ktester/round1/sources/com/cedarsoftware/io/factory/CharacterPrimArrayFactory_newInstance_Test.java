package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CharacterPrimArrayFactory_newInstance_Test {

    private CharacterPrimArrayFactory factory;

    // not used by the method but required for signature
    @Mock
    private Resolver resolver;

    // will be configured per test
    @Mock
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        factory = new CharacterPrimArrayFactory();
    }

    private static Stream<Arguments> provideSingleStringScenarios() {
        return Stream.of(// regular non‑empty string
        Arguments.of("test", "test".toCharArray()), // empty string -> empty char[]
        Arguments.of("", new char[0]), // Unicode string
        Arguments.of("こんにちは", "こんにちは".toCharArray()));
    }

    @Test
    void newInstance_itemsIsNull_returnsNull() {
        // given
        when(jsonObject.getItems()).thenReturn(null);
        // setTarget should simply return the argument it receives; we simulate that with an Answer
        when(jsonObject.setTarget(null)).thenAnswer(invocation -> invocation.getArgument(0));
        // when
        char[] result = factory.newInstance(char[].class, jsonObject, resolver);
        // then
        assertNull(result);
        verify(jsonObject).setTarget(null);
    }

    @Test
    void newInstance_emptyArray_returnsEmptyCharArray() {
        // given
        Object[] empty = new Object[0];
        when(jsonObject.getItems()).thenReturn(empty);
        // capture the value passed to setTarget and return it
        when(jsonObject.setTarget(any())).thenAnswer(invocation -> invocation.getArgument(0));
        // when
        char[] result = factory.newInstance(char[].class, jsonObject, resolver);
        // then
        assertNotNull(result);
        assertEquals(0, result.length);
        verify(jsonObject).setTarget(new char[0]);
    }

    @Test
    void newInstance_singleString_returnsCharArray() {
        // given
        String source = "hello";
        Object[] items = new Object[] { source };
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.setTarget(any())).thenAnswer(invocation -> invocation.getArgument(0));
        // when
        char[] result = factory.newInstance(char[].class, jsonObject, resolver);
        // then
        assertArrayEquals(source.toCharArray(), result);
        verify(jsonObject).setTarget(source.toCharArray());
    }

    @Test
    void newInstance_multipleItems_throwsJsonIoException() {
        // given
        Object[] items = new Object[] { "a", "b" };
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.getLine()).thenReturn(42);
        when(jsonObject.getCol()).thenReturn(7);
        // when / then
        JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(char[].class, jsonObject, resolver));
        String expectedMessagePart = "char[] should only have one String in the [], found 2, line 42, col 7";
        assertTrue(ex.getMessage().contains(expectedMessagePart));
        verify(jsonObject, never()).setTarget(any());
    }

    @Test
    void newInstance_singleNonStringItem_throwsClassCastException() {
        // given: items array contains an Integer, which cannot be cast to String
        Object[] items = new Object[] { Integer.valueOf(123) };
        when(jsonObject.getItems()).thenReturn(items);
        // when / then
        assertThrows(ClassCastException.class, () -> factory.newInstance(char[].class, jsonObject, resolver));
        // setTarget must never be invoked because the exception occurs before it
        verify(jsonObject, never()).setTarget(any());
    }

    @Test
    void newInstance_singleNullItem_throwsNullPointerException() {
        // given: items array contains a single null element
        Object[] items = new Object[] { null };
        when(jsonObject.getItems()).thenReturn(items);
        // when / then
        assertThrows(NullPointerException.class, () -> factory.newInstance(char[].class, jsonObject, resolver));
        verify(jsonObject, never()).setTarget(any());
    }

    @ParameterizedTest(name = "{index}: source=\"{0}\"")
    @MethodSource("provideSingleStringScenarios")
    void newInstance_singleStringVariants(String source, char[] expected) {
        // given
        Object[] items = new Object[] { source };
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.setTarget(any())).thenAnswer(invocation -> invocation.getArgument(0));
        // when
        char[] result = factory.newInstance(char[].class, jsonObject, resolver);
        // then
        assertArrayEquals(expected, result);
        verify(jsonObject).setTarget(expected);
    }

    @Test
    void newInstance_nonNullResolver_isIgnored() {
        // given: a non‑null resolver mock (different from the @Mock field)
        Resolver otherResolver = mock(Resolver.class);
        String source = "resolver";
        Object[] items = new Object[] { source };
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.setTarget(any())).thenAnswer(invocation -> invocation.getArgument(0));
        // when
        char[] result = factory.newInstance(char[].class, jsonObject, otherResolver);
        // then
        assertArrayEquals(source.toCharArray(), result);
        verify(jsonObject).setTarget(source.toCharArray());
        // No interaction with the resolver is expected
        verifyNoInteractions(otherResolver);
    }

    @Test
    void newInstance_differentClassParameter_isIgnored() {
        // given: class parameter is String.class (method does not use it)
        String source = "ignoreClass";
        Object[] items = new Object[] { source };
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.setTarget(any())).thenAnswer(invocation -> invocation.getArgument(0));
        // when
        char[] result = factory.newInstance(String.class, jsonObject, resolver);
        // then
        assertArrayEquals(source.toCharArray(), result);
        verify(jsonObject).setTarget(source.toCharArray());
    }

    @Test
    void newInstance_nullJsonObject_throwsNullPointerException() {
        // when / then: passing null for JsonObject leads to NPE when getItems() is invoked
        assertThrows(NullPointerException.class, () -> factory.newInstance(char[].class, null, resolver));
    }
}