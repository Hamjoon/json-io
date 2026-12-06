package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Objects;
import java.util.stream.Stream;
import com.cedarsoftware.util.FastReader;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class JsonParser_error_2_Test {

    /**
     * Mocked dependencies required by {@link JsonParser}.
     */
    @Mock
    private FastReader mockReader;

    @Mock
    private Resolver mockResolver;

    /**
     * Spy of the class under test – allows stubbing {@code getMessage}.
     */
    private JsonParser parserSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real JsonParser instance using the mocked constructor arguments.
        JsonParser realParser = new JsonParser(mockReader, mockResolver);
        // Spy the instance so we can control the behaviour of getMessage(String).
        parserSpy = Mockito.spy(realParser);
        // Default stub – will be overridden in each parameterized test case.
        doReturn("formatted error message").when(parserSpy).getMessage(anyString());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks/spies to avoid cross‑test interference.
        clearInvocations(mockReader, mockResolver);
        parserSpy = null;
    }

    /**
     * Supplies arguments for {@link #error_ShouldThrowJsonIoException_WithFormattedMessageAndCause}.
     */
    private static Stream<Arguments> errorExceptionHandlingProvider() {
        return Stream.of(// regular message, non‑null cause
        Arguments.of("Invalid JSON format", new IllegalArgumentException("Bad argument"), "Invalid JSON format"), // null message, non‑null cause
        Arguments.of(null, new RuntimeException("runtime"), "null message"), // regular message, null cause
        Arguments.of("Missing field", null, "Missing field"));
    }

    /**
     * Verifies that {@code error(String, Exception)} throws a {@link JsonIoException}
     * whose message is the result of {@code getMessage(String)} and whose cause is
     * the supplied exception.
     */
//     @Test
//     void error_ShouldThrowJsonIoException_WithFormattedMessageAndCause() {
//         // Stub getMessage to return the expected formattedMessage for this test case.
//         if (msg == null) {
//             doReturn(formattedMessage).when(parserSpy).getMessage(isNull());
//         } else {
//             doReturn(formattedMessage).when(parserSpy).getMessage(eq(msg));
//         }
//         // Act & Assert
//         JsonIoException thrown = assertThrows(JsonIoException.class, () -> parserSpy.error(msg, cause));
//         assertEquals(formattedMessage, thrown.getMessage(), "Exception message must be the value returned by getMessage");
//         assertSame(cause, thrown.getCause(), "The cause of the JsonIoException should be the supplied exception");
//     }

    /**
     * When {@code getMessage(null)} throws {@link NullPointerException},
     * {@code error} must not wrap it – the NPE should propagate.
     */
    @Test
    void error_WhenGetMessageThrowsNullPointerException_Propagates() {
        // Create a subclass that forces a NPE for a null message.
        JsonParser parser = new JsonParser(mockReader, mockResolver) {

            @Override
            String getMessage(String msg) {
                // throws NPE if msg == null
                Objects.requireNonNull(msg);
                return "unreachable";
            }
        };
        NullPointerException npe = assertThrows(NullPointerException.class, () -> parser.error(null, new IllegalStateException("state")));
        // The exception message is implementation‑dependent; we only verify the type.
        assertNull(npe.getCause(), "The propagated NPE should have no cause");
    }

    /**
     * When {@code getMessage} throws a custom {@link RuntimeException},
     * that exception must propagate directly.
     */
    @Test
    void error_WhenGetMessageThrowsRuntimeException_Propagates() {
        // Subclass that throws a RuntimeException when the message equals "trigger".
        JsonParser parser = new JsonParser(mockReader, mockResolver) {

            @Override
            String getMessage(String msg) {
                if ("trigger".equals(msg)) {
                    throw new RuntimeException("forced failure");
                }
                return "ok";
            }
        };
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> parser.error("trigger", new Exception("cause")));
        assertEquals("forced failure", thrown.getMessage(), "The RuntimeException message must be the one thrown from getMessage");
    }
}