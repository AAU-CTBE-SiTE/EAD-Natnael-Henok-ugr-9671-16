package com.craft.springai.dto;

/** JSON body of POST /api/ai/chat:  { "message": "..." } */
public record ChatRequest(String message) {
}
