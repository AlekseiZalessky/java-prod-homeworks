package mapper;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class EntitySQLMetaDataImpl implements EntitySQLMetaData {

    private final String selectAllSql;
    private final String selectByIdSql;
    private final String insertSql;
    private final String updateSql;

    public EntitySQLMetaDataImpl(EntityClassMetaData<?> entityClassMetaData) {
        String tableName = entityClassMetaData.getName();
        String idColumn = entityClassMetaData.getIdField().getName();

        List<String> allColumns = new ArrayList<>();
        for (Field field : entityClassMetaData.getAllFields()) {
            allColumns.add(field.getName());
        }

        List<String> columnsWithoutId = new ArrayList<>();
        List<String> placeholders = new ArrayList<>();
        List<String> updateSet = new ArrayList<>();

        for (Field field : entityClassMetaData.getFieldsWithoutId()) {
            String fieldName = field.getName();
            columnsWithoutId.add(fieldName);
            placeholders.add("?");
            updateSet.add(fieldName + " = ?");
        }

        this.selectAllSql = String.format("select %s from %s",String.join(", ", allColumns), tableName);

        this.selectByIdSql = String.format("select %s from %s where %s = ?", String.join(", ", allColumns), tableName, idColumn);

        this.insertSql = String.format("insert into %s(%s) values (%s)",tableName, String.join(", ", columnsWithoutId),
                String.join(", ", placeholders));

        this.updateSql = String.format("update %s set %s where %s = ?", tableName, String.join(", ", updateSet), idColumn);
    }

    @Override
    public String getSelectAllSql() {
        return selectAllSql;
    }

    @Override
    public String getSelectByIdSql() {
        return selectByIdSql;
    }

    @Override
    public String getInsertSql() {
        return insertSql;
    }

    @Override
    public String getUpdateSql() {
        return updateSql;
    }
}
