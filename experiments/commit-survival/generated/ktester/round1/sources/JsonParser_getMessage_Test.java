package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
// only if needed by other classes
import com.cedarsoftware.io.reflect.Injector;
import java.io.IOException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import com.cedarsoftware.util.FastReader;

@ExtendWith(MockitoExtension.class)
class JsonParser_getMessage_Test {

    /**
     * Mocked FastReader that supplies line/col/snippet information.
     */
    @Mock
    private FastReader mockReader;

    /**
     * Mocked Resolver – its methods are not used by {@code getMessage} but are required
     *  for the {@link JsonParser} constructor.
     */
    @Mock
    private Resolver mockResolver;

    /**
     * Instance under test.
     */
    private JsonParser parser;

    @BeforeEach
    void setupBeforeEach() {
        // Stub resolver to return non‑null objects for its getters; the values are irrelevant.
        ReadOptions dummyReadOptions = mock(ReadOptions.class);
        ReferenceTracker dummyReferences = mock(ReferenceTracker.class);
        when(mockResolver.getReadOptions()).thenReturn(dummyReadOptions);
        when(mockResolver.getReferences()).thenReturn(dummyReferences);
        // The parser is created with the mocked FastReader and Resolver.
        parser = new JsonParser(mockReader, mockResolver);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockReader, mockResolver);
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// Standard message
        Arguments.of("Standard message", 10, 5, "Snippet: {\"key\":\"value\"}", "Standard message\nline: 10, col: 5\nSnippet: {\"key\":\"value\"}"), // Empty message
        Arguments.of("", 1, 1, "EmptySnippet", "\nline: 1, col: 1\nEmptySnippet"), // Null message (Java concatenates "null")
        Arguments.of(null, 0, 0, "null", "null\nline: 0, col: 0\nnull"), // Message containing an internal newline
        Arguments.of("Message with\nnew line", 42, 7, "SnippetWith\nMultipleLines", "Message with\nnew line\nline: 42, col: 7\nSnippetWith\nMultipleLines"), // Edge case with maximum int values
        Arguments.of("Large numbers test", Integer.MAX_VALUE, Integer.MAX_VALUE, "HugeSnippet", "Large numbers test\nline: 2147483647, col: 2147483647\nHugeSnippet"));
    }

    private static Stream<Arguments> additionalEdgeCasesProvider() {
        return Stream.of(// Message consisting only of spaces
        Arguments.of("   ", 2, 3, "{}", "   \nline: 2, col: 3\n{}"), // Message with escaped quotes and backslashes
        Arguments.of("\"Quoted\" and \\backslash\\", 5, 10, "\"key\":\"value\"", "\"Quoted\" and \\backslash\\\nline: 5, col: 10\n\"key\":\"value\""), // Empty message with an empty snippet
        Arguments.of("", 1, 1, "", "\nline: 1, col: 1\n"), // Unicode snowman character in both message and snippet
        Arguments.of("Unicode \u2603 Snowman", 7, 8, "\u2603", "Unicode \u2603 Snowman\nline: 7, col: 8\n\u2603"), // Very long message (50 characters)
        Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", 3, 4, "Snippet", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\nline: 3, col: 4\nSnippet"));
    }

    @Test
    void getMessage_returnsFormattedString() {
        // GIVEN
        String baseMessage = "Unexpected token";
        int line = 12;
        int col = 34;
        String snippet = " \"name\": \"John\" }";
        when(mockReader.getLine()).thenReturn(line);
        when(mockReader.getCol()).thenReturn(col);
        when(mockReader.getLastSnippet()).thenReturn(snippet);
        // WHEN
        String result = parser.getMessage(baseMessage);
        // THEN
        String expected = baseMessage + "\nline: " + line + ", col: " + col + "\n" + snippet;
        assertEquals(expected, result);
    }

    @Test
    void getMessage_handlesNullMessage() {
        // GIVEN
        // simulate a null argument
        String baseMessage = null;
        when(mockReader.getLine()).thenReturn(1);
        when(mockReader.getCol()).thenReturn(1);
        when(mockReader.getLastSnippet()).thenReturn("snippet");
        // WHEN
        String result = parser.getMessage(baseMessage);
        // THEN
        // String concatenation with null yields the literal "null"
        String expected = "null" + "\nline: 1" + ", col: 1" + "\n" + "snippet";
        assertEquals(expected, result);
    }

    @Test
    void getMessage_handlesEmptyMessage() {
        // GIVEN
        String baseMessage = "";
        when(mockReader.getLine()).thenReturn(0);
        when(mockReader.getCol()).thenReturn(0);
        when(mockReader.getLastSnippet()).thenReturn("");
        // WHEN
        String result = parser.getMessage(baseMessage);
        // THEN
        String expected = "" + "\nline: 0" + ", col: 0" + "\n" + "";
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  BASIC FUNCTIONALITY GROUP
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[basic] {index}: msg=''{0}''")
    @MethodSource("basicFunctionalityProvider")
    void getMessage_basicFunctionality(String msg, int line, int col, String snippet, String expected) {
        // GIVEN – stub the FastReader according to the current argument set
        when(mockReader.getLine()).thenReturn(line);
        when(mockReader.getCol()).thenReturn(col);
        when(mockReader.getLastSnippet()).thenReturn(snippet);
        // WHEN
        String result = parser.getMessage(msg);
        // THEN
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  ADDITIONAL EDGE CASES GROUP
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[edge] {index}: msg=''{0}''")
    @MethodSource("additionalEdgeCasesProvider")
    void getMessage_additionalEdgeCases(String msg, int line, int col, String snippet, String expected) {
        when(mockReader.getLine()).thenReturn(line);
        when(mockReader.getCol()).thenReturn(col);
        when(mockReader.getLastSnippet()).thenReturn(snippet);
        String result = parser.getMessage(msg);
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  EXCEPTION SCENARIOS GROUP
     * ------------------------------------------------------------- */
    @Test
    void getMessage_nullFastReader_throwsNullPointerException() {
        // GIVEN – a parser constructed with a null FastReader
        JsonParser parserWithNullReader = new JsonParser(null, mockResolver);
        // WHEN / THEN – invoking getMessage should result in NPE because
        // the method dereferences the 'input' field.
        assertThrows(NullPointerException.class, () -> parserWithNullReader.getMessage("any message"));
    }

    @Test
    void getMessage_fastReaderThrowsIllegalStateException_propagates() {
        // GIVEN – mockReader throws IllegalStateException on getLine()
        when(mockReader.getLine()).thenThrow(new IllegalStateException("bad state"));
        when(mockReader.getCol()).thenReturn(1);
        when(mockReader.getLastSnippet()).thenReturn("snippet");
        // WHEN / THEN – the exception should propagate unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> parser.getMessage("test"));
        assertEquals("bad state", ex.getMessage());
    }

    @Test
    void getMessage_fastReaderThrowsRuntimeException_propagates() {
        // GIVEN – mockReader throws RuntimeException on getLastSnippet()
        when(mockReader.getLine()).thenReturn(1);
        when(mockReader.getCol()).thenReturn(1);
        when(mockReader.getLastSnippet()).thenThrow(new RuntimeException("runtime failure"));
        // WHEN / THEN – the exception should propagate unchanged
        RuntimeException ex = assertThrows(RuntimeException.class, () -> parser.getMessage("test"));
        assertEquals("runtime failure", ex.getMessage());
    }
}