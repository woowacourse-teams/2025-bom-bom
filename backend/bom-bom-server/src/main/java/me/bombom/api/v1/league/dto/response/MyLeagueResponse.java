package me.bombom.api.v1.league.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record MyLeagueResponse(

        @Schema(description = "이번 주 내 기록. 아직 참여하지 않았으면 null이고, 뉴스레터를 하나 읽으면 새싹에서 시작한다")
        MyLeagueRecordResponse record,

        @Schema(description = "아직 확인하지 않은 지난주 결과. 없으면 null")
        LeagueLastResultResponse lastResult
) {

    public static MyLeagueResponse of(MyLeagueRecordResponse record, LeagueLastResultResponse lastResult) {
        return new MyLeagueResponse(record, lastResult);
    }

    public static MyLeagueResponse notParticipating() {
        return new MyLeagueResponse(null, null);
    }
}
