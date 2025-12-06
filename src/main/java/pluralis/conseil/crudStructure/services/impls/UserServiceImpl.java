package pluralis.conseil.crudStructure.services.impls;

import com.querydsl.core.BooleanBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pluralis.conseil.crudStructure.api.mappers.UserMapper;
import pluralis.conseil.crudStructure.api.models.LoginDto;
import pluralis.conseil.crudStructure.api.models.UserDto;
import pluralis.conseil.crudStructure.data.entities.QUserEntity;
import pluralis.conseil.crudStructure.data.entities.UserEntity;
import pluralis.conseil.crudStructure.data.repositories.UserRepository;
import pluralis.conseil.crudStructure.exceptions.AccountLockedException;
import pluralis.conseil.crudStructure.exceptions.NotFoundException;
import pluralis.conseil.crudStructure.services.interfaces.UserService;

import java.nio.CharBuffer;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService, UserDetailsService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper mapper;



    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity appUser = repository.findByLoginEquals(username);

        if (appUser == null) {
            throw new NotFoundException("L'utilisateur "+username+" est introuvable");
        }

        if (!appUser.getActive()) throw new AccountLockedException("Compte bloquer");
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        return new org.springframework.security.core.userdetails.User(appUser.getLogin(), appUser.getPassword(),authorities);
    }

    @Override
    public UserDto getByLogin(String login) {
        var entity = repository.findByLoginEquals(login);
        UserDto dto = null;
        if (entity!=null){
            dto = mapper.asDto(entity);
        }
        return dto;
    }

    @Override
    public UserDto login(LoginDto loginDto) {
        log.info("Tentative d'authentufication pour "+loginDto.getEmail());
        var user_ = repository.findByLoginEquals(loginDto.getEmail());

        if (user_ == null  || !user_.getLogin().equals(loginDto.getEmail())) {
            log.error("Authentification echoue car l'utilisateur "+loginDto.getEmail()+" n'existe pas");
            throw new NotFoundException("Utilisateur non trouve");
        }

        if (passwordEncoder.matches(CharBuffer.wrap(loginDto.getPassword()), user_.getPassword())) {
            var dto = mapper.asDto(user_);
            log.info("Utilisateur "+loginDto.getEmail()+" authentifier");
            return dto;
        }
        log.error("Authentification echoue car mot de passe de l'utilisateur "+loginDto.getEmail()+" est incorrect");
        throw new NotFoundException("Mot de passe incorrect");
    }


    @Override
    public UserDto create(UserDto dto) {
        log.info("Tentative de creation de l'utilisateur: " + dto.getName());
        var entity = mapper.asEntity(dto);
        entity.setActive(true);
        entity.setPassword(passwordEncoder.encode(entity.getPassword()));

        var entitySave = repository.save(entity);
        var dto_= mapper.asDto(entitySave);
        log.info("Utilisateur "+dto.getName()+" creer avec success");
        return dto_;
    }

    @Override
    public UserDto update(UserDto dto) {
        log.info("Tentative de mise a jour des donnees d'utilisateur");
        var entity = mapper.asEntity(dto);
        var entitySave = repository.save(entity);
        var dto_= mapper.asDto(entitySave);
        log.info("Donnees utilisateur mis a jour");
        return dto_;
    }


    @Override
    public void delete(Long id) {
        log.info("Tentative de suppression d'utilisateur: "+id);
        var entity = repository.findById(id);
        if(entity.isEmpty()) {
            throw new NotFoundException("L'utilisateur "+id+" est introuvable");
        }
        repository.deleteById(id);
        log.info("Utilisateur supprime: "+id);
    }


    @Override
    public UserDto get(Long id) {
        var entity = repository.findById(id);
        if (entity.isEmpty())
            throw new NotFoundException("L'utilisateur "+id+" est introuvable");
        return mapper.asDto(entity.get());
    }

    @Override
    public Page<UserDto> getAll(Map<String, String> searchParams, Pageable pageable) {
        var booleanBuilder = new BooleanBuilder();

        buildSearch(searchParams, booleanBuilder);
        var dtos = repository.findAll(booleanBuilder, pageable)
                .map(mapper::asDto);

        return dtos;
    }


    @Override
    public long countAll(Map<String, String> searchParams) {
        var booleanBuilder = new BooleanBuilder();
        buildSearch(searchParams, booleanBuilder);
        return repository.count(booleanBuilder);
    }


    private void buildSearch(Map<String, String> searchParams, BooleanBuilder booleanBuilder) {
        if (Objects.nonNull(searchParams)) {
            var qEntity = QUserEntity.userEntity;

            if (searchParams.containsKey("name"))
                booleanBuilder.and(qEntity.name.containsIgnoreCase(searchParams.get("name")));

            if (searchParams.containsKey("login"))
                booleanBuilder.and(qEntity.login.eq(searchParams.get("login")));

            if (searchParams.containsKey("active")){
                try {
                    booleanBuilder.and(qEntity.active.eq(Boolean.valueOf(searchParams.get("active"))));
                }catch (Exception ignored){

                }
            }


        }
    }
}
