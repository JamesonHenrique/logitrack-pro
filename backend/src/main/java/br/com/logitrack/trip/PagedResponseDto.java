package br.com.logitrack.trip;

import java.util.List;
import org.springframework.data.domain.Page;

public record PagedResponseDto<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> PagedResponseDto<T> from(Page<T> pageData) {
        return new PagedResponseDto<>(
                pageData.getContent(),
                pageData.getNumber(),
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages()
        );
    }
}
