package com.lingoala.content.service;

public record CreateResult<T>(T value, boolean created) {
}
