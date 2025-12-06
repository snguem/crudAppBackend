package pluralis.conseil.crudStructure.api.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import pluralis.conseil.crudStructure.api.models.UserDto;
import pluralis.conseil.crudStructure.data.entities.UserEntity;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface UserMapper extends EntityMapper<UserDto, UserEntity>{

}
