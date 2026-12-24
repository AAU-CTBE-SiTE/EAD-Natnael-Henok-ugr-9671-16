package com.craft.springai.dto;

/** JSON answer of POST /api/ai/chat */
public record ChatReply(String question, String answer) {
}
