package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.io.JsonIoException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import com.cedarsoftware.util.convert.ConverterOptions;

@ExtendWith(MockitoExtension.class)
class MetaUtils_newInstance_Test {

    private Converter converter;

    /**
     * Simple POJO with a public no‑arg constructor.
     */
    public static class SimplePojo {

        public SimplePojo() {
        }
    }

    /**
     * POJO with a constructor that takes a String and a Throwable.
     */
    public static class MessageCausePojo {

        private final String message;

        private final Throwable cause;

        public MessageCausePojo(String message, Throwable cause) {
            this.message = message;
            this.cause = cause;
        }

        public String getMessage() {
            return message;
        }

        public Throwable getCause() {
            return cause;
        }
    }

    /**
     * Class with only a public no‑arg constructor – used for null‑argument handling.
     */
    public static class NoArgClass {

        public NoArgClass() {
        }
    }

    /**
     * Class with several constructors of different visibility and signatures.
     */
    public static class MultiCtor {

        public MultiCtor() {
            this.used = "no-arg";
        }

        public MultiCtor(String s) {
            this.used = "String:" + s;
        }

        protected MultiCtor(Integer i) {
            this.used = "Integer:" + i;
        }

        private MultiCtor(String s, Integer i) {
            this.used = "String,Integer:" + s + "," + i;
        }

        public String used;
    }

    /**
     * Constructor that throws when a null argument is supplied – used to test the non‑null fallback.
     */
    public static class CtorThrowsOnNull {

        private final Integer value;

        public CtorThrowsOnNull(Integer value) {
            if (value == null) {
                throw new IllegalArgumentException("null not allowed");
            }
            this.value = value;
        }

        public Integer getValue() {
            return value;
        }
    }

    /**
     * Class with only private constructors that cannot be made accessible (simulated by a SecurityManager).
     */
    public static class NoAccessibleCtor {

        private NoAccessibleCtor() {
        }
    }

    /**
     * Class with a single public no‑arg constructor – used to verify cache population on empty argument list.
     */
    public static class PublicNoArg {

        public PublicNoArg() {
        }
    }

    /**
     * Visibility test – public, protected and private constructors.
     */
    public static class VisibilityTest {

        public VisibilityTest(String s) {
            this.used = "String:" + s;
        }

        protected VisibilityTest(Integer i) {
            this.used = "Integer:" + i;
        }

        private VisibilityTest(Double d) {
            this.used = "Double:" + d;
        }

        public String used;
    }

    /**
     * Two public constructors with identical scores – tie‑breaker should pick the alphabetical one.
     */
    public static class AlphabeticalTieTest {

        public AlphabeticalTieTest(Integer i) {
            this.used = "Integer:" + i;
        }

        public AlphabeticalTieTest(String s) {
            this.used = "String:" + s;
        }

        public String used;
    }

    /**
     * Constructor with a primitive parameter – used to provoke failure when null is supplied.
     */
    public static class PrimitiveParamTest {

        public PrimitiveParamTest(int i) {
            this.i = i;
        }

        public int i;
    }

    /**
     * Abstract base class – cannot be instantiated directly.
     */
    public abstract static class AbstractBase {
    }

    /**
     * Class with only a private no‑arg constructor – used together with unsafe allocation.
     */
    public static class PrivateNoArg {

        private PrivateNoArg() {
        }
    }

    /**
     * Constructor with two parameters; extra arguments should be ignored.
     */
    public static class MultiParamCtor {

        public MultiParamCtor(String s, Integer i) {
            this.s = s;
            this.i = i;
        }

        public String s;

        public Integer i;
    }

    /**
     * Constructor expects a Long; a mock converter will turn a String into a Long.
     */
    public static class ConverterCtor {

        public final Long value;

        public ConverterCtor(Long value) {
            this.value = value;
        }
    }

    /**
     * Constructor expects an Integer; supplied argument is a non‑numeric String.
     */
    public static class TypeMismatchCtor {

        public TypeMismatchCtor(Integer i) {
            this.i = i;
        }

        public Integer i;
    }

    /**
     * Subclass used to test security handling.  It cannot extend ProcessBuilder because ProcessBuilder is final,
     *  so we simulate the failure by throwing an IllegalArgumentException from its constructor.
     */
    public static class SubProcessBuilder {

