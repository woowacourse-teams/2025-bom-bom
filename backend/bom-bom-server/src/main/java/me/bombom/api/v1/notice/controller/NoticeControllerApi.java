package me.bombom.api.v1.notice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import me.bombom.api.v1.notice.dto.NoticeResponse;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.data.web.PageableDefault;

@Tag(name = "Notice", description = "공지 관련 API")
public interface NoticeControllerApi {

    @Operation(
            summary = "공지 목록 조회",
            description = "공지 목록을 조회합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "공지 목록 조회 성공"),
            @ApiResponse(responseCode = "400", description = "지원하지 않는 언어 코드")
    })
    Page<NoticeResponse> getNotices(
            @PageableDefault(size = 20)
            @SortDefault.SortDefaults({
                    @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC),
                    @SortDefault(sort = "id", direction = Sort.Direction.ASC)
            }) Pageable pageable,
            @Parameter(description = "응답 언어", schema = @Schema(allowableValues = {"ko", "en"}, defaultValue = "ko"))
            @RequestParam(required = false, defaultValue = "ko") String language
    );

    @Operation(
            summary = "대표 공지 조회",
            description = "대표로 지정된 공개 공지 1건을 조회합니다. 대표 공지가 없으면 204를 반환합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "대표 공지 조회 성공"),
            @ApiResponse(responseCode = "400", description = "지원하지 않는 언어 코드"),
            @ApiResponse(responseCode = "204", description = "대표로 지정된 공개 공지가 없음")
    })
    ResponseEntity<NoticeResponse> getRepresentativeNotice(
            @Parameter(description = "응답 언어", schema = @Schema(allowableValues = {"ko", "en"}, defaultValue = "ko"))
            @RequestParam(required = false, defaultValue = "ko") String language
    );
}
