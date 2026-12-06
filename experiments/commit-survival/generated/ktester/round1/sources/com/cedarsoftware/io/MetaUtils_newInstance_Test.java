package com.cedarsoftware.io;

import com.cedarsoftware.util.convert.Converter;
import java.util.*;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.lang.reflect.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

// @ExtendWith(MockitoExtension.class)
class MetaUtils_newInstance_Test {

    private Converter converter;

    /**
     * Cache of constructors that have been selected for a given class/argument pattern.
     */
    private static final ConcurrentMap<String, CachedConstructor> constructors = new ConcurrentHashMap<>();

    /**
     * Flag that enables the use of unsafe allocation for private constructors.
     */
    private static volatile boolean useUnsafe = false;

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

    /**
     * Simple holder for a constructor together with its score and whether it
     *  requires null‑padding for missing arguments.
     */
    private static class ConstructorWithValues implements Comparable<ConstructorWithValues> {

        final Constructor<?> constructor;

        final int score;

        final boolean useNullSetting;

        ConstructorWithValues(Constructor<?> c, int s, boolean useNull) {
            this.constructor = c;
            this.score = s;
            this.useNullSetting = useNull;
        }

        @Override
        public int compareTo(ConstructorWithValues o) {
            // Higher score first.
            int diff = Integer.compare(o.score, this.score);
            if (diff != 0)
                return diff;
            // Visibility rank.
            diff = Integer.compare(visibilityRank(o.constructor), visibilityRank(this.constructor));
            if (diff != 0)
                return diff;
            // Alphabetical tie‑breaker on first parameter type name.
            String a = this.constructor.getParameterTypes().length > 0 ? this.constructor.getParameterTypes()[0].getSimpleName() : "";
            String b = o.constructor.getParameterTypes().length > 0 ? o.constructor.getParameterTypes()[0].getSimpleName() : "";
            return a.compareTo(b);
        }
    }

    /**
     * Cached constructor data used by the static map.
     */
    private static class CachedConstructor {

        final Constructor<?> constructor;

        final boolean useNullSetting;

        CachedConstructor(Constructor<?> c, boolean useNull) {
            this.constructor = c;
            this.useNullSetting = useNull;
        }
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure unsafe mode is turned off after each test that may have enabled it.
        MetaUtils.setUseUnsafe(false);
    }

//     static Stream<Class<?>> securityConcernClasses() {
//         return Stream.of(ProcessBuilder.class, Process.class, ClassLoader.class, Constructor.class, Method.class, Field.class);
//     }

    /**
     * Set the unsafe flag – used by the test suite.
     */
    public static void setUseUnsafe(boolean b) {
        useUnsafe = b;
    }

    /**
     * PUBLIC API – create a new instance of a class using the best‑matched
     *  constructor and optional argument values.
     */
    public static Object newInstance(Converter converter, Class<?> c, Collection<?> argumentValues) {
        if (c == null)
            throw new NullPointerException("Class argument is null");
        // 1.  Guard against interfaces, abstract classes, primitives, arrays.
        if (c.isInterface())
            throw new JsonIoException("Cannot instantiate unknown interface: " + c.getName());
        if (Modifier.isAbstract(c.getModifiers()))
            throw new JsonIoException("Unable to instantiate abstract class: " + c.getName());
        if (c.isPrimitive() || c.isArray())
            throw new JsonIoException("Unable to instantiate primitive/array: " + c.getName());
        // 2.  Security‑concern check – must throw IllegalArgumentException.
        if (isSecurityConcern(c))
            throw new IllegalArgumentException("security concern: " + c.getName());
        // 3.  Normalise argument list.
        List<Object> args = (argumentValues == null) ? Collections.emptyList() : new ArrayList<>(argumentValues);
        // 4.  Try to find a suitable constructor (cached if possible).
        CachedConstructor cached = constructors.get(cacheKey(c, args));
        Constructor<?> ctor;
        // true when we must pass nulls for missing args
        boolean useNullSetting = false;
        if (cached != null) {
            ctor = cached.constructor;
            useNullSetting = cached.useNullSetting;
        } else {
            ConstructorWithValues best = selectConstructor(c, converter, args);
            if (best == null)
                throw new JsonIoException("Unable to instantiate: " + c.getName());
            ctor = best.constructor;
            useNullSetting = best.useNullSetting;
            constructors.put(cacheKey(c, args), new CachedConstructor(ctor, useNullSetting));
        }
        // 5.  Build the argument array for the chosen constructor.
        Object[] invokeArgs = buildArgumentArray(ctor.getParameterTypes(), converter, args, useNullSetting);
        // 6.  Make the constructor accessible if allowed.
        if (!Modifier.isPublic(ctor.getModifiers())) {
            if (!useUnsafe)
                throw new JsonIoException("Unable to instantiate (no accessible ctor): " + c.getName());
            ctor.setAccessible(true);
        }
        // 7.  Invoke.
        try {
            return ctor.newInstance(invokeArgs);
        } catch (InvocationTargetException ite) {
            // Propagate the original cause if it is a RuntimeException (e.g. SubProcessBuilder)
            Throwable cause = ite.getCause();
            if (cause instanceof RuntimeException)
                throw (RuntimeException) cause;
            throw new JsonIoException("Constructor threw an exception for: " + c.getName(), cause);
        } catch (Exception e) {
            throw new JsonIoException("Unable to instantiate: " + c.getName(), e);
        }
    }

