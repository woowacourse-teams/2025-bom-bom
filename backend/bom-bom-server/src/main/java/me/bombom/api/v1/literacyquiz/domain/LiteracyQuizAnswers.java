package me.bombom.api.v1.literacyquiz.domain;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;

/**
 * 문항별로 고른 번호. 빈 목록은 풀지 않은 문항이다.
 */
public record LiteracyQuizAnswers(List<List<Integer>> selections) {

    private static final String QUESTION_DELIMITER = "|";
    private static final String CHOICE_DELIMITER = ",";

    public LiteracyQuizAnswers {
        validate(selections);
        selections = selections.stream()
                .map(selection -> selection.stream().sorted().toList())
                .toList();
    }

    /**
     * toStoredValue로 저장한 문자열을 다시 읽는다. 예: 1|1,3|3||4
     */
    public static LiteracyQuizAnswers fromStoredValue(String storedValue) {
        List<List<Integer>> selections = Arrays.stream(storedValue.split(Pattern.quote(QUESTION_DELIMITER), -1))
                .map(selection -> selection.isEmpty()
                        ? List.<Integer>of()
                        : Arrays.stream(selection.split(CHOICE_DELIMITER)).map(Integer::valueOf).toList())
                .toList();
        return new LiteracyQuizAnswers(selections);
    }

    public int countCorrect() {
        return (int) IntStream.range(0, LiteracyQuizQuestion.COUNT)
                .filter(this::isCorrect)
                .count();
    }

    public boolean isCorrect(int index) {
        List<Integer> selection = selections.get(index);
        return !selection.isEmpty() && LiteracyQuizQuestion.inOrder().get(index).isCorrect(selection);
    }

    /**
     * 예: 1|1,3|3||4 (네 번째 문항은 풀지 않음)
     */
    public String toStoredValue() {
        return selections.stream()
                .map(selection -> selection.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(CHOICE_DELIMITER)))
                .collect(Collectors.joining(QUESTION_DELIMITER));
    }

    private static void validate(List<List<Integer>> selections) {
        if (selections == null || selections.size() != LiteracyQuizQuestion.COUNT) {
            throw invalid("answer_count_mismatch");
        }
        List<LiteracyQuizQuestion> questions = LiteracyQuizQuestion.inOrder();
        for (int index = 0; index < LiteracyQuizQuestion.COUNT; index++) {
            validateSelection(questions.get(index), selections.get(index));
        }
    }

    private static void validateSelection(LiteracyQuizQuestion question, List<Integer> selection) {
        if (selection == null) {
            throw invalid("null_selection").addContext("questionNumber", question.getNumber());
        }
        if (selection.stream().anyMatch(choice -> choice == null || !question.isValidChoice(choice))) {
            throw invalid("choice_out_of_range").addContext("questionNumber", question.getNumber());
        }
        if (new HashSet<>(selection).size() != selection.size()) {
            throw invalid("duplicated_choice").addContext("questionNumber", question.getNumber());
        }
    }

    private static CIllegalArgumentException invalid(String reason) {
        return new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE)
                .addContext("reason", reason);
    }
}
