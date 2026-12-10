package androidx.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Minimal host-side stub of {@code androidx.annotation.VisibleForTesting} so the
 * pure-Java core module compiles on a plain JVM without the Android annotation
 * artifact.
 *
 * Used ONLY by tool/run_native_tests.sh. It is not referenced by any Soong
 * module in Android.bp, so AOSP builds always use the real androidx artifact.
 */
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.FIELD})
public @interface VisibleForTesting {
}
