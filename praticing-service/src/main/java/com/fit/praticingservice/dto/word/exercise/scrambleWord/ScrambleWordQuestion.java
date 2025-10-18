package com.fit.praticingservice.dto.word.exercise.scrambleWord;

import com.fit.praticingservice.constant.Level;
import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ScrambleWordQuestion {
    private Long wordId;
    private String name;
    private String meaning;
    private List<String> scrambledLetters;
}
