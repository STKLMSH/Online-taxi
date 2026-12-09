package com.taxi.data;

import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class TaxiRepository {

    public static final String DEFAULT_FILE = "taxi.json";

    private static final Logger LOGGER = Logger.getLogger(TaxiRepository.class.getName());

    private TaxiRepository() {
    }

    public static TaxiData load() {
        return load(DEFAULT_FILE);
    }

    public static TaxiData load(String file) {
        ObjectMapper mapper = new ObjectMapper()
                .setVisibility(PropertyAccessor.FIELD, Visibility.ANY);
        try (InputStream in = TaxiRepository.class.getClassLoader().getResourceAsStream(file)) {
            if (in == null) {
                TaxiDataNotFoundException failure = new TaxiDataNotFoundException(file);
                LOGGER.warning(failure.getMessage());
                throw failure;
            }
            TaxiData data = mapper.readValue(in, TaxiData.class);
            LOGGER.log(Level.INFO, "Загружен файл данных: {0}", file);
            return data;
        } catch (IOException e) {
            TaxiDataReadException failure = new TaxiDataReadException(file, e);
            LOGGER.log(Level.SEVERE, failure.getMessage(), e);
            throw failure;
        }
    }
}
