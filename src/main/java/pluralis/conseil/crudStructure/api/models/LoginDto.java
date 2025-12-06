package pluralis.conseil.crudStructure.api.models;

import lombok.Data;

@Data
public class LoginDto {
    private String email;

    private String password;
}