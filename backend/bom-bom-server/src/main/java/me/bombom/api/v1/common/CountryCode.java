package me.bombom.api.v1.common;

import java.util.Locale;
import java.util.Set;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;

public final class CountryCode {

    private static final Set<String> ISO_CODES = Locale.getISOCountries(Locale.IsoCountryCode.PART1_ALPHA2);

    private CountryCode() {
    }

    public static String fromQuery(String code) {
        if (code == null || ISO_CODES.contains(code)) {
            return code;
        }
        throw new CIllegalArgumentException(ErrorDetail.INVALID_REQUEST_PARAMETER_VALIDATION)
                .addContext("publicationCountry", code);
    }
}
