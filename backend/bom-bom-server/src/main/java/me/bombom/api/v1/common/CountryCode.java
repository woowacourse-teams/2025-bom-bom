package me.bombom.api.v1.common;

import java.util.Locale;
import java.util.Set;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;

public record CountryCode(String value) {

    // ISO 3166-1의 두 글자 국가 코드 목록을 가져온다. 예를 들어 대한민국은 KR, 미국은 US, 영국은 GB다.
    private static final Set<String> ISO_CODES = Locale.getISOCountries(Locale.IsoCountryCode.PART1_ALPHA2);

    public CountryCode {
        if (value == null || !ISO_CODES.contains(value)) {
            throw new CIllegalArgumentException(ErrorDetail.INVALID_REQUEST_PARAMETER_VALIDATION)
                    .addContext("publicationCountry", value);
        }
    }

    public static CountryCode fromQuery(String code) {
        return code == null ? null : new CountryCode(code);
    }
}
