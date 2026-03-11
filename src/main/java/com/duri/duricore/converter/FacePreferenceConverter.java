package com.duri.duricore.converter;

import com.duri.duricore.onboarding.exception.OnboardingException;
import com.duri.duricore.onboarding.exception.OnboardingErrorCode;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Converter
public class FacePreferenceConverter implements AttributeConverter<List<Integer>, String> {

    private static final int EXPECTED_LENGTH = 10;

    @Override
    public String convertToDatabaseColumn(List<Integer> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return "0000000000";
        }
        
        String result = attribute.stream()
                .map(String::valueOf)
                .collect(Collectors.joining());
        
        if (result.length() != EXPECTED_LENGTH) {
            throw new OnboardingException(OnboardingErrorCode.JSON_CONVERSION_ERROR);
        }
        
        return result;
    }

    @Override
    public List<Integer> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String trimmed = dbData.trim();
        
        if (trimmed.length() != EXPECTED_LENGTH) {
            throw new OnboardingException(OnboardingErrorCode.JSON_CONVERSION_ERROR);
        }
        
        List<Integer> result = new ArrayList<>();
        for (char c : trimmed.toCharArray()) {
            if (c != '0' && c != '1') {
                throw new OnboardingException(OnboardingErrorCode.JSON_CONVERSION_ERROR);
            }
            result.add(Character.getNumericValue(c));
        }
        
        return result;
    }
}
