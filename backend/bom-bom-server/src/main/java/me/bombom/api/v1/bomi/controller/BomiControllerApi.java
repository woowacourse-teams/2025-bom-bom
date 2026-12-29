package me.bombom.api.v1.bomi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import me.bombom.api.v1.bomi.dto.request.CheckNewBomiItemsRequest;
import me.bombom.api.v1.bomi.dto.request.UpdateBomiRequest;
import me.bombom.api.v1.bomi.dto.response.BomiItemResponse;
import me.bombom.api.v1.bomi.dto.response.BomiResponse;
import me.bombom.api.v1.bomi.dto.response.NewBomiItemsResponse;
import me.bombom.api.v1.member.domain.Member;

@Tag(name = "Bomi", description = "봄이 아바타 관련 API")
public interface BomiControllerApi {

    @Operation(
            summary = "봄이 아이템 카탈로그 조회",
            description = "전체 아이템과 포즈별 레이어 이미지를 조회합니다. 로그인하지 않아도 조회할 수 있습니다. "
                    + "착용 아이템들의 현재 포즈 이미지를 zIndex 오름차순으로 겹쳐 봄이를 그립니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "카탈로그 조회 성공")
    })
    List<BomiItemResponse> getItems();

    @Operation(
            summary = "내 봄이 조회",
            description = "포즈, 슬롯별 착용 아이템 id, 부여받은 아이템 id 목록을 조회합니다. 저장한 적이 없으면 기본 모습을 반환합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "내 봄이 조회 성공"),
            @ApiResponse(responseCode = "401", description = "인증 실패")
    })
    BomiResponse getBomi(Member member);

    @Operation(
            summary = "내 봄이 저장",
            description = "포즈와 슬롯별 착용 아이템을 저장합니다. 처음이면 생성하고 있으면 수정합니다. "
                    + "기본 아이템이 아니면 부여받은 아이템만 착용할 수 있습니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "내 봄이 저장 성공"),
            @ApiResponse(responseCode = "400", description = "필수값 누락, 잘못된 값, 없는 아이템, 슬롯 불일치"),
            @ApiResponse(responseCode = "401", description = "인증 실패"),
            @ApiResponse(responseCode = "403", description = "부여받지 않은 아이템 착용")
    })
    void updateBomi(Member member, UpdateBomiRequest request);

    @Operation(
            summary = "내 새 봄이 아이템 조회",
            description = "받았지만 아직 꾸미기 화면에서 확인하지 않은 공개 아이템 id를 조회합니다. "
                    + "조건 달성으로 열린 아이템과 어드민이 지급한 아이템이 모두 포함됩니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "새 아이템 조회 성공"),
            @ApiResponse(responseCode = "401", description = "인증 실패")
    })
    NewBomiItemsResponse getNewItems(Member member);

    @Operation(
            summary = "봄이 새 아이템 확인 처리",
            description = "꾸미기 화면에서 확인한 새 아이템을 확인 처리합니다. 보유하지 않았거나 이미 확인한 아이템 id는 무시합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "확인 처리 성공"),
            @ApiResponse(responseCode = "400", description = "아이템 id 목록이 비어 있음"),
            @ApiResponse(responseCode = "401", description = "인증 실패")
    })
    void checkNewItems(Member member, CheckNewBomiItemsRequest request);
}
