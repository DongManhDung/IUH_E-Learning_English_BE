package com.fit.userservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    private List<T> content;           // Danh sách dữ liệu trong trang hiện tại
    private int page;                  // Trang hiện tại (0-based)
    private int size;                  // Kích thước trang
    private long totalElements;        // Tổng số phần tử
    private int totalPages;            // Tổng số trang
    private boolean first;             // Có phải trang đầu tiên không
    private boolean last;              // Có phải trang cuối cùng không
    private boolean empty;             // Có rỗng không
    private int numberOfElements;      // Số phần tử trong trang hiện tại
}
