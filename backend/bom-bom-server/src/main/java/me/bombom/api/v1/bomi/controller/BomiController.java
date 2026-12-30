package me.bombom.api.v1.bomi.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.bomi.dto.request.CheckNewBomiItemsRequest;
import me.bombom.api.v1.bomi.dto.request.UpdateBomiRequest;
import me.bombom.api.v1.bomi.dto.response.BomiItemResponse;
import me.bombom.api.v1.bomi.dto.response.BomiResponse;
import me.bombom.api.v1.bomi.dto.response.NewBomiItemsResponse;
import me.bombom.api.v1.bomi.service.BomiService;
import me.bombom.api.v1.common.resolver.LoginMember;
import me.bombom.api.v1.member.domain.Member;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class BomiController implements BomiControllerApi {

    private final BomiService bomiService;

    @Override
    @GetMapping("/bomi/items")
    public List<BomiItemResponse> getItems() {
        return bomiService.getItems();
    }

    @Override
    @GetMapping("/members/me/bomi")
    public BomiResponse getBomi(@LoginMember Member member) {
        return bomiService.getBomi(member);
    }

    @Override
    @PutMapping("/members/me/bomi")
    public void updateBomi(@LoginMember Member member, @RequestBody @Valid UpdateBomiRequest request) {
        bomiService.updateBomi(member, request);
    }

    @Override
    @GetMapping("/members/me/bomi/new-items")
    public NewBomiItemsResponse getNewItems(@LoginMember Member member) {
        return bomiService.getNewItems(member);
    }

    @Override
    @PostMapping("/members/me/bomi/new-items/check")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void checkNewItems(
            @LoginMember Member member,
            @RequestBody @Valid CheckNewBomiItemsRequest request
    ) {
        bomiService.checkNewItems(member, request);
    }
}
