package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ByteArrayWriter_hasPrimitiveForm_Test {

    private ByteArrayWriter writer;

    @Mock
    private WriterContext // a mock – its state is irrelevant for this test
    mockContext;

    @BeforeEach
    void setupBeforeEach() {
        writer = new ByteArrayWriter();
    }

    @AfterEach
    void teardownAfterEach() {
        writer = null;
    }

    /**
     * Supplies the different {@link WriterContext} instances described in the JSON test cases:
     * <ol>
     *   <li>Freshly created default context</li>
     *   <li>{@code null} context</li>
     *   <li>Custom context built with non‑default settings</li>
     * </ol>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideContexts() {
        // 1. Default (mocked) WriterContext
        WriterContext defaultContext = Mockito.mock(WriterContext.class);
        // 2. Null context
        WriterContext nullContext = null;
        // 3. Custom (mocked) WriterContext – could be configured differently if needed
        WriterContext customContext = Mockito.mock(WriterContext.class);
        return Stream.of(Arguments.of(defaultContext), Arguments.of(nullContext), Arguments.of(customContext));
    }

    @Test
    void hasPrimitiveFormReturnsTrueWhenContextIsNull() {
        assertTrue(writer.hasPrimitiveForm(null), "hasPrimitiveForm should return true when the context is null");
    }

    @Test
    void hasPrimitiveFormReturnsTrueForAnyContext() {
        assertTrue(writer.hasPrimitiveForm(mockContext), "hasPrimitiveForm should return true for any WriterContext instance");
    }

    /**
     * Parameterized test that verifies {@code hasPrimitiveForm} returns {@code true}
     * for every kind of {@link WriterContext} supplied.
     *
     * @param context the context to pass to the method under test (may be {@code null})
     */
    @ParameterizedTest(name = "hasPrimitiveForm returns true for context: {0}")
    @MethodSource("provideContexts")
    void testHasPrimitiveForm(WriterContext context) {
        // The method should always return true, regardless of the context value.
        assertTrue(writer.hasPrimitiveForm(context), () -> "hasPrimitiveForm should return true for context: " + context);
    }
}
