package com.dominikdorn.javavienna.portal.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A generic result type that represents either a successful value or an error.
 * This is similar to Either/Result types in functional programming.
 *
 * @param <T> The type of the successful value
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Result<T> {
    private final T value;
    private final String errorMessage;
    private final boolean success;
    
    /**
     * Creates a successful result with the given value.
     *
     * @param value The successful value
     * @param <T> The type of the value
     * @return A successful Result
     */
    public static <T> Result<T> success(T value) {
        return new Result<>(value, null, true);
    }
    
    /**
     * Creates a failed result with the given error message.
     *
     * @param errorMessage The error message
     * @param <T> The type of the expected value
     * @return A failed Result
     */
    public static <T> Result<T> failure(String errorMessage) {
        return new Result<>(null, errorMessage, false);
    }
    
    /**
     * Checks if this result is successful.
     *
     * @return true if successful, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }
    
    /**
     * Checks if this result is a failure.
     *
     * @return true if failed, false otherwise
     */
    public boolean isFailure() {
        return !success;
    }
    
    /**
     * Gets the value as an Optional.
     *
     * @return Optional containing the value if successful, empty otherwise
     */
    public Optional<T> toOptional() {
        return Optional.ofNullable(value);
    }
    
    /**
     * Maps the successful value to another type.
     *
     * @param mapper The mapping function
     * @param <U> The type to map to
     * @return A new Result with the mapped value or the same error
     */
    public <U> Result<U> map(Function<T, U> mapper) {
        if (isSuccess()) {
            return Result.success(mapper.apply(value));
        } else {
            return Result.failure(errorMessage);
        }
    }
    
    /**
     * Flat maps the successful value to another Result.
     *
     * @param mapper The mapping function that returns a Result
     * @param <U> The type of the new Result
     * @return The mapped Result or a failure with the same error
     */
    public <U> Result<U> flatMap(Function<T, Result<U>> mapper) {
        if (isSuccess()) {
            return mapper.apply(value);
        } else {
            return Result.failure(errorMessage);
        }
    }
    
    /**
     * Executes the given consumer if the result is successful.
     *
     * @param consumer The consumer to execute
     * @return This Result for chaining
     */
    public Result<T> ifSuccess(Consumer<T> consumer) {
        if (isSuccess()) {
            consumer.accept(value);
        }
        return this;
    }
    
    /**
     * Executes the given consumer if the result is a failure.
     *
     * @param consumer The consumer to execute with the error message
     * @return This Result for chaining
     */
    public Result<T> ifFailure(Consumer<String> consumer) {
        if (isFailure()) {
            consumer.accept(errorMessage);
        }
        return this;
    }
    
    /**
     * Gets the value or throws an exception if the result is a failure.
     *
     * @return The successful value
     * @throws IllegalStateException if the result is a failure
     */
    public T getOrThrow() {
        if (isFailure()) {
            throw new IllegalStateException("Result is a failure: " + errorMessage);
        }
        return value;
    }
    
    /**
     * Gets the value or returns the given default if the result is a failure.
     *
     * @param defaultValue The default value to return
     * @return The successful value or the default
     */
    public T getOrDefault(T defaultValue) {
        return isSuccess() ? value : defaultValue;
    }
}