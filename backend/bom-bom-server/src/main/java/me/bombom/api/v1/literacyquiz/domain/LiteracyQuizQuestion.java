package me.bombom.api.v1.literacyquiz.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import lombok.Getter;

/**
 * 제1회 문해력 평가 문항의 정답과 해설. 정답은 서버에만 둔다.
 */
@Getter
public enum LiteracyQuizQuestion {

    FIRST(1, 3, List.of(1),
            "정답 ① · 고령자는 ‘먹기 전에 의사나 약사와 상의’하라고 했으니 서연이 맞습니다. "
                    + "민지는 ‘운전하지 마십시오’, 준호는 ‘해열진통제와 함께 먹지 마십시오’를 어겼습니다."),
    SECOND(2, 3, List.of(1, 3),
            "정답 ①, ③ · 도착 정보가 없는 정류장을 떠나 택시 승강장으로 갔으니 ①, "
                    + "우산을 고쳐 쓰고 빗줄기가 ‘가늘어졌다’고 했으니 ③입니다. "
                    + "②는 그럴듯하지만 글에 근거가 없습니다. 두 개를 다 골라야 정답입니다."),
    THIRD(3, 4, List.of(3),
            "정답 ③ · 경로 할인은 토·일·공휴일엔 안 돼서 토요일·일요일 모두 할머니는 정가예요. "
                    + "손녀만 어린이 할인을 받아 편도 54,400 + 27,200 = 81,600원, 왕복이면 163,200원이에요. "
                    + "편도만 계산하면 ①, 할머니도 할인받는다고 보면 ②, 손녀 할인까지 놓치면 ④가 돼요."),
    FOURTH(4, 4, List.of(2),
            "정답 ② · 최초 1년을 넘긴 근속은 24년이고, 2년마다 1일씩 붙으니 12일이 가산돼 15 + 12 = 27일이에요. "
                    + "그런데 ④항 끝에 ‘총 휴가 일수는 25일을 한도로 한다’고 했으니 25일이에요. "
                    + "마지막 문장을 놓치면 ③, 첫 1년까지 세면 ④, 가산휴가를 빼먹으면 ①을 고르게 돼요."),
    FIFTH(5, 4, List.of(4),
            "정답 ④ · 제3항은 피해자가 처벌을 원하지 않는다는 뜻을 분명히 밝히면 재판에 넘길 수 없다는 뜻이에요. "
                    + "‘비방’은 남을 헐뜯어 깎아내리는 것이고, 제1항은 거짓이 아닌 사실을 드러내도 처벌하며, "
                    + "‘자격정지’는 운전면허가 아니라 공무원이 될 자격 같은 공법상 자격을 일정 기간 멈추게 하는 형벌이에요."),
    ;

    public static final int COUNT = 5;

    private final int number;
    private final int choiceCount;
    private final List<Integer> answer;
    private final String explanation;

    LiteracyQuizQuestion(
            int number,
            int choiceCount,
            List<Integer> answer,
            String explanation
    ) {
        this.number = number;
        this.choiceCount = choiceCount;
        this.answer = answer;
        this.explanation = explanation;
    }

    public static List<LiteracyQuizQuestion> inOrder() {
        return Arrays.stream(values()).toList();
    }

    public boolean isCorrect(List<Integer> selected) {
        return Set.copyOf(answer).equals(Set.copyOf(selected));
    }

    public boolean isValidChoice(int choice) {
        return choice >= 1 && choice <= choiceCount;
    }
}
