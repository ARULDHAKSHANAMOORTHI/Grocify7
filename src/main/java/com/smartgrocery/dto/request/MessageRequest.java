package com.smartgrocery.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MessageRequest {
    @NotNull
    private Long receiverId;

    private String subject;

    @NotBlank
    private String body;

    private String refType;

    private Long refId;
}
