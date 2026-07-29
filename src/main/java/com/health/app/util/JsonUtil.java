package com.health.app.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.health.app.exception.DataAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class JsonUtil {

    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    private JsonUtil() {}

    public static <T> void writeToFile(File file, List<T> data) {
        try {
            mapper.writeValue(file, data);
            logger.info("Saved {} records to {}", data.size(), file.getAbsolutePath());
        } catch (IOException e) {
            logger.error("Failed to write to file: {}", file.getAbsolutePath(), e);
            throw new DataAccessException("Failed to write data to file: " + file.getAbsolutePath(), e);
        }
    }

    public static <T> List<T> readFromFile(File file, TypeReference<List<T>> typeReference) {
        if (!file.exists() || file.length() == 0) {
            logger.info("File not found or empty: {}. Returning empty list.", file.getAbsolutePath());
            return new java.util.ArrayList<>();
        }
        try {
            List<T> data = mapper.readValue(file, typeReference);
            logger.info("Loaded {} records from {}", data.size(), file.getAbsolutePath());
            return data;
        } catch (IOException e) {
            logger.error("Failed to read from file: {}", file.getAbsolutePath(), e);
            throw new DataAccessException("Failed to read data from file: " + file.getAbsolutePath(), e);
        }
    }

    public static ObjectMapper getMapper() {
        return mapper;
    }
}