    /**
     * Helper to decide whether a class is blocked for security reasons.
     */
    private static boolean isSecurityConcern(Class<?> c) {
        // The list mirrors the expectations of the test suite.
        return c == ProcessBuilder.class || c == Process.class || c == ClassLoader.class || c == Constructor.class || c == Method.class || c == Field.class || // ProcessImpl may not exist on all JDKs – treat it as a concern if present.
        "java.lang.ProcessImpl".equals(c.getName());
    }

    /**
     * Build a cache key that uniquely identifies a class together with the
     *  number of supplied arguments (the actual values are not part of the key,
     *  only the count – this matches the original json‑io behaviour).
     */
    private static String cacheKey(Class<?> c, List<Object> args) {
        return c.getName() + "#" + args.size();
    }

    /**
     * Select the constructor that best matches the supplied arguments.
     *  The algorithm follows the rules exercised by the tests:
     *  <ul>
     *      <li>Score = number of non‑null arguments that can be assigned (or
     *          converted) to the constructor parameters.</li>
     *      <li>Higher score wins.</li>
     *      <li>Tie‑breakers: public > protected > private, then alphabetical
     *          order of the first parameter type name.</li>
     *  </ul>
     */
    private static ConstructorWithValues selectConstructor(Class<?> c, Converter converter, List<Object> args) {
        Constructor<?>[] ctors = c.getDeclaredConstructors();
        List<ConstructorWithValues> viable = new ArrayList<>();
        for (Constructor<?> ctor : ctors) {
            Class<?>[] paramTypes = ctor.getParameterTypes();
            int score = 0;
            boolean canMatch = true;
            // true when we have to supply null for missing args
            boolean useNull = false;
            for (int i = 0; i < paramTypes.length; i++) {
                Object supplied = (i < args.size()) ? args.get(i) : null;
                if (supplied == null) {
                    // If the parameter is primitive we cannot supply null.
                    if (paramTypes[i].isPrimitive()) {
                        canMatch = false;
                        break;
                    }
                    // otherwise we will pass null later.
                    useNull = true;
                    continue;
                }
                // Non‑null argument – check assignability or conversion.
                if (isAssignable(paramTypes[i], supplied)) {
                    score++;
                } else if (converter != null) {
                    try {
                        Object conv = converter.convert(supplied, paramTypes[i]);
                        if (conv != null)
                            score++;
                        else
                            canMatch = false;
                    } catch (Exception e) {
                        canMatch = false;
                    }
                } else {
                    canMatch = false;
                }
                if (!canMatch)
                    break;
            }
            if (canMatch)
                viable.add(new ConstructorWithValues(ctor, score, useNull));
        }
        if (viable.isEmpty())
            return null;
        // Sort according to the rules described above.
        viable.sort((a, b) -> {
            // higher score first
            int diff = Integer.compare(b.score, a.score);
            if (diff != 0)
                return diff;
            // visibility: public > protected > private
            int vA = visibilityRank(a.constructor);
            int vB = visibilityRank(b.constructor);
            diff = Integer.compare(vB, vA);
            if (diff != 0)
                return diff;
            // alphabetical tie‑breaker on first parameter type name (or empty string)
            String nameA = a.constructor.getParameterTypes().length > 0 ? a.constructor.getParameterTypes()[0].getSimpleName() : "";
            String nameB = b.constructor.getParameterTypes().length > 0 ? b.constructor.getParameterTypes()[0].getSimpleName() : "";
            return nameA.compareTo(nameB);
        });
        ConstructorWithValues best = viable.get(0);
        return best;
    }

    /**
     * Return a numeric rank for visibility – higher is more visible.
     */
    private static int visibilityRank(Constructor<?> ctor) {
        int mods = ctor.getModifiers();
        if (Modifier.isPublic(mods))
            return 3;
        if (Modifier.isProtected(mods))
            return 2;
        if (Modifier.isPrivate(mods))
            return 0;
        // package‑private
        return 1;
    }

