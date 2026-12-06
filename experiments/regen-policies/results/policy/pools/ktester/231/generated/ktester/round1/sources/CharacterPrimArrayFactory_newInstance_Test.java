package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CharacterPrimArrayFactory_newInstance_Test {

    private CharacterPrimArrayFactory factory;

    @Mock
    private JsonObject mockJsonObject;

    @Mock
    private Resolver // not used by the method but required for signature
    mockResolver;

    @BeforeEach
    void setupBeforeEach() {
        factory = new CharacterPrimArrayFactory();
        // Reset mock interactions before each test
        clearInvocations(mockJsonObject, mockResolver);
    }

    @Test
    void newInstance_NullItems_ReturnsNull() {
        // given
        when(mockJsonObject.getItems()).thenReturn(null);
        when(mockJsonObject.setTarget(null)).thenReturn(null);
        // when
        char[] result = factory.newInstance(char[].class, mockJsonObject, mockResolver);
        // then
        assertNull(result);
        verify(mockJsonObject).setTarget(null);
    }

    @Test
    void newInstance_EmptyItems_ReturnsEmptyArray() {
        // given
        when(mockJsonObject.getItems()).thenReturn(new Object[0]);
        when(mockJsonObject.setTarget(any())).thenAnswer(invocation -> invocation.getArgument(0));
        // when
        char[] result = factory.newInstance(char[].class, mockJsonObject, mockResolver);
        // then
        assertNotNull(result);
        assertEquals(0, result.length);
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockJsonObject).setTarget(captor.capture());
        assertArrayEquals(new char[0], captor.getValue());
    }

    @Test
    void newInstance_SingleString_ReturnsCharArray() {
        // given
        String source = "hello";
        when(mockJsonObject.getItems()).thenReturn(new Object[] { source });
        when(mockJsonObject.setTarget(any())).thenAnswer(invocation -> invocation.getArgument(0));
        // when
        char[] result = factory.newInstance(char[].class, mockJsonObject, mockResolver);
        // then
        assertArrayEquals(source.toCharArray(), result);
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockJsonObject).setTarget(captor.capture());
        assertArrayEquals(source.toCharArray(), captor.getValue());
    }

    @Test
    void newInstance_MultipleItems_ThrowsJsonIoException() {
        // given
        when(mockJsonObject.getItems()).thenReturn(new Object[] { "a", "b" });
        when(mockJsonObject.getLine()).thenReturn(10);
        when(mockJsonObject.getCol()).thenReturn(20);
        // when / then
        JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(char[].class, mockJsonObject, mockResolver));
        String msg = ex.getMessage();
        assertTrue(msg.contains("char[] should only have one String"));
        assertTrue(msg.contains("found 2"));
        assertTrue(msg.contains("line 10"));
        assertTrue(msg.contains("col 20"));
    }

    @Test
    void newInstance_SingleEmptyString_ReturnsEmptyArray() {
        // given
        String empty = "";
        when(mockJsonObject.getItems()).thenReturn(new Object[] { empty });
        when(mockJsonObject.setTarget(any())).thenAnswer(invocation -> invocation.getArgument(0));
        // when
        char[] result = factory.newInstance(char[].class, mockJsonObject, mockResolver);
        // then
        assertNotNull(result);
        assertEquals(0, result.length);
        verify(mockJsonObject).setTarget(result);
        assertArrayEquals(empty.toCharArray(), result);
    }

    @Test
    void newInstance_SingleNullStringItem_ThrowsNullPointerException() {
        // given: items array contains a single null element
        when(mockJsonObject.getItems()).thenReturn(new Object[] { null });
        // when / then
        assertThrows(NullPointerException.class, () -> factory.newInstance(char[].class, mockJsonObject, mockResolver));
        // No need to verify setTarget – the method never reaches that line
    }

    @Test
    void newInstance_SingleNonStringItem_ThrowsClassCastException() {
        // given: the sole item is an Integer, causing the cast to String to fail
        when(mockJsonObject.getItems()).thenReturn(new Object[] { 123 });
        // when / then
        assertThrows(ClassCastException.class, () -> factory.newInstance(char[].class, mockJsonObject, mockResolver));
    }

    @Test
    void newInstance_SingleUnicodeString_ReturnsCorrectCharArray() {
        // given
        // each visual character is a surrogate pair
        String unicode = "𝔘𝔫𝔦𝔠𝔬𝔡𝔢";
        when(mockJsonObject.getItems()).thenReturn(new Object[] { unicode });
        when(mockJsonObject.setTarget(any())).thenAnswer(invocation -> invocation.getArgument(0));
        // when
        char[] result = factory.newInstance(char[].class, mockJsonObject, mockResolver);
        // then
        // toCharArray returns the UTF‑16 code units; we compare directly to that result
        assertArrayEquals(unicode.toCharArray(), result);
        verify(mockJsonObject).setTarget(result);
    }

    @Test
    void newInstance_ResolverIgnored_VerifyNoInteraction() {
        // given
        String source = "ResolverTest";
        when(mockJsonObject.getItems()).thenReturn(new Object[] { source });
        when(mockJsonObject.setTarget(any())).thenAnswer(invocation -> invocation.getArgument(0));
        // when
        char[] result = factory.newInstance(char[].class, mockJsonObject, mockResolver);
        // then
        assertArrayEquals(source.toCharArray(), result);
        // Resolver should not be consulted at all
        verifyNoInteractions(mockResolver);
    }

    @Test
    void newInstance_NullJsonObject_ThrowsNullPointerException() {
        // given a null JsonObject reference
        JsonObject nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> factory.newInstance(char[].class, nullObj, mockResolver));
    }
}