package com.fit.postservice.util;

import com.ibm.icu.text.Transliterator;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class SlugUtil {
    // Tự động tạo slug từ title
    private static final Transliterator TO_ASCII =
            Transliterator.getInstance("Any-Latin; NFD; [:Nonspacing Mark:] Remove; NFC;");

    public static String generateSlug(String input) {
        if (input == null) return null;

        // Chuyển mọi ngôn ngữ -> Latin
        String slug = TO_ASCII.transliterate(input);

        // Fix riêng cho tiếng Việt
        slug = slug.replace("đ", "d").replace("Đ", "D");

        // Thay whitespace bằng -
        slug = slug.replaceAll("\\s+", "-");

        // Loại ký tự không hợp lệ (chỉ giữ chữ, số, -)
        slug = slug.replaceAll("[^a-zA-Z0-9-]", "");

        // về lowercase
        slug = slug.toLowerCase(Locale.ENGLISH);

        // xóa - thừa
        slug = slug.replaceAll("^-+|-+$", "");
        return slug;
    }
}
