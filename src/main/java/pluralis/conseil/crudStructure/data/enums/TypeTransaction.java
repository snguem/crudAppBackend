package pluralis.conseil.crudStructure.data.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.text.MessageFormat;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.Arrays.stream;


@Getter
public enum TypeTransaction {
    ENTREE("Gain"),
    SORTIE("Perte");


    private String description;

    TypeTransaction(String description) {
        this.description = description;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static TypeTransaction fromValue(Object enu) {
        if (enu instanceof Map) {
            Map<String, Object> mapEnu = (Map<String, Object>) enu;
            if (mapEnu.containsKey("name")) {
                return TypeTransaction.valueOf(mapEnu.get("name").toString());
            }
        }
        if (enu instanceof String) {
            return TypeTransaction.valueOf(enu.toString());
        }
        throw new IllegalArgumentException(MessageFormat.format("{0} not found with the value: {1} in [{2}]", TypeTransaction.class, enu, values()));
    }

    @JsonValue
    Map<String, Object> getModule() {
        return Map.of(
                "name", name(),
                "description", description
        );
    }

    public static Set<TypeTransaction> getAllEnu() {
        return stream(values())
                .collect(Collectors.toSet());
    }
}
