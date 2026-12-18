package com.securefromscratch.busybee.safety;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.boot.context.properties.bind.ConstructorBinding;

import java.util.regex.Pattern;

@Schema(type = "String", description = "Task description")
public class TaskDescription {
    public static final int MIN_LENGTH = 1;
    public static final int MAX_LENGTH = 500;
    private static final Pattern ALLOWED_PATTERN =
            Pattern.compile("^[\\p{L}\\p{N}\\s.,!?:;'\"()\\-_/&#%+*=]+$");

    private final String value;

    @JsonCreator
    @ConstructorBinding
    public TaskDescription(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Task description cannot be null");
        }
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Task description length must be between " + MIN_LENGTH + " and " + MAX_LENGTH
            );
        }
        if (value.isBlank() || !ALLOWED_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Task description contains invalid characters");
        }
        this.value = value;
    }

    @JsonValue
    public String get() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}