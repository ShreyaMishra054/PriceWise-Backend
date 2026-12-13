package com.pricewise.product.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class JsonConverters {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Converter
    public static class StringListConverter implements AttributeConverter<List<String>, String> {
        @Override
        public String convertToDatabaseColumn(List<String> attribute) {
            try {
                return attribute == null ? "[]" : MAPPER.writeValueAsString(attribute);
            } catch (Exception e) {
                return "[]";
            }
        }

        @Override
        public List<String> convertToEntityAttribute(String dbData) {
            try {
                if (dbData == null || dbData.isBlank()) return Collections.emptyList();
                return MAPPER.readValue(dbData, new TypeReference<>() {});
            } catch (Exception e) {
                return Collections.emptyList();
            }
        }
    }

    @Converter
    public static class StringMapConverter implements AttributeConverter<Map<String, String>, String> {
        @Override
        public String convertToDatabaseColumn(Map<String, String> attribute) {
            try {
                return attribute == null ? "{}" : MAPPER.writeValueAsString(attribute);
            } catch (Exception e) {
                return "{}";
            }
        }

        @Override
        public Map<String, String> convertToEntityAttribute(String dbData) {
            try {
                if (dbData == null || dbData.isBlank()) return Collections.emptyMap();
                return MAPPER.readValue(dbData, new TypeReference<>() {});
            } catch (Exception e) {
                return Collections.emptyMap();
            }
        }
    }
}
