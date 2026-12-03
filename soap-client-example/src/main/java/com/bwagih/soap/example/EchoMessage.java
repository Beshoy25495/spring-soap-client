package com.bwagih.soap.example;

import io.swagger.v3.oas.annotations.media.Schema;

public record EchoMessage(@Schema(example = "Hello") String message) {
}
