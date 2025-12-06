package pluralis.conseil.crudStructure.services.interfaces;


import pluralis.conseil.crudStructure.api.models.LoginDto;
import pluralis.conseil.crudStructure.api.models.UserDto;

public interface UserService extends IService<UserDto> {
    UserDto getByLogin(String login);

    UserDto login(LoginDto loginDto);
}
