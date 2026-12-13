package mapper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EntityClassMetaDataImpl<T> implements EntityClassMetaData<T> {

    private final String name;
    private final Constructor<T> constructor;
    private final Field idField;
    private final List<Field> allFields;
    private final List<Field> fieldsWithoutId;

    public EntityClassMetaDataImpl(Class<T> clazz) {
        this.name = clazz.getSimpleName().toLowerCase();
        this.constructor = initConstructor(clazz);
        this.allFields = Arrays.asList(clazz.getDeclaredFields());
        this.idField = initIdField(allFields);
        this.fieldsWithoutId = initFieldsWithoutId(allFields);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Constructor<T> getConstructor() {
        return constructor;
    }

    @Override
    public Field getIdField() {
        return idField;
    }

    @Override
    public List<Field> getAllFields() {
        return allFields;
    }

    @Override
    public List<Field> getFieldsWithoutId() {
        return fieldsWithoutId;
    }

    private Constructor<T> initConstructor(Class<T> clazz) {
        try {
            return clazz.getConstructor();
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    private Field initIdField(List<Field> fields) {
        for (Field field : fields) {
            if (field.isAnnotationPresent(Id.class)) {
                return field;
            }
        }
        throw new RuntimeException("Поле с аннотацией @Id не найдено");
    }

    private List<Field> initFieldsWithoutId(List<Field> fields) {
        List<Field> result = new ArrayList<>();
        for (Field field : fields) {
            if (!field.isAnnotationPresent(Id.class)) {
                result.add(field);
            }
        }
        return result;
    }
}