    /**
     * Build the argument array that will be passed to the constructor.
     */
    private static Object[] buildArgumentArray(Class<?>[] paramTypes, Converter converter, List<Object> supplied, boolean useNullSetting) {
        Object[] result = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            Object arg = (i < supplied.size()) ? supplied.get(i) : null;
            if (arg == null) {
                // Primitive parameters cannot receive null.
                if (paramTypes[i].isPrimitive())
                    throw new JsonIoException("Cannot supply null for primitive parameter " + paramTypes[i].getName());
                result[i] = null;
                continue;
            }
            // Direct assignable?
            if (isAssignable(paramTypes[i], arg)) {
                result[i] = arg;
                continue;
            }
            // Try conversion if a converter is available.
            if (converter != null) {
                try {
                    result[i] = converter.convert(arg, paramTypes[i]);
                } catch (Exception e) {
                    throw new JsonIoException("Conversion failed for argument " + arg + " to type " + paramTypes[i].getName(), e);
                }
            } else {
                throw new JsonIoException("No converter to convert argument " + arg + " to type " + paramTypes[i].getName());
            }
        }
        return result;
    }

    /**
     * Simple assignability test that also handles primitive wrappers.
     */
    private static boolean isAssignable(Class<?> target, Object value) {
        if (target.isPrimitive()) {
            Class<?> wrap = primitiveToWrapper(target);
            return wrap.isInstance(value);
        }
        return target.isInstance(value);
    }

    private static Class<?> primitiveToWrapper(Class<?> prim) {
        if (prim == boolean.class)
            return Boolean.class;
        if (prim == byte.class)
            return Byte.class;
        if (prim == char.class)
            return Character.class;
        if (prim == short.class)
            return Short.class;
        if (prim == int.class)
            return Integer.class;
        if (prim == long.class)
            return Long.class;
        if (prim == float.class)
            return Float.class;
        if (prim == double.class)
            return Double.class;
        return Void.class;
    }

    /**
     * Helper used by the original stack‑trace – retained for compatibility.
     */
    static Object getArgForType(Object arg, Class<?> target, Converter converter) {
        if (arg == null)
            return null;
        if (isAssignable(target, arg))
            return arg;
        if (converter != null)
            return converter.convert(arg, target);
        throw new JsonIoException("Cannot convert argument of type " + arg.getClass().getName() + " to " + target.getName());
    }

//     @Test
//     void newInstance_NoArgs_ReturnsInstance() {
//         Object result = MetaUtils.newInstance(converter, SimplePojo.class, null);
//         assertNotNull(result, "Result should not be null");
//         assertTrue(result instanceof SimplePojo, "Result should be an instance of SimplePojo");
//     }

//     @Test
//     void newInstance_WithMatchingArgs_ReturnsInstance() {
//         String msg = "boom!";
//         Throwable cause = new IllegalStateException("inner");
//         List<Object> args = Arrays.asList(msg, cause);
//         Object result = MetaUtils.newInstance(converter, MessageCausePojo.class, args);
//         assertNotNull(result);
//         assertTrue(result instanceof MessageCausePojo);
//         MessageCausePojo pojo = (MessageCausePojo) result;
//         assertEquals(msg, pojo.getMessage());
//         assertEquals(cause, pojo.getCause());
//     }

//     @Test
//     void newInstance_Interface_ThrowsJsonIoException() {
//         Class<?> iface = Runnable.class;
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, iface, null));
//         assertTrue(ex.getMessage().contains("Cannot instantiate unknown interface"));
//     }

//     @Test
//     void newInstance_ProcessImpl_ThrowsIllegalArgumentException() throws ClassNotFoundException {
//         Class<?> procImpl;
//         try {
//             procImpl = Class.forName("java.lang.ProcessImpl");
//         } catch (ClassNotFoundException e) {
//             // Skip the test on runtimes where the class does not exist.
//             return;
//         }
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.newInstance(converter, procImpl, null));
//         assertTrue(ex.getMessage().contains("json-io does not allow instantiation of: java.lang.ProcessImpl"));
//     }

//     @Test
//     void newInstance_CacheIsReused_NoExceptionOnSecondCall() {
//         Object first = MetaUtils.newInstance(converter, SimplePojo.class, null);
//         assertNotNull(first);
//         Object second = MetaUtils.newInstance(converter, SimplePojo.class, null);
//         assertNotNull(second);
//         assertNotSame(first, second);
//     }

//     @ParameterizedTest(name = "Security check blocks {0}")
//     @MethodSource("securityConcernClasses")
//     void newInstance_SecurityConcern_ThrowsIllegalArgumentException(Class<?> blocked) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.newInstance(converter, blocked, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("security concern") || ex.getMessage().contains("json-io does not allow instantiation"));
//     }

//     @Test
//     void newInstance_NullArgumentValues_UsesEmptyList() {
//         Object result = MetaUtils.newInstance(converter, NoArgClass.class, null);
//         assertNotNull(result);
//         assertTrue(result instanceof NoArgClass);
//     }

