package com.fit.readingservice.service;

import com.fit.readingservice.constant.QuestionLevel;
import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.dto.ItemDTO;
import com.fit.readingservice.dto.QuestionDTO;
import com.fit.readingservice.dto.SectionDTO;
import com.fit.readingservice.entity.Item;
import com.fit.readingservice.entity.Question;
import com.fit.readingservice.repository.ItemRepository;
import com.fit.readingservice.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemService {
    private final ItemRepository itemRepository;
    private final QuestionRepository questionsRepository;

    // Lấy tất cả các Item
    public List<ItemDTO> getAllItems() {
        return itemRepository.findAll().stream()
                .map(item -> {
                    SectionDTO sectionDTO = new SectionDTO(
                            item.getSection().getId(),
                            item.getSection().getSectionTitle().getValue(),
                            item.getSection().getType()
                    );

                    List<QuestionDTO> questionDTOS = item.getQuestions().stream()
                            .map(question -> new QuestionDTO(
                                    question.getId(),
                                    question.getQuestionNumber(),
                                    question.getSectionTitle(),
                                    question.getType(),
                                    question.getLevel(),
                                    question.getQuestionText(),
                                    question.getOptions(),
                                    question.getCorrectAnswer(),
                                    question.getExplanation()
                            ))
                            .collect(Collectors.toList());
                    return new ItemDTO(
                            item.getId(),
                            item.getPassageNumber(),
                            item.getPassageTitle(),
                            item.getPassageText(),
                            sectionDTO,
                            questionDTOS
                    );
                })
                .collect(Collectors.toList());
    }


    // Lấy ngẫu nhiên 33 câu hỏi từ mỗi section
    public Map<String, List<ItemDTO>> getRandomQuestionsBySectionTitle(){
        List<ItemDTO> items = getAllItems();

        // Gom nhóm các ItemDTO theo section
        Map<String, List<ItemDTO>> itemsBySection = new HashMap<>();
        for (ItemDTO item : items){
            String sectionTitle = item.getSection().getSectionTitle();
            itemsBySection.putIfAbsent(sectionTitle, new ArrayList<>());
            itemsBySection.get(sectionTitle).add(item);
        }

        Map<String, List<ItemDTO>> result = new HashMap<>();
        Random random = new Random();

        for(Map.Entry<String, List<ItemDTO>> entry : itemsBySection.entrySet()){
            String section = entry.getKey();
            List<ItemDTO> sectionItems = entry.getValue();

            // Gom tất cả question trong item
            List<ItemDTO> shuffledItems = new ArrayList<>(sectionItems);
            Collections.shuffle(shuffledItems, random);

            // Lấy 33 câu
            List<ItemDTO> selectedItems = new ArrayList<>();
            int totalQuestions = 0;

            for(ItemDTO itemDTO : shuffledItems){
                int remaining = 33 - totalQuestions;
                if (remaining <= 0) break;;

                List<QuestionDTO> questions = new ArrayList<>(itemDTO.getQuestions());
                Collections.shuffle(questions, random);

                if(questions.size() <= remaining){
                    ItemDTO newItem = new ItemDTO(
                            itemDTO.getId(),
                            itemDTO.getPassageNumber(),
                            itemDTO.getPassageTitle(),
                            itemDTO.getPassageText(),
                            itemDTO.getSection(),
                            questions
                    );
                    sectionItems.add(newItem);
                    totalQuestions += questions.size();
                }
                else{
                    ItemDTO partialItem = new ItemDTO(
                            itemDTO.getId(),
                            itemDTO.getPassageNumber(),
                            itemDTO.getPassageTitle(),
                            itemDTO.getPassageText(),
                            itemDTO.getSection(),
                            questions.subList(0, remaining)
                    );
                    selectedItems.add(partialItem);
                    totalQuestions += remaining;
                }
            }
            result.put(section, selectedItems);
        }
        return result;
    }

    // Lấy ngẫu nhiên 50 câu bao gồm all section theo level người dùng chọn
    public List<Object> getRandomQuestionsByLevel(QuestionLevel questionLevel){
        List<ItemDTO> items = getAllItems();
        List<Object> selected = new ArrayList<>();
        Random random = new Random();
        int totalQuestions = 0;

        List<ItemDTO> shuffledItems = new ArrayList<>(items);
        Collections.shuffle(shuffledItems, random);

        for (ItemDTO item : shuffledItems){
            if(totalQuestions >= 50) break;

            List<QuestionDTO> levelQuestions = item.getQuestions().stream()
                    .filter(q -> q.getQuestionLevel() == questionLevel)
                    .collect(Collectors.toList());

            if (levelQuestions.isEmpty()) continue;

            Collections.shuffle(levelQuestions, random);

            int remaining = 50 - totalQuestions;

            List<QuestionDTO> subList = levelQuestions.size() <= remaining ?
                    levelQuestions : levelQuestions.subList(0, remaining);

            if(item.getSection().getSectionTitle().equals("Part 7: Reading Comprehension")){
                // Lấy luôn cả passage
                ItemDTO partialItem = new ItemDTO(
                        item.getId(),
                        item.getPassageNumber(),
                        item.getPassageTitle(),
                        item.getPassageText(),
                        item.getSection(),
                        subList
                );
                selected.add(partialItem);
                totalQuestions += subList.size();
            }else {
                // Chỉ lấy nội dung questionDTO
                selected.addAll(subList);
                totalQuestions += subList.size();
            }
        }
        return selected;
    }

    // Lấy câu hỏi theo section người dùng chọn, và số lượng người dùng muốn luyện
    public List<Object> getRandomQuestionsBySection(SectionTitle sectionTitle, int count){
        List<ItemDTO> items = getAllItems();
        List<Object> selected = new ArrayList<>();
        Random random = new Random();
        int totalQuestions = 0;

        // Lọc các item theo sectionTitle
        List<ItemDTO> sectionItems = items.stream()
                .filter(i -> i.getSection().getSectionTitle().equals(sectionTitle.getValue()))
                .collect(Collectors.toList());
        Collections.shuffle(sectionItems, random);
        System.out.println("Section: " + sectionTitle.getValue() + ", Count: " + count);

        for (ItemDTO item : sectionItems){
            if(totalQuestions >= count) break;

            List<QuestionDTO> questions = new ArrayList<>(item.getQuestions());
            Collections.shuffle(questions, random);

            int remaining = count - totalQuestions;

            List<QuestionDTO> subList = questions.size() <= remaining ?
                    questions : questions.subList(0, remaining);

            if (sectionTitle == SectionTitle.READING_COMPREHENSION){
                ItemDTO newItem = new ItemDTO(
                        item.getId(),
                        item.getPassageNumber(),
                        item.getPassageTitle(),
                        item.getPassageText(),
                        item.getSection(),
                        subList
                );
                selected.add(newItem);
                totalQuestions += subList.size();
            }else{
                selected.addAll(subList);
                totalQuestions += subList.size();
            }
        }
        return selected;
    }

    // Lấy ngẫu nhiên 30 câu hỏi dựa trên section và level người dùng chọn
    public List<Object> getRandomQuestionsBySectionAndLevel(SectionTitle sectionTitle, QuestionLevel questionLevel){
        int count = 30;
        List<ItemDTO> items = getAllItems();
        List<Object> selected = new ArrayList<>();
        Random random = new Random();
        int totalQuestions = 0;

        List<ItemDTO> filteredItems = items.stream()
                .filter(i -> i.getSection().getSectionTitle().equals(sectionTitle.getValue()))
                .filter(i -> i.getQuestions().stream().anyMatch(q -> q.getQuestionLevel() == questionLevel))
                .collect(Collectors.toList());
        Collections.shuffle(filteredItems, random);

        for (ItemDTO item : filteredItems){
            if(totalQuestions >= count) break;;
            List<QuestionDTO> questions = new ArrayList<>(item.getQuestions());
            Collections.shuffle(questions, random);

            int remaining = count - totalQuestions;

            List<QuestionDTO> subList = questions.size() <= remaining ?
                    questions : questions.subList(0, remaining);

            if (sectionTitle == SectionTitle.READING_COMPREHENSION){
                ItemDTO newItem = new ItemDTO(
                        item.getId(),
                        item.getPassageNumber(),
                        item.getPassageTitle(),
                        item.getPassageText(),
                        item.getSection(),
                        subList
                );
                selected.add(newItem);
                totalQuestions += subList.size();
            }
            else {
                selected.addAll(subList);
                totalQuestions += subList.size();
            }
        }
        return selected;
    }

    // Gợi ý các từ vựng quan trọng theo questionId
    public List<String> getImportantWordsForQuestion(Long questionId) {
        Set<String> STOP_WORDS = Set.of(
                "the", "is", "in", "and", "a", "an", "of", "to", "for", "with", "on", "at", "by", "from"
        );

        Optional<Question> optionalQuestion = questionsRepository.findById(questionId);
        if(optionalQuestion.isEmpty()){
            throw new RuntimeException("Question not found with id: " + questionId);
        }

        Question question = optionalQuestion.get();
        Item item = question.getItem();

        //Nối toàn bộ nội dung liên quan
        String passageText = item.getPassageText() != null ? item.getPassageText() : "";
        String questionText = question.getQuestionText() != null ? question.getQuestionText() : "";
        String optionsText = question.getOptions() != null ? String.join(" ", question.getOptions()) : "";

        String fullText = passageText + " " + questionText + " " + optionsText;

        //Tiền xử lý text
        String cleanedText = fullText.toLowerCase().replaceAll("[^a-zA-Z0-9 ]", " ");
        String[] tokens = cleanedText.split("\\s+");

        //Tính tần suất từ, loại bỏ stopwords
        Map<String, Integer> freqMap = new HashMap<>();
        for(String token : tokens){
            if(!STOP_WORDS.contains(token) && token.length() > 1){
                freqMap.put(token, freqMap.getOrDefault(token, 0) + 1);
            }
        }

        //Lấy top 3 từ quan trọng
        return freqMap.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

}
