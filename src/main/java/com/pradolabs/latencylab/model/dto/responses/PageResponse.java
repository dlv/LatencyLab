package com.pradolabs.latencylab.model.dto.responses;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponse<T>(
        List<T> data,
        Meta meta,
        Links links
) {

    public record Meta(int page, int size, long total, int totalPages) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Links(String self, String next, String previous) {
    }

    public static <T> PageResponse<T> from(Page<T> page, String path) {
        int pageNumber = page.getNumber();
        int pageSize = page.getSize();
        return new PageResponse<>(
                page.getContent(),
                new Meta(pageNumber, pageSize, page.getTotalElements(), page.getTotalPages()),
                new Links(
                        path + "?page=" + pageNumber + "&size=" + pageSize,
                        page.hasNext() ? path + "?page=" + (pageNumber + 1) + "&size=" + pageSize : null,
                        page.hasPrevious() ? path + "?page=" + (pageNumber - 1) + "&size=" + pageSize : null
                )
        );
    }
}
