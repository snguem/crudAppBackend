package pluralis.conseil.crudStructure.api.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import pluralis.conseil.crudStructure.api.models.TransactionDto;
import pluralis.conseil.crudStructure.data.entities.TransactionEntity;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface TransactionMapper extends EntityMapper<TransactionDto, TransactionEntity>{
    @Override
    @Mapping(source = "userId", target = "user.id")
    TransactionEntity asEntity(TransactionDto dto);

    @Override
    @Mapping(target = "userId", source = "user.id")
    TransactionDto asDto(TransactionEntity entity);
}
