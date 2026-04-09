package me.abdulhamid.talk.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Converter
public class LongArrayConverter implements AttributeConverter<List<Long>, String> {

    @Override
    public String convertToDatabaseColumn(List<Long> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return "{}";
        }
        String result = "{" + attribute.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",")) + "}";
        System.out.println("Converting to DB: " + attribute + " -> " + result);
        return result;
    }

    @Override
    public List<Long> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.equals("{}") || dbData.isEmpty()) {
            return new ArrayList<>();
        }
        // Remove braces and split
        String content = dbData.substring(1, dbData.length() - 1);
        if (content.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> result = Arrays.stream(content.split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());
        System.out.println("Converting from DB: " + dbData + " -> " + result);
        return result;
    }
}
