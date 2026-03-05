package com.chatapp.chat_application.application.dto.response.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Paginated response wrapper")
public class PageResponse<T> {
    
    @Schema(description = "List of items in current page")
    private List<T> content;
    
    @Schema(description = "Current page number (0-indexed)", example = "0")
    private int page;
    
    @Schema(description = "Page size", example = "50")
    private int size;
    
    @Schema(description = "Total number of elements", example = "150")
    private long totalElements;
    
    @Schema(description = "Total number of pages", example = "3")
    private int totalPages;
    
    @Schema(description = "Whether there is a next page", example = "true")
    private boolean hasNext;
    
    @Schema(description = "Whether there is a previous page", example = "false")
    private boolean hasPrevious;
}