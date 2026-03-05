package com.chatapp.chat_application.domain.valueobject;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Timestamp Value Object
 * Represents a point in time with utility methods
 */
@Getter
@EqualsAndHashCode
public class Timestamp implements Serializable, Comparable<Timestamp> {
    
    private static final long serialVersionUID = 1L;
    
    private final LocalDateTime value;
    
    private Timestamp(LocalDateTime value) {
        if (value == null) {
            throw new IllegalArgumentException("Timestamp cannot be null");
        }
        this.value = value;
    }
    
    /**
     * Creates a Timestamp from LocalDateTime
     */
    public static Timestamp of(LocalDateTime value) {
        return new Timestamp(value);
    }
    
    /**
     * Creates a Timestamp for current moment
     */
    public static Timestamp now() {
        return new Timestamp(LocalDateTime.now());
    }
    
    /**
     * Creates a Timestamp from epoch milliseconds
     */
    public static Timestamp fromEpochMilli(long epochMilli) {
        Instant instant = Instant.ofEpochMilli(epochMilli);
        LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        return new Timestamp(dateTime);
    }
    
    /**
     * Creates a Timestamp from ISO string
     */
    public static Timestamp parse(String isoString) {
        return new Timestamp(LocalDateTime.parse(isoString));
    }
    
    /**
     * Converts to epoch milliseconds
     */
    public long toEpochMilli() {
        return value.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }
    
    /**
     * Checks if this timestamp is before another
     */
    public boolean isBefore(Timestamp other) {
        return this.value.isBefore(other.value);
    }
    
    /**
     * Checks if this timestamp is after another
     */
    public boolean isAfter(Timestamp other) {
        return this.value.isAfter(other.value);
    }
    
    /**
     * Checks if this timestamp is in the past
     */
    public boolean isPast() {
        return this.value.isBefore(LocalDateTime.now());
    }
    
    /**
     * Checks if this timestamp is in the future
     */
    public boolean isFuture() {
        return this.value.isAfter(LocalDateTime.now());
    }
    
    /**
     * Gets duration between this timestamp and another
     */
    public Duration durationFrom(Timestamp other) {
        return Duration.between(other.value, this.value);
    }
    
    /**
     * Gets duration from this timestamp to now
     */
    public Duration durationUntilNow() {
        return Duration.between(this.value, LocalDateTime.now());
    }
    
    /**
     * Adds duration to this timestamp
     */
    public Timestamp plus(Duration duration) {
        return new Timestamp(this.value.plus(duration));
    }
    
    /**
     * Subtracts duration from this timestamp
     */
    public Timestamp minus(Duration duration) {
        return new Timestamp(this.value.minus(duration));
    }
    
    /**
     * Adds minutes to this timestamp
     */
    public Timestamp plusMinutes(long minutes) {
        return new Timestamp(this.value.plusMinutes(minutes));
    }
    
    /**
     * Adds hours to this timestamp
     */
    public Timestamp plusHours(long hours) {
        return new Timestamp(this.value.plusHours(hours));
    }
    
    /**
     * Adds days to this timestamp
     */
    public Timestamp plusDays(long days) {
        return new Timestamp(this.value.plusDays(days));
    }
    
    /**
     * Formats timestamp using custom pattern
     */
    public String format(String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return this.value.format(formatter);
    }
    
    /**
     * Formats timestamp in ISO format
     */
    public String toIsoString() {
        return this.value.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
    
    /**
     * Gets human-readable relative time (e.g., "2 hours ago")
     */
    public String toRelativeString() {
        Duration duration = durationUntilNow();
        
        long seconds = duration.getSeconds();
        if (seconds < 60) {
            return "just now";
        }
        
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        }
        
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        }
        
        long days = hours / 24;
        if (days < 7) {
            return days + " day" + (days > 1 ? "s" : "") + " ago";
        }
        
        long weeks = days / 7;
        if (weeks < 4) {
            return weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
        }
        
        long months = days / 30;
        if (months < 12) {
            return months + " month" + (months > 1 ? "s" : "") + " ago";
        }
        
        long years = days / 365;
        return years + " year" + (years > 1 ? "s" : "") + " ago";
    }
    
    @Override
    public int compareTo(Timestamp other) {
        return this.value.compareTo(other.value);
    }
    
    @Override
    public String toString() {
        return value.toString();
    }
}
