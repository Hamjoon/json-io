package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Locale;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_failOnUnknownType_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required)
        builder = null;
    }

    @Test
    void failOnUnknownType_true_isReflectedInBuiltOptions() {
        // given
        boolean expected = true;
        // when
        ReadOptionsBuilder returned = builder.failOnUnknownType(expected);
        ReadOptions readOptions = returned.build();
        // then
        assertSame(builder, returned, "failOnUnknownType should return the same builder instance for chaining");
        assertTrue(readOptions.isFailOnUnknownType(), "ReadOptions should report failOnUnknownType as true after setting it to true");
    }

    @Test
    void failOnUnknownType_false_isReflectedInBuiltOptions() {
        // given
        boolean expected = false;
        // when
        ReadOptionsBuilder returned = builder.failOnUnknownType(expected);
        ReadOptions readOptions = returned.build();
        // then
        assertSame(builder, returned, "failOnUnknownType should return the same builder instance for chaining");
        assertFalse(readOptions.isFailOnUnknownType(), "ReadOptions should report failOnUnknownType as false after setting it to false");
    }

    @Test
    void default_failOnUnknownType_isTrue() {
        // when
        ReadOptions readOptions = builder.build();
        // then
        assertTrue(readOptions.isFailOnUnknownType(), "A newly created ReadOptionsBuilder should have failOnUnknownType defaulting to true");
    }

    @Test
    void chain_twoCalls_lastCallWins() {
        // when
        ReadOptionsBuilder firstReturn = builder.failOnUnknownType(true);
        ReadOptionsBuilder secondReturn = builder.failOnUnknownType(false);
        ReadOptions readOptions = builder.build();
        // then
        assertSame(builder, firstReturn, "First call should return the same builder instance");
        assertSame(builder, secondReturn, "Second call should also return the same builder instance");
        assertFalse(readOptions.isFailOnUnknownType(), "After chaining true then false, the final flag should be false");
    }

    @Test
    void repeat_sameValue_isIdempotent() {
        // when
        ReadOptionsBuilder r1 = builder.failOnUnknownType(true);
        ReadOptionsBuilder r2 = builder.failOnUnknownType(true);
        ReadOptions readOptions = builder.build();
        // then
        assertSame(builder, r1, "First invocation should return the original builder");
        assertSame(builder, r2, "Second invocation should also return the original builder");
        assertTrue(readOptions.isFailOnUnknownType(), "Flag should remain true after setting true twice");
    }

    @Test
    void otherOptionsUnaffected_byFailOnUnknownType() {
        // configure some unrelated options first
        builder.setLocale(Locale.US).maxDepth(500);
        // now change the unknown‑type flag
        builder.failOnUnknownType(false);
        ReadOptions readOptions = builder.build();
        // verify the flag
        assertFalse(readOptions.isFailOnUnknownType(), "failOnUnknownType should be false after explicit configuration");
        // verify that maxDepth stayed as we set it
        assertEquals(500, readOptions.getMaxDepth(), "maxDepth should remain unchanged after configuring failOnUnknownType");
    }

    @Test
    void toggleSequence_falseThenTrue() {
        // first set to false
        builder.failOnUnknownType(false);
        // then flip to true
        builder.failOnUnknownType(true);
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isFailOnUnknownType(), "After toggling from false to true, the flag should be true");
    }

    @Test
    void failOnUnknownType_whenOptionsIsNull_throwsNullPointerException() throws Exception {
        // Use reflection to nullify the private final 'options' field
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        // now builder.options == null
        optionsField.set(builder, null);
        // The method should attempt to dereference the null field and throw NPE
        assertThrows(NullPointerException.class, () -> builder.failOnUnknownType(true), "Calling failOnUnknownType when internal options is null should throw NullPointerException");
    }
}
