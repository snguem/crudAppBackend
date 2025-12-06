package pluralis.conseil.crudStructure.services.impls;

import com.querydsl.core.BooleanBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pluralis.conseil.crudStructure.api.mappers.TransactionMapper;
import pluralis.conseil.crudStructure.api.models.TransactionDto;
import pluralis.conseil.crudStructure.data.entities.QTransactionEntity;
import pluralis.conseil.crudStructure.data.repositories.TransactionRepository;
import pluralis.conseil.crudStructure.exceptions.NotFoundException;
import pluralis.conseil.crudStructure.services.interfaces.TransactionService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository repository;
    private final TransactionMapper mapper;

    @Override
    public TransactionDto create(TransactionDto dto) {
        log.info("Tentative de creation de la transaction : "+dto.getDescription());
        var entity = mapper.asEntity(dto);
        var entitySave = repository.save(entity);
        var dto_= mapper.asDto(entitySave);
        log.info("Transaction cree  "+dto.getDescription());
        return dto_;
    }

    @Override
    public TransactionDto update(TransactionDto dto) {
        log.info("Tentative de mise a jour de la transaction  : "+dto.getDescription());
        var entity = mapper.asEntity(dto);
        var entitySave = repository.save(entity);
        var dto_= mapper.asDto(entitySave);
        log.info("Transaction mise a jour: "+dto.getDescription());
        return dto_;
    }

    @Override
    public void delete(Long id) {
        log.info("Tentative de suppression de la transaction : "+id);
        var entity = repository.findById(id);
        if(entity.isEmpty()) {
            throw new NotFoundException("La transaction "+id+" est introuvable");
        }
        repository.deleteById(id);
        log.info("tache supprimer : "+id);
    }


    @Override
    public TransactionDto get(Long id) {
        var entity = repository.findById(id);
        if (entity.isEmpty()) throw new NotFoundException("Transaction "+id+" non trouve");
        var dto= mapper.asDto(entity.get());

        return dto;
    }

    @Override
    public Page<TransactionDto> getAll(Map<String, String> searchParams, Pageable pageable) {
        var booleanBuilder = new BooleanBuilder();
        buildSearch(searchParams, booleanBuilder);
        return repository.findAll(booleanBuilder, pageable)
                .map(mapper::asDto);
    }


    @Override
    public long countAll(Map<String, String> searchParams) {
        var booleanBuilder = new BooleanBuilder();
        buildSearch(searchParams, booleanBuilder);
        return repository.count(booleanBuilder);
    }

    private void buildSearch(Map<String, String> searchParams, BooleanBuilder booleanBuilder) {
        if (Objects.nonNull(searchParams)) {
            var qEntity = QTransactionEntity.transactionEntity;

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            if (searchParams.containsKey("dateStart"))
                try {
                    booleanBuilder.and(qEntity.dateTansaction.goe(LocalDate.parse(searchParams.get("dateStart"), formatter)));
                }catch (Exception ignored){}

            if (searchParams.containsKey("dateEnd"))
                try {
                    booleanBuilder.and(qEntity.dateTansaction.loe(LocalDate.parse(searchParams.get("dateEnd"), formatter)));
                }catch (Exception ignored){}

            if (searchParams.containsKey("description"))
                booleanBuilder.and(qEntity.description.containsIgnoreCase(searchParams.get("name")));

            if (searchParams.containsKey("userId")){
                booleanBuilder.and(qEntity.user.id.eq(Long.parseLong(searchParams.get("userId"))));
            }

            if (searchParams.containsKey("active")){
                try {
                    booleanBuilder.and(qEntity.active.eq(Boolean.valueOf(searchParams.get("active"))));
                }catch (Exception ignored){}
            }

        }
    }

}
