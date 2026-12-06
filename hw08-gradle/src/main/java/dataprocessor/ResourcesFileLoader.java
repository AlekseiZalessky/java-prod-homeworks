package dataprocessor;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import model.Measurement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class ResourcesFileLoader implements Loader {
    private static final Logger logger = LoggerFactory.getLogger(ResourcesFileLoader.class);
    private final ObjectMapper mapper;
    private final String fileName;


    public ResourcesFileLoader(String fileName) {
        this.fileName = fileName;
        this.mapper = JsonMapper.builder().addModule(new JavaTimeModule()).build();
    }

    @Override
    public List<Measurement> load() {
        // Читаем файл из classpath
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) {
                System.err.println("Файл не найден в classpath: " + fileName);
                throw new FileProcessException("File not found in classpath: " + fileName);
            }

            List<Measurement> measurements = mapper.readValue(is, new TypeReference<List<Measurement>>() {});
            logger.info("Loaded {} measurements", measurements.size());
            return measurements;

        } catch (IOException e) {
            logger.error("Failed to load file: {}", fileName, e);
            throw new FileProcessException(e);
        }
    }
}