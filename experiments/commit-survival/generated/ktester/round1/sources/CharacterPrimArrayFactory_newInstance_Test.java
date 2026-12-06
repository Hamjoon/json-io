package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CharacterPrimArrayFactory_newInstance_Test {

    /**
     * Instance of the class under test.
     */
    private CharacterPrimArrayFactory factory;

    /**
     * Mocked dependencies.
     */
    @Mock
    private JsonObject jsonObject;

    @Mock
    private Resolver // not used by the method but required by the signature
    resolver;

    /**
     * Holds the value passed to JsonObject#setTarget so that #getTarget can return it.
     */
    private final Object[] targetHolder = new Object[1];

    @BeforeEach
    void setupBeforeEach() {
        factory = new CharacterPrimArrayFactory();
        // Lenient stubbing – some tests never call setTarget/getTarget because they
        // throw an exception earlier. Using lenient() avoids UnnecessaryStubbingException.
        lenient().doAnswer(invocation -> {
            targetHolder[0] = invocation.getArgument(0);
            return null;
        }).when(jsonObject).setTarget(any());
        lenient().when(jsonObject.getTarget()).thenAnswer(invocation -> targetHolder[0]);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the holder for the next test.
        targetHolder[0] = null;
        // Clear interactions on the mock for a clean state.
        clearInvocations(jsonObject, resolver);
    }

    @Test
    void newInstance_whenJsonArrayIsNull_returnsNullAndSetsTargetToNull() {
        // given
        when(jsonObject.getJsonArray()).thenReturn(null);
        // when
        char[] result = factory.newInstance(char[].class, jsonObject, resolver);
        // then
        assertNull(result, "Result should be null when JsonObject contains no array");
        verify(jsonObject).setTarget(null);
        assertNull(targetHolder[0], "Target stored in JsonObject should be null");
    }

    @Test
    void newInstance_whenJsonArrayIsEmpty_returnsEmptyCharArray() {
        // given
        when(jsonObject.getJsonArray()).thenReturn(new Object[0]);
        // when
        char[] result = factory.newInstance(char[].class, jsonObject, resolver);
        // then
        assertNotNull(result, "Result should not be null for empty array");
        assertEquals(0, result.length, "Resulting char array should be empty");
        verify(jsonObject).setTarget(result);
        assertSame(result, targetHolder[0], "Stored target should be the same empty array");
    }

    @Test
    void newInstance_whenJsonArrayHasSingleString_returnsCharArrayFromString() {
        // given
        String source = "hello";
        when(jsonObject.getJsonArray()).thenReturn(new Object[] { source });
        // when
        char[] result = factory.newInstance(char[].class, jsonObject, resolver);
        // then
        assertArrayEquals(source.toCharArray(), result, "Char array should match characters of the source string");
        verify(jsonObject).setTarget(result);
        assertSame(result, targetHolder[0], "Stored target should be the same char array");
    }

    @Test
    void newInstance_whenJsonArrayHasMultipleElements_throwsJsonIoException() {
        // given
        when(jsonObject.getJsonArray()).thenReturn(new Object[] { "a", "b" });
        when(jsonObject.getLine()).thenReturn(10);
        when(jsonObject.getCol()).thenReturn(20);
        // when / then
        JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(char[].class, jsonObject, resolver), "Expected JsonIoException for more than one element in the array");
        assertTrue(ex.getMessage().contains("char[] should only have one String"), "Exception message should explain the problem");
        assertTrue(ex.getMessage().contains("found 2"), "Exception message should contain the actual element count");
        assertTrue(ex.getMessage().contains("line 10"), "Exception message should contain line information");
        assertTrue(ex.getMessage().contains("col 20"), "Exception message should contain column information");
    }

    @Test
    void newInstance_whenJsonArrayHasSingleNullElement_throwsNullPointerException() {
        // given: a JSON array containing a single null element
        when(jsonObject.getJsonArray()).thenReturn(new Object[] { null });
        // when / then
        NullPointerException npe = assertThrows(NullPointerException.class, () -> factory.newInstance(char[].class, jsonObject, resolver), "Expected NullPointerException when the sole array element is null");
        // The exact message is not defined by the implementation, but we verify the type.
        assertNotNull(npe.getMessage(), "NPE should have a message (may be null depending on JVM)");
    }

    @Test
    void newInstance_whenJsonArrayHasSingleNonStringElement_throwsClassCastException() {
        // given: a JSON array containing a non‑String element (e.g., Integer)
        when(jsonObject.getJsonArray()).thenReturn(new Object[] { 123 });
        // when / then
        ClassCastException cce = assertThrows(ClassCastException.class, () -> factory.newInstance(char[].class, jsonObject, resolver), "Expected ClassCastException when the sole array element is not a String");
        // Verify that the exception message mentions the attempted cast
        assertTrue(cce.getMessage().contains("java.lang.String"), "Exception message should reference String casting");
    }
}
