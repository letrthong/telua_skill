/*
 * Copyright (C) 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.bosch.car.oem.utils;
import android.util.Log;
import android.util.Slog;
/**
 * Centralized logging utility for the OEM Car Audio Service.
 *
 * <p>Encapsulates the per-tag {@code Log.isLoggable(...)} check so callers do not need to
 * declare {@code private static final boolean DEBUG = Log.isLoggable(TAG, Log.DEBUG);}
 * in every class.
 */
public final class Logger {
    private Logger() {
    }
    /**
     * Logs a debug message only when the given tag is loggable at DEBUG level.
     *
     * @param tag     the log tag
     * @param message the message to log, optionally containing {@code %s} format specifiers
     * @param args    the arguments referenced by the format specifiers in {@code message}
     */
    public static void d(String tag, String message, Object... args) {
        if (Log.isLoggable(tag, Log.DEBUG)) {
            Slog.d(tag, format(message, args));
        }
    }
    /**
     * Logs an info message.
     *
     * @param tag     the log tag
     * @param message the message to log, optionally containing {@code %s} format specifiers
     * @param args    the arguments referenced by the format specifiers in {@code message}
     */
    public static void i(String tag, String message, Object... args) {
        Slog.i(tag, format(message, args));
    }
    /**
     * Logs a warning message.
     *
     * @param tag     the log tag
     * @param message the message to log, optionally containing {@code %s} format specifiers
     * @param args    the arguments referenced by the format specifiers in {@code message}
     */
    public static void w(String tag, String message, Object... args) {
        Slog.w(tag, format(message, args));
    }
    /**
     * Logs an error message with a throwable.
     *
     * @param tag       the log tag
     * @param message   the message to log, optionally containing {@code %s} format specifiers
     * @param throwable the throwable to log
     */
    public static void e(String tag, String message, Throwable throwable) {
        Slog.e(tag, message, throwable);
    }
    /**
     * Formats the message with the given arguments, or returns the message unchanged
     * when no arguments are provided.
     */
    private static String format(String message, Object... args) {
        return (args != null && args.length > 0) ? String.format(message, args) : message;
    }
}/*
 * Copyright (C) 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.bosch.car.oem.utils;
import android.util.Log;
import android.util.Slog;
/**
 * Centralized logging utility for the OEM Car Audio Service.
 *
 * <p>Encapsulates the per-tag {@code Log.isLoggable(...)} check so callers do not need to
 * declare {@code private static final boolean DEBUG = Log.isLoggable(TAG, Log.DEBUG);}
 * in every class.
 */
public final class Logger {
    private Logger() {
    }
    /**
     * Logs a debug message only when the given tag is loggable at DEBUG level.
     *
     * @param tag     the log tag
     * @param message the message to log, optionally containing {@code %s} format specifiers
     * @param args    the arguments referenced by the format specifiers in {@code message}
     */
    public static void d(String tag, String message, Object... args) {
        if (Log.isLoggable(tag, Log.DEBUG)) {
            Slog.d(tag, format(message, args));
        }
    }
    /**
     * Logs an info message.
     *
     * @param tag     the log tag
     * @param message the message to log, optionally containing {@code %s} format specifiers
     * @param args    the arguments referenced by the format specifiers in {@code message}
     */
    public static void i(String tag, String message, Object... args) {
        Slog.i(tag, format(message, args));
    }
    /**
     * Logs a warning message.
     *
     * @param tag     the log tag
     * @param message the message to log, optionally containing {@code %s} format specifiers
     * @param args    the arguments referenced by the format specifiers in {@code message}
     */
    public static void w(String tag, String message, Object... args) {
        Slog.w(tag, format(message, args));
    }
    /**
     * Logs an error message with a throwable.
     *
     * @param tag       the log tag
     * @param message   the message to log, optionally containing {@code %s} format specifiers
     * @param throwable the throwable to log
     */
    public static void e(String tag, String message, Throwable throwable) {
        Slog.e(tag, message, throwable);
    }
    /**
     * Formats the message with the given arguments, or returns the message unchanged
     * when no arguments are provided.
     */
    private static String format(String message, Object... args) {
        return (args != null && args.length > 0) ? String.format(message, args) : message;
    }
}
