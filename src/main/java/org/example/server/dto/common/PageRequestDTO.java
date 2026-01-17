package org.example.server.dto.common;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.Map;

@Getter @Setter
public class PageRequestDTO {
    @Min(value = 0, message = "PageRequestDTO: page number < 0!")
    private int page = 0;

    @Min(value = 1, message = "PageRequestDTO: page size < 1!")
    @Max(value = 1000, message = "PageRequestDTO: page size > 1000")
    private int size = 20;

    private String sortBy;
    private String sortOrder = "ASC";
    private Map<String, Object> filters;

    public int getOffset() {
        return page * size;
    }

    // construct pageable object
    public Pageable toPageable() {
        Sort sort = Sort.unsorted();
        if (sortBy != null && !sortBy.trim().isEmpty()) {
            Sort.Direction direction = "DESC".equalsIgnoreCase(sortOrder)
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            sort = Sort.by(direction, sortBy);
        }
        return PageRequest.of(page, size, sort);
    }
}
