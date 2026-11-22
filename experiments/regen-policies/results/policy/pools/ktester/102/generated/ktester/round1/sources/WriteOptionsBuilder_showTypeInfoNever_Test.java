package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.jupiter.params.provider.Arguments;

class WriteOptionsBuilder_showTypeInfoNever_Test {

    /**
     * Holds the builder instance that the parameterised actions should operate on.
     */
    private static final ThreadLocal<WriteOptionsBuilder> BUILDER_HOLDER = new ThreadLocal<>();

    /**
     * Supplies sequences of ShowType‑changing builder calls together with the expected
     * final state. Each {@code Runnable} captures a call on the same builder instance.
     */
    static Stream<Arguments> showTypeSequenceProvider() {
        // The raw data – each row describes the expected final flags.
        // The first column (a placeholder list) will be replaced with real actions.
        return Stream.of(// default (no call) -> MINIMAL
        Arguments.of(List.of(), false, false, true), // showTypeInfoAlways() -> ALWAYS
        Arguments.of(List.of((Runnable) () -> {
        }), false, true, false), // showTypeInfoAlways() then showTypeInfoNever() -> NEVER
        Arguments.of(List.of((Runnable) () -> {
        }), true, false, false), // showTypeInfoNever() -> NEVER (no prior calls)
        Arguments.of(List.of((Runnable) () -> {
        }), true, false, false)).map(arg -> {
            @SuppressWarnings("unchecked")
            List<Runnable> placeholder = (List<Runnable>) arg.get()[0];
            boolean expectNever = (boolean) arg.get()[1];
            boolean expectAlways = (boolean) arg.get()[2];
            boolean expectMinimal = (boolean) arg.get()[3];
            List<Runnable> actions = new ArrayList<>();
            // Build the appropriate sequence of calls that will lead to the expected final state.
            // The actions operate on the builder stored in BUILDER_HOLDER by the test method.
            if (!expectNever && !expectAlways && expectMinimal) {
                // default – no actions needed
            } else if (!expectNever && expectAlways) {
                actions.add(() -> BUILDER_HOLDER.get().showTypeInfoAlways());
            } else if (expectNever && !expectAlways) {
                // For the cases that expect NEVER we need to ensure that a call to
                // showTypeInfoNever() is performed. If the test also expects that an
                // earlier ALWAYS call was overridden, we add it first.
                if (!expectMinimal) {
                    // The case where ALWAYS is called first, then overridden by NEVER
                    actions.add(() -> BUILDER_HOLDER.get().showTypeInfoAlways());
                }
                actions.add(() -> BUILDER_HOLDER.get().showTypeInfoNever());
            }
            // Return the real actions together with the expected flags.
            return Arguments.of(actions, expectNever, expectAlways, expectMinimal);
        });
    }

    /**
     * Verify that a newly created {@link WriteOptionsBuilder} has the default
     * {@code ShowType} of {@code MINIMAL}.
     */
    @Test
    void defaultShowTypeIsMinimal() {
        WriteOptions options = new WriteOptionsBuilder().build();
        assertTrue(options.isMinimalShowingType(), "Default WriteOptions should show type minimally");
        assertFalse(options.isNeverShowingType(), "Default WriteOptions should not be set to never show type");
        assertFalse(options.isAlwaysShowingType(), "Default WriteOptions should not be set to always show type");
    }

    /**
     * Verify that {@code showTypeInfoNever()} changes the {@code ShowType}
     * to {@code NEVER} while leaving other options untouched.
     */
    @Test
    void showTypeInfoNeverSetsNeverShowingType() {
        WriteOptions options = new WriteOptionsBuilder().showTypeInfoNever().build();
        assertTrue(options.isNeverShowingType(), "showTypeInfoNever() should configure WriteOptions to never show type");
        assertFalse(options.isAlwaysShowingType(), "showTypeInfoNever() must not set always‑show‑type");
        assertFalse(options.isMinimalShowingType(), "showTypeInfoNever() must not leave minimal‑show‑type active");
        assertFalse(options.isPrettyPrint(), "showTypeInfoNever() should not affect prettyPrint default (false)");
    }

    /**
     * Verify that calling {@code showTypeInfoNever()} after another
     * {@code showTypeInfo…} call overrides the previous setting.
     */
    @Test
    void showTypeInfoNeverOverridesPreviousSetting() {
        WriteOptions options = new WriteOptionsBuilder().showTypeInfoAlways().showTypeInfoNever().build();
        assertTrue(options.isNeverShowingType(), "The last call to showTypeInfoNever() must win over earlier settings");
        assertFalse(options.isAlwaysShowingType(), "Previous ALWAYS setting must be cleared");
    }

