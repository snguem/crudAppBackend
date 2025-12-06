package pluralis.conseil.crudStructure.api.models;

import lombok.*;

import java.sql.Date;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class TokenReponseDto {
    private String token;
    private Date expireDate;
    private long userId;
    private String name;
    private String username;
    private List<String> roles;
}