        public SubProcessBuilder() {
            throw new IllegalArgumentException("security concern");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class can be instantiated with its default constructor.
//         converter = new Converter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure unsafe mode is turned off after each test that may have enabled it.
        MetaUtils.setUseUnsafe(false);
    }

    static Stream<Class<?>> securityConcernClasses() {
        return Stream.of(ProcessBuilder.class, Process.class, ClassLoader.class, Constructor.class, Method.class, Field.class);
    }

    @Test
    void newInstance_NoArgs_ReturnsInstance() {
        Object result = MetaUtils.newInstance(converter, SimplePojo.class, null);
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof SimplePojo, "Result should be an instance of SimplePojo");
    }

    @Test
    void newInstance_WithMatchingArgs_ReturnsInstance() {
        String msg = "boom!";
        Throwable cause = new IllegalStateException("inner");
        List<Object> args = Arrays.asList(msg, cause);
        Object result = MetaUtils.newInstance(converter, MessageCausePojo.class, args);
        assertNotNull(result);
        assertTrue(result instanceof MessageCausePojo);
        MessageCausePojo pojo = (MessageCausePojo) result;
        assertEquals(msg, pojo.getMessage());
        assertEquals(cause, pojo.getCause());
    }

    @Test
    void newInstance_Interface_ThrowsJsonIoException() {
        Class<?> iface = Runnable.class;
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, iface, null));
        assertTrue(ex.getMessage().contains("Cannot instantiate unknown interface"));
    }

    @Test
    void newInstance_ProcessImpl_ThrowsIllegalArgumentException() throws ClassNotFoundException {
        Class<?> procImpl;
        try {
            procImpl = Class.forName("java.lang.ProcessImpl");
        } catch (ClassNotFoundException e) {
            // Skip the test on runtimes where the class does not exist.
            return;
        }
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.newInstance(converter, procImpl, null));
        assertTrue(ex.getMessage().contains("json-io does not allow instantiation of: java.lang.ProcessImpl"));
    }

    @Test
    void newInstance_CacheIsReused_NoExceptionOnSecondCall() {
        Object first = MetaUtils.newInstance(converter, SimplePojo.class, null);
        assertNotNull(first);
        Object second = MetaUtils.newInstance(converter, SimplePojo.class, null);
        assertNotNull(second);
        assertNotSame(first, second);
    }

    @ParameterizedTest(name = "Security check blocks {0}")
    @MethodSource("securityConcernClasses")
    void newInstance_SecurityConcern_ThrowsIllegalArgumentException(Class<?> blocked) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.newInstance(converter, blocked, Collections.emptyList()));
        assertTrue(ex.getMessage().contains("security concern") || ex.getMessage().contains("json-io does not allow instantiation"));
    }

    @Test
    void newInstance_NullArgumentValues_UsesEmptyList() {
        Object result = MetaUtils.newInstance(converter, NoArgClass.class, null);
        assertNotNull(result);
        assertTrue(result instanceof NoArgClass);
    }

    @Test
    void newInstance_MultiCtor_SelectsPublicStringConstructor() {
        List<Object> args = Collections.singletonList("sample");
        Object result = MetaUtils.newInstance(converter, MultiCtor.class, args);
        assertTrue(result instanceof MultiCtor);
        assertEquals("String:sample", ((MultiCtor) result).used);
    }

    @Test
    void newInstance_MultiCtor_UsesCachedConstructorOnSecondCall() {
        List<Object> args = Collections.singletonList("sample");
        MultiCtor first = (MultiCtor) MetaUtils.newInstance(converter, MultiCtor.class, args);
        assertEquals("String:sample", first.used);
        MultiCtor second = (MultiCtor) MetaUtils.newInstance(converter, MultiCtor.class, args);
        assertEquals("String:sample", second.used);
        assertNotSame(first, second);
    }

    @Test
    void newInstance_CtorThrowsOnNull_FallsBackToNonNullPath() {
        List<Object> args = Collections.singletonList(42);
        Object result = MetaUtils.newInstance(converter, CtorThrowsOnNull.class, args);
        assertTrue(result instanceof CtorThrowsOnNull);
        assertEquals(42, ((CtorThrowsOnNull) result).getValue());
    }

    @Test
    void newInstance_NoAccessibleCtor_ThrowsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, NoAccessibleCtor.class, Collections.emptyList()));
        assertTrue(ex.getMessage().contains("Unable to instantiate"));
    }

    @Test
    void newInstance_PrivateNoArg_WithUnsafeEnabled_ReturnsInstance() {
        MetaUtils.setUseUnsafe(true);
        Object result = MetaUtils.newInstance(converter, PrivateNoArg.class, Collections.emptyList());
        assertNotNull(result);
        assertTrue(result instanceof PrivateNoArg);
    }

    @Test
    void newInstance_PublicNoArg_EmptyArgumentList_CreatesAndCaches() {
        Object result = MetaUtils.newInstance(converter, PublicNoArg.class, Collections.emptyList());
        assertNotNull(result);
        assertTrue(result instanceof PublicNoArg);
    }

    @Test
    void newInstance_VisibilityTest_PrefersPublicConstructor() {
        List<Object> args = Collections.singletonList("hello");
        VisibilityTest vt = (VisibilityTest) MetaUtils.newInstance(converter, VisibilityTest.class, args);
        assertEquals("String:hello", vt.used);
    }

    @Test
    void newInstance_AlphabeticalTieTest_TieBreakerSelectsIntegerConstructor() {
        Object result = MetaUtils.newInstance(converter, AlphabeticalTieTest.class, Collections.emptyList());
        assertTrue(result instanceof AlphabeticalTieTest);
        assertEquals("Integer:null", ((AlphabeticalTieTest) result).used);
    }

    @Test
    void newInstance_PrimitiveParamTest_ThrowsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, PrimitiveParamTest.class, Collections.emptyList()));
        assertTrue(ex.getMessage().contains("Unable to instantiate"));
    }

    @Test
    void newInstance_AbstractBase_ThrowsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, AbstractBase.class, Collections.emptyList()));
        assertTrue(ex.getMessage().contains("Unable to instantiate"));
    }

//     @Test
//     void newInstance_SampleEnum_ThrowsJsonIoException() {
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, SampleEnum.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

    @Test
    void newInstance_MultiParamCtor_IgnoresSurplusArguments() {
        List<Object> args = Arrays.asList("first", 2, "extra");
        MultiParamCtor result = (MultiParamCtor) MetaUtils.newInstance(converter, MultiParamCtor.class, args);
        assertEquals("first", result.s);
        assertEquals(2, result.i);
    }

//     @Test
//     void newInstance_ConverterCtor_UsesMockConverterToConvertStringToLong() {
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(eq("12345"), eq(Long.class))).thenReturn(12345L);
//         List<Object> args = Collections.singletonList("12345");
//         ConverterCtor result = (ConverterCtor) MetaUtils.newInstance(mockConverter, ConverterCtor.class, args);
//         assertNotNull(result);
//         assertEquals(12345L, result.value);
//     }

    @Test
    void newInstance_TypeMismatchCtor_WithoutConverter_ThrowsJsonIoException() {
        List<Object> args = Collections.singletonList("notANumber");
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, TypeMismatchCtor.class, args));
        assertTrue(ex.getMessage().contains("Unable to instantiate"));
    }

    @Test
    void newInstance_NullClass_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MetaUtils.newInstance(converter, null, Collections.emptyList()));
    }

    @Test
    void newInstance_PrimitiveClass_ThrowsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, int.class, Collections.emptyList()));
        assertTrue(ex.getMessage().contains("Unable to instantiate"));
    }

    @Test
    void newInstance_ArrayClass_ThrowsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, String[].class, Collections.emptyList()));
        assertTrue(ex.getMessage().contains("Unable to instantiate"));
    }

    @Test
    void newInstance_SubProcessBuilder_ThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.newInstance(converter, SubProcessBuilder.class, Collections.emptyList()));
        assertTrue(ex.getMessage().contains("security concern"));
    }

    @Test
    void newInstance_CtorThrowsOnNull_CachedUsesNonNullSetting() {
        List<Object> args = Collections.singletonList(42);
        CtorThrowsOnNull first = (CtorThrowsOnNull) MetaUtils.newInstance(converter, CtorThrowsOnNull.class, args);
        assertEquals(42, first.getValue());
        CtorThrowsOnNull second = (CtorThrowsOnNull) MetaUtils.newInstance(converter, CtorThrowsOnNull.class, args);
        assertEquals(42, second.getValue());
        assertNotSame(first, second);
    }
}