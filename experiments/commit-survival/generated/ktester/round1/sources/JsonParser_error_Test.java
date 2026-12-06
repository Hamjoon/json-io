package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
/* Additional imports required for the test */
import java.io.IOException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import com.cedarsoftware.util.FastReader;

@ExtendWith(MockitoExtension.class)
class JsonParser_error_Test {

    /**
     * Mocks used for constructing the {@link JsonParser} instance.
     */
    @Mock
    private FastReader mockReader;

    @Mock
    private Resolver mockResolver;

    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferences;

    /**
     * The parser under test – a Mockito spy so we can stub {@code getMessage}.
     */
    private JsonParser parserSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Stub the Resolver to return the mocked ReadOptions and ReferenceTracker.
        when(mockResolver.getReadOptions()).thenReturn(mockReadOptions);
        when(mockResolver.getReferences()).thenReturn(mockReferences);
        // Create a real JsonParser instance and then spy it.
        JsonParser realParser = new JsonParser(mockReader, mockResolver);
        parserSpy = spy(realParser);
        /*
         * Stub getMessage(String) to simply prefix the provided message.
         *
         * • any() matches both non‑null and null arguments (anyString() would reject null).
         * • lenient() prevents Mockito from flagging this stub as “unnecessary” in tests
         *   that replace it with a different behavior.
         */
        lenient().doAnswer(invocation -> {
            String msg = invocation.getArgument(0, String.class);
            return "formatted:" + msg;
        }).when(parserSpy).getMessage(Mockito.any());
    }

    /**
     * Provides a stream of arguments:
     * <ul>
     *   <li>raw message supplied to {@code error}</li>
     *   <li>expected exception message (produced by the stubbed getMessage)</li>
     *   <li>description for readability (used only in test name)</li>
     * </ul>
     */
    private static Stream<Arguments> normalMessageProvider() {
        return Stream.of(Arguments.of("Invalid JSON format", "formatted:Invalid JSON format", "typical non‑empty message"), Arguments.of("", "formatted:", "empty string"), Arguments.of(null, "formatted:null", "null argument"), Arguments.of("   ", "formatted:   ", "whitespace only"), Arguments.of("\n\t", "formatted:\n\t", "control characters"), Arguments.of("😀🚀", "formatted:😀🚀", "unicode emoji"), Arguments.of("%s placeholder", "formatted:%s placeholder", "format‑like placeholder"), Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "formatted:aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "very long string (200 chars)"));
    }

    @Test
    void error_ShouldThrowJsonIoException_WithFormattedMessage() {
        // GIVEN
        String rawMessage = "something went wrong";
        // WHEN
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> parserSpy.error(rawMessage));
        // THEN
        assertEquals("formatted:" + rawMessage, thrown.getMessage(), "The exception message should be the result of getMessage(String)");
    }

    @Test
    void error_WithNullMessage_ShouldThrowJsonIoException_WithFormattedMessage() {
        // GIVEN
        String rawMessage = null;
        // WHEN
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> parserSpy.error(rawMessage));
        // THEN
        // getMessage(null) is stubbed to return "formatted:null"
        assertEquals("formatted:null", thrown.getMessage(), "The exception message should reflect a null input message");
    }

    @Test
    void error_WhenGetMessageReturnsNull_ShouldThrowJsonIoException_WithNullMessage() {
        // Arrange: override the spy's getMessage to return null for any input.
        doReturn(null).when(parserSpy).getMessage(Mockito.any());
        // WHEN
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> parserSpy.error("any message"));
        // THEN
        assertNull(thrown.getMessage(), "If getMessage returns null, the JsonIoException should have a null message");
    }
}
