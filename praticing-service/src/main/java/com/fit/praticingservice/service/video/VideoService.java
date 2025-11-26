package com.fit.praticingservice.service.video;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.dto.request.VideoRequest;
import com.fit.praticingservice.entity.Video;
import com.fit.praticingservice.repository.VideoRepository;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VideoService {
    private final VideoRepository videoRepository;

    // Lấy tất cả video
    public Object getAllVideos() {
        return videoRepository.findAll();
    }

    // Lấy tất cả video với phân trang
    public Page<Video> getAllVideosWithPagination(int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return videoRepository.findAll(pageable);
    }

    // Lấy video theo ID
    public Object getVideoById(Long id) {
        return videoRepository.findById(id).orElseThrow(() -> new RuntimeException("Video not found with id: " + id));
    }

    // Thêm video mới
    public Video addVideo(VideoRequest videoRequest) {
        Video video = new Video();
        video.setTitle(videoRequest.getTitle());
        video.setDescription(videoRequest.getDescription());
        video.setLink(videoRequest.getLink());
        video.setLevel(videoRequest.getLevel());
        video.setCategory(videoRequest.getCategory());
        video.setDuration(videoRequest.getDuration());
        video.setVideoUrl(videoRequest.getVideoUrl());
        video.setImageThumbnailUrl(videoRequest.getImageThumbnailUrl());
        return videoRepository.save(video);
    }

    // Cập nhật video
    public Video updateVideo(Long id, VideoRequest videoRequest) {
        Video video = videoRepository.findById(id).orElse(null);
        if (video != null) {
            video.setTitle(videoRequest.getTitle());
            video.setDescription(videoRequest.getDescription());
            video.setLink(videoRequest.getLink());
            video.setLevel(videoRequest.getLevel());
            video.setCategory(videoRequest.getCategory());
            video.setDuration(videoRequest.getDuration());
            video.setVideoUrl(videoRequest.getVideoUrl());
            video.setImageThumbnailUrl(videoRequest.getImageThumbnailUrl());
            return videoRepository.save(video);
        }
        return null;
    }

    // Xóa video
    public boolean deleteVideo(Long id) {
        if (videoRepository.existsById(id)) {
            videoRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Lọc video theo level name
    public List<Video> getVideosByLevel(String levelName) {
        Level level;

        switch(levelName.toUpperCase()) {
            case "BEGINNER":
                level = Level.BEGINNER;
                break;
            case "INTERMEDIATE":
                level = Level.INTERMEDIATE;
                break;
            case "ADVANCED":
                level = Level.ADVANCED;
                break;
            default:
                throw new IllegalArgumentException("Unknown level: " + levelName);
        }
        return videoRepository.findByLevel(level);
    }

    // Lấy video theo level với phân trang
    public Page<Video> getVideosByLevelWithPagination(String levelName, int page, int size, String sortBy, String sortDirection) {
        Level level;

        switch(levelName.toUpperCase()) {
            case "BEGINNER":
                level = Level.BEGINNER;
                break;
            case "INTERMEDIATE":
                level = Level.INTERMEDIATE;
                break;
            case "ADVANCED":
                level = Level.ADVANCED;
                break;
            default:
                throw new IllegalArgumentException("Unknown level: " + levelName);
        }

        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return videoRepository.findByLevel(level, pageable);
    }

    // Lấy tất cả các category không trùng lặp
    public List<String> getAllCategories() {
        List<String> rawCategories = videoRepository.findAllCategoriesRaw();
        Set<String> categorySet = new TreeSet<>(); // loại trùng + sắp xếp alphabetically

        for (String raw : rawCategories) {
            // Tách theo ',' và '|'
            String[] parts = raw.split("[,|/]");
            for (String part : parts) {
                String cleaned = part.trim();
                if (!cleaned.isEmpty()) {
                    categorySet.add(cleaned);
                }
            }
        }

        return new ArrayList<>(categorySet);
    }

    // Tìm video theo category
    public List<Video> findVideosByCategory(String category) {
        return videoRepository.findByCategoryContaining(category);
    }

    // Lấy video theo category với phân trang
    public Page<Video> getVideosByCategoryWithPagination(String category, int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return videoRepository.findByCategoryContaining(category, pageable);
    }

    // Tìm kiếm video theo keyword với phân trang
    public Page<Video> searchVideosByKeyword(String keyword, int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return videoRepository.searchByKeyword(keyword, pageable);
    }

    // Tìm video theo thời lượng
    // Chuyển duration "mm:ss" hoặc "hh:mm:ss" -> giây
    private int durationToSeconds(String duration) {
        if (duration == null || duration.isEmpty()) return 0;
        String[] parts = duration.split(":");
        int seconds = 0;
        try {
            if (parts.length == 2) { // mm:ss
                seconds = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
            } else if (parts.length == 3) { // hh:mm:ss
                seconds = Integer.parseInt(parts[0]) * 3600
                        + Integer.parseInt(parts[1]) * 60
                        + Integer.parseInt(parts[2]);
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        return seconds;
    }

    // Lọc video theo khoảng thời lượng (giây) và sắp xếp tăng dần theo độ chênh lệch với max
    public List<Video> filterByMaxDuration(int maxSeconds) {
        return videoRepository.findAll().stream()
                .filter(v -> durationToSeconds(v.getDuration()) <= maxSeconds)
                .sorted((v1, v2) -> {
                    int diff1 = maxSeconds - durationToSeconds(v1.getDuration());
                    int diff2 = maxSeconds - durationToSeconds(v2.getDuration());
                    return Integer.compare(diff1, diff2);
                })
                .collect(Collectors.toList());
    }

    // Lọc video theo thời lượng với phân trang
    public Page<Video> filterByMaxDurationWithPagination(int maxSeconds, int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        List<Video> filteredVideos = videoRepository.findAll().stream()
                .filter(v -> durationToSeconds(v.getDuration()) <= maxSeconds)
                .sorted((v1, v2) -> {
                    int diff1 = maxSeconds - durationToSeconds(v1.getDuration());
                    int diff2 = maxSeconds - durationToSeconds(v2.getDuration());
                    return Integer.compare(diff1, diff2);
                })
                .collect(Collectors.toList());
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredVideos.size());
        
        List<Video> pageContent = filteredVideos.subList(start, end);
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, filteredVideos.size());
    }

    // Tải excel template về
    public void generateVideoTemplate(HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Video Template");

        String[] headers = {"Title", "Description", "Link", "Level", "Category", "Duration", "Video URL", "Image Thumbnail URL"};
        Row headerRow = sheet.createRow(0);
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Hướng dẫn chi tiết riêng từng cột (dòng 2)
        Row guideRow = sheet.createRow(1);
        CellStyle guideStyle = workbook.createCellStyle();
        guideStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        guideStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        guideStyle.setWrapText(true);

        String[] guides = new String[]{
                "Nhập tên video (bắt buộc)",
                "Mô tả chi tiết về video",
                "Link gốc nếu có",
                "Chọn từ dropdown: BEGINNER, INTERMEDIATE hoặc ADVANCED",
                "Chủ đề video (nhiều chủ đề cách nhau bằng dấu chấm phẩy, ví dụ: Business; Career)",
                "Thời lượng video (nhập số giây hoặc mm:ss, ví dụ: 20 hoặc 5:30)",
                "URL video thực tế",
                "URL ảnh đại diện video"
        };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = guideRow.createCell(i);
            cell.setCellValue(guides[i]);
            cell.setCellStyle(guideStyle);
        }

        // Ví dụ cụ thể (dòng 3)
        Row exampleRow = sheet.createRow(2);
        exampleRow.createCell(0).setCellValue("It's Nice to See You!");
        exampleRow.createCell(1).setCellValue("Tell people at work that you are happy to see them.");
        exampleRow.createCell(2).setCellValue("https://www.englishcentral.com/video/39730");
        exampleRow.createCell(3).setCellValue("BEGINNER");
        exampleRow.createCell(4).setCellValue("Business; Career");
        exampleRow.createCell(5).setCellValue("20");
        exampleRow.createCell(6).setCellValue("https://cdna.englishcentral.com/dialogs/39730/videoh264_39730_20220304042744.mp4");
        exampleRow.createCell(7).setCellValue("https://cdna.englishcentral.com/dialogs/39730/demopicture_39730_20220304115002.jpg");

        // Tạo dropdown cho cột Level (cột D, index 3)
        DataValidationHelper validationHelper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = validationHelper.createExplicitListConstraint(
                new String[]{"BEGINNER", "INTERMEDIATE", "ADVANCED"}
        );
        
        // Áp dụng dropdown từ dòng 3 đến dòng 1000
        org.apache.poi.ss.util.CellRangeAddressList addressList = 
                new org.apache.poi.ss.util.CellRangeAddressList(2, 1000, 3, 3);
        DataValidation dataValidation = validationHelper.createValidation(constraint, addressList);
        dataValidation.setShowErrorBox(true);
        dataValidation.setErrorStyle(DataValidation.ErrorStyle.STOP);
        dataValidation.createErrorBox("Lỗi", "Vui lòng chọn một trong các giá trị: BEGINNER, INTERMEDIATE, ADVANCED");
        sheet.addValidationData(dataValidation);

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        sheet.createFreezePane(0, 2);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=video_template.xlsx");
        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();
    }

    // Import video từ file excel
    public List<String> importVideoExcel(MultipartFile file) throws IOException {
        List<String> errors = new ArrayList<>();

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        // Bắt đầu đọc từ dòng ví dụ (dòng 3)
        for (int rowIndex = 2; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;

            try {
                Video video = new Video();

                String title = getCellStringValue(row.getCell(0));
                if (title.isEmpty()) throw new IllegalArgumentException("Title không được để trống");
                video.setTitle(title);

                video.setDescription(getCellStringValue(row.getCell(1)));

                video.setLink(getCellStringValue(row.getCell(2)));

                String levelStr = getCellStringValue(row.getCell(3));
                try {
                    video.setLevel(Level.valueOf(levelStr.toUpperCase()));
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Level phải là BEGINNER, INTERMEDIATE hoặc ADVANCED");
                }

                // Chuyển đổi dấu chấm phẩy thành dấu | cho category
                String category = getCellStringValue(row.getCell(4));
                if (!category.isEmpty()) {
                    // Tách theo dấu chấm phẩy, trim từng phần, rồi nối lại với " | "
                    String[] parts = category.split(";");
                    StringBuilder formattedCategory = new StringBuilder();
                    for (int i = 0; i < parts.length; i++) {
                        String trimmed = parts[i].trim();
                        if (!trimmed.isEmpty()) {
                            if (formattedCategory.length() > 0) {
                                formattedCategory.append(" | ");
                            }
                            formattedCategory.append(trimmed);
                        }
                    }
                    category = formattedCategory.toString();
                }
                video.setCategory(category);

                // Xử lý duration: chấp nhận số giây hoặc định dạng mm:ss/hh:mm:ss
                String durationInput = getCellStringValue(row.getCell(5));
                String formattedDuration;
                
                if (durationInput.matches("\\d+")) {
                    // Nếu chỉ là số (giây), format thành mm:ss
                    int totalSeconds = Integer.parseInt(durationInput);
                    int minutes = totalSeconds / 60;
                    int seconds = totalSeconds % 60;
                    formattedDuration = String.format("%02d:%02d", minutes, seconds);
                } else if (durationInput.matches("\\d{1,2}:\\d{2}(:\\d{2})?")) {
                    // Nếu đã đúng định dạng mm:ss hoặc hh:mm:ss
                    formattedDuration = durationInput;
                } else {
                    throw new IllegalArgumentException("Duration phải là số giây (ví dụ: 20) hoặc định dạng mm:ss/hh:mm:ss");
                }
                video.setDuration(formattedDuration);

                String videoUrl = getCellStringValue(row.getCell(6));
                if (!videoUrl.isEmpty()) validateURL(videoUrl);
                video.setVideoUrl(videoUrl);

                String imageUrl = getCellStringValue(row.getCell(7));
                if (!imageUrl.isEmpty()) validateURL(imageUrl);
                video.setImageThumbnailUrl(imageUrl);

                videoRepository.save(video);

            } catch (Exception e) {
                errors.add("Dòng " + (rowIndex + 1) + ": " + e.getMessage());
            }
        }

        workbook.close();
        return errors;
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
        if (cell.getCellType() == CellType.NUMERIC) return String.valueOf((int) cell.getNumericCellValue());
        return "";
    }

    // Sẽ ném MalformedURLException nếu URL không hợp lệ
    private void validateURL(String urlStr) throws MalformedURLException {
        new URL(urlStr);
    }

}