    /**
     * The builder returns the same instance after calling {@code showTypeInfoNever()},
     * enabling fluent chaining.
     */
    @Test
    void showTypeInfoNeverReturnsSameBuilderInstance() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.showTypeInfoNever();
        assertSame(builder, returned, "showTypeInfoNever() must return the original builder");
    }

    /**
     * Verify that a later call to {@code showTypeInfoNever()} overrides a previous
     * {@code showTypeInfoMinimal()} call.
     */
    @Test
    void showTypeInfoNeverOverridesMinimal() {
        WriteOptions options = new WriteOptionsBuilder().showTypeInfoMinimal().showTypeInfoNever().build();
        assertTrue(options.isNeverShowingType(), "NEVER must win over a previous MINIMAL setting");
        assertFalse(options.isMinimalShowingType(), "Minimal flag must be cleared after NEVER");
    }

    /**
     * Idempotence – calling {@code showTypeInfoNever()} multiple times does not
     * change the state after the first call and always returns the same builder.
     */
    @Test
    void showTypeInfoNeverIsIdempotent() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder first = builder.showTypeInfoNever();
        WriteOptionsBuilder second = builder.showTypeInfoNever();
        assertSame(first, second, "Repeated calls must return the same builder instance");
        WriteOptions options = builder.build();
        assertTrue(options.isNeverShowingType(), "State must remain NEVER after repeated invocations");
    }

    /**
     * Chaining with another option (prettyPrint) – both settings must be present.
     */
    @Test
    void chainingShowTypeInfoNeverWithPrettyPrint() {
        WriteOptions options = new WriteOptionsBuilder().showTypeInfoNever().prettyPrint(true).build();
        assertTrue(options.isNeverShowingType(), "NEVER flag must be set");
        assertTrue(options.isPrettyPrint(), "prettyPrint flag set after chaining must be true");
    }

    /**
     * Chaining with another option (writeLongsAsStrings) – both settings must be present.
     */
    @Test
    void chainingShowTypeInfoNeverWithWriteLongsAsStrings() {
        WriteOptions options = new WriteOptionsBuilder().showTypeInfoNever().writeLongsAsStrings(true).build();
        assertTrue(options.isNeverShowingType(), "NEVER flag must be set");
        assertTrue(options.isWriteLongsAsStrings(), "writeLongsAsStrings flag must be true");
    }

    /**
     * Ensure that an unrelated flag (shortMetaKeys) set before {@code showTypeInfoNever()}
     * stays unchanged.
     */
    @Test
    void shortMetaKeysUnaffectedByShowTypeInfoNever() {
        WriteOptions options = new WriteOptionsBuilder().shortMetaKeys(true).showTypeInfoNever().build();
        assertTrue(options.isShortMetaKeys(), "shortMetaKeys must remain true after showTypeInfoNever()");
        assertTrue(options.isNeverShowingType(), "NEVER flag must be set");
    }

    /**
     * Custom options added before {@code showTypeInfoNever()} must survive the call.
     */
    @Test
    void customOptionPreservedAfterShowTypeInfoNever() {
        WriteOptions options = new WriteOptionsBuilder().addCustomOption("foo", 123).showTypeInfoNever().build();
        assertEquals(123, options.getCustomOption("foo"), "Custom option 'foo' must be retained after showTypeInfoNever()");
        assertTrue(options.isNeverShowingType(), "NEVER flag must be set");
    }

    /**
     * Accessor factories added before {@code showTypeInfoNever()} must not be cleared.
     * The test uses reflection to inspect the private {@code accessorFactories} map
     * inside the built {@link WriteOptions}.
     */
    @Test
    void accessorFactoryPreservedAfterShowTypeInfoNever() throws Exception {
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addAccessorFactory("myFactory", mockFactory).showTypeInfoNever();
        WriteOptions options = builder.build();
        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) factoriesField.get(options);
        assertNotNull(factories, "accessorFactories map must exist");
        assertTrue(factories.containsKey("myFactory"), "accessorFactories must still contain the entry added before showTypeInfoNever()");
        assertSame(mockFactory, factories.get("myFactory"), "The stored factory must be the same instance that was added");
    }

    /**
     * Parameterized test that verifies the final {@code ShowType} after a sequence of
     * ShowType‑changing calls. The data source encodes the expected final state.
     */
    @ParameterizedTest
    @MethodSource("showTypeSequenceProvider")
    void showTypeInfoSequenceProducesExpectedResult(List<Runnable> actions, boolean expectNever, boolean expectAlways, boolean expectMinimal) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Make the builder visible to the actions via the ThreadLocal.
        BUILDER_HOLDER.set(builder);
        try {
            actions.forEach(Runnable::run);
        } finally {
            BUILDER_HOLDER.remove();
        }
        WriteOptions options = builder.build();
        assertEquals(expectNever, options.isNeverShowingType(), "Unexpected isNeverShowingType after sequence");
        assertEquals(expectAlways, options.isAlwaysShowingType(), "Unexpected isAlwaysShowingType after sequence");
        assertEquals(expectMinimal, options.isMinimalShowingType(), "Unexpected isMinimalShowingType after sequence");
    }

    /**
     * Verify that after calling {@code showTypeInfoNever()} the built {@link WriteOptions}
     * reflects the NEVER flag and none of the other ShowType flags are true.
     */
    @Test
    void builtWriteOptionsReflectNeverSetting() {
        WriteOptions options = new WriteOptionsBuilder().showTypeInfoNever().build();
        assertAll("NEVER state", () -> assertTrue(options.isNeverShowingType()), () -> assertFalse(options.isAlwaysShowingType()), () -> assertFalse(options.isMinimalShowingType()));
    }

    /**
     * Verify that a previous ShowType setting is overridden by a later
     * {@code showTypeInfoNever()} call before {@code build()}.
     */
    @Test
    void laterShowTypeInfoNeverOverridesEarlierSettingInBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoAlways().showTypeInfoMinimal().showTypeInfoNever();
        WriteOptions options = builder.build();
        assertTrue(options.isNeverShowingType(), "Final built options must be NEVER");
        assertFalse(options.isAlwaysShowingType(), "ALWAYS must be cleared");
        assertFalse(options.isMinimalShowingType(), "MINIMAL must be cleared");
    }
}
