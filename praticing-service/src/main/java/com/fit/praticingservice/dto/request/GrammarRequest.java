package com.fit.praticingservice.dto.request;

import com.fit.praticingservice.constant.GrammarCategory;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GrammarRequest {
    private GrammarCategory grammarCategory;

    private String titleVietnamse;

    private String titleEnglish;

    private String description;

    private String structure;

    private String example;

    private String signal;

    private String usage;

    private String note;

    private String commonMistake;
}