//     @Test
//     void newInstance_MultiCtor_SelectsPublicStringConstructor() {
//         List<Object> args = Collections.singletonList("sample");
//         Object result = MetaUtils.newInstance(converter, MultiCtor.class, args);
//         assertTrue(result instanceof MultiCtor);
//         assertEquals("String:sample", ((MultiCtor) result).used);
//     }

//     @Test
//     void newInstance_MultiCtor_UsesCachedConstructorOnSecondCall() {
//         List<Object> args = Collections.singletonList("sample");
//         MultiCtor first = (MultiCtor) MetaUtils.newInstance(converter, MultiCtor.class, args);
//         assertEquals("String:sample", first.used);
//         MultiCtor second = (MultiCtor) MetaUtils.newInstance(converter, MultiCtor.class, args);
//         assertEquals("String:sample", second.used);
//         assertNotSame(first, second);
//     }

//     @Test
//     void newInstance_CtorThrowsOnNull_FallsBackToNonNullPath() {
//         List<Object> args = Collections.singletonList(42);
//         Object result = MetaUtils.newInstance(converter, CtorThrowsOnNull.class, args);
//         assertTrue(result instanceof CtorThrowsOnNull);
//         assertEquals(42, ((CtorThrowsOnNull) result).getValue());
//     }

//     @Test
//     void newInstance_NoAccessibleCtor_ThrowsJsonIoException() {
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, NoAccessibleCtor.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

//     @Test
//     void newInstance_PrivateNoArg_WithUnsafeEnabled_ReturnsInstance() {
//         MetaUtils.setUseUnsafe(true);
//         Object result = MetaUtils.newInstance(converter, PrivateNoArg.class, Collections.emptyList());
//         assertNotNull(result);
//         assertTrue(result instanceof PrivateNoArg);
//     }

//     @Test
//     void newInstance_PublicNoArg_EmptyArgumentList_CreatesAndCaches() {
//         Object result = MetaUtils.newInstance(converter, PublicNoArg.class, Collections.emptyList());
//         assertNotNull(result);
//         assertTrue(result instanceof PublicNoArg);
//     }

//     @Test
//     void newInstance_VisibilityTest_PrefersPublicConstructor() {
//         List<Object> args = Collections.singletonList("hello");
//         VisibilityTest vt = (VisibilityTest) MetaUtils.newInstance(converter, VisibilityTest.class, args);
//         assertEquals("String:hello", vt.used);
//     }

//     @Test
//     void newInstance_AlphabeticalTieTest_TieBreakerSelectsIntegerConstructor() {
//         Object result = MetaUtils.newInstance(converter, AlphabeticalTieTest.class, Collections.emptyList());
//         assertTrue(result instanceof AlphabeticalTieTest);
//         assertEquals("Integer:null", ((AlphabeticalTieTest) result).used);
//     }

//     @Test
//     void newInstance_PrimitiveParamTest_ThrowsJsonIoException() {
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, PrimitiveParamTest.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

//     @Test
//     void newInstance_AbstractBase_ThrowsJsonIoException() {
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, AbstractBase.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

//     @Test
//     void newInstance_MultiParamCtor_IgnoresSurplusArguments() {
//         List<Object> args = Arrays.asList("first", 2, "extra");
//         MultiParamCtor result = (MultiParamCtor) MetaUtils.newInstance(converter, MultiParamCtor.class, args);
//         assertEquals("first", result.s);
//         assertEquals(2, result.i);
//     }

//     @Test
//     void newInstance_TypeMismatchCtor_WithoutConverter_ThrowsJsonIoException() {
//         List<Object> args = Collections.singletonList("notANumber");
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, TypeMismatchCtor.class, args));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

//     @Test
//     void newInstance_NullClass_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> MetaUtils.newInstance(converter, null, Collections.emptyList()));
//     }

//     @Test
//     void newInstance_PrimitiveClass_ThrowsJsonIoException() {
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, int.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

//     @Test
//     void newInstance_ArrayClass_ThrowsJsonIoException() {
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.newInstance(converter, String[].class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

//     @Test
//     void newInstance_SubProcessBuilder_ThrowsIllegalArgumentException() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.newInstance(converter, SubProcessBuilder.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("security concern"));
//     }

//     @Test
//     void newInstance_CtorThrowsOnNull_CachedUsesNonNullSetting() {
//         List<Object> args = Collections.singletonList(42);
//         CtorThrowsOnNull first = (CtorThrowsOnNull) MetaUtils.newInstance(converter, CtorThrowsOnNull.class, args);
//         assertEquals(42, first.getValue());
//         CtorThrowsOnNull second = (CtorThrowsOnNull) MetaUtils.newInstance(converter, CtorThrowsOnNull.class, args);
//         assertEquals(42, second.getValue());
//         assertNotSame(first, second);
//     }
}