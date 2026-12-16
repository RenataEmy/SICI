package br.ifrn.edu.sici.services;

import br.ifrn.edu.sici.dtos.requests.UserRequestDTO;
import br.ifrn.edu.sici.dtos.requests.UserCreateRequestDTO;
import br.ifrn.edu.sici.dtos.responses.UserResponseDTO;
import br.ifrn.edu.sici.enums.UserType;
import br.ifrn.edu.sici.filters.UserFilter;
import br.ifrn.edu.sici.mappers.UserMapper;
import br.ifrn.edu.sici.mappers.TicketMapper;
import br.ifrn.edu.sici.dtos.responses.TicketResponseDTO;
import br.ifrn.edu.sici.enums.Status;
import br.ifrn.edu.sici.models.Sector;
import br.ifrn.edu.sici.models.Ticket;
import br.ifrn.edu.sici.repositories.TicketRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import br.ifrn.edu.sici.models.User;
import br.ifrn.edu.sici.repositories.UserRepository;
import br.ifrn.edu.sici.exceptions.ResourceNotFoundException;
import br.ifrn.edu.sici.exceptions.RuleConflit;

import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;
import java.util.Locale;

@Service 
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final SectorService sectorService;
    private final TicketRepository ticketRepository;
    private final TicketMapper ticketMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       UserMapper userMapper,
                       SectorService sectorService, TicketRepository ticketRepository, TicketMapper ticketMapper,
                       PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.sectorService = sectorService;
        this.ticketRepository = ticketRepository;
        this.ticketMapper = ticketMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponseDTO create(UserCreateRequestDTO data){
        boolean isEmail = userRepository.existsByEmail(data.email());

        if (isEmail) {
            throw new RuleConflit("Já existe usuário com esse e-mail cadastrado");
        }

        boolean isRegistration = userRepository.existsByRegistration(data.registration());

        if (isRegistration) {
            throw new RuleConflit("Já existe usuário com essa matrícula cadastrada");
        }

        User newUser = userMapper.toEntity(data);
        if (newUser.getType() == null) throw new RuleConflit("O tipo do usuário deve ser 'TECNICO', 'ADMINISTRADOR' ou 'SOLICITANTE'");

        newUser.setPassword(passwordEncoder.encode(data.password()));

        if (data.sectorId() != null) newUser.setSector(sectorService.findId(data.sectorId()));

        User savedUser = userRepository.save(newUser);
        return userMapper.toResponse(savedUser);

    }

    public User findById(Long userId){
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Usuário não existe"));
    }

    public UserResponseDTO get(Long userId){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não existe"));
        return userMapper.toResponse(user);
    }


    public List<User> findAllTechs(List<Long> techsId){
        List<User> users = userRepository.findAllById(techsId);
        if (users.size() != techsId.size() || users.stream().anyMatch(user -> user.getType() != UserType.TECNICO)) {
            throw new ResourceNotFoundException("Um ou mais técnicos não foram encontrados");
        }
        return users;
    }

    public Page<UserResponseDTO> findWithFilters(UserFilter userFilter, Pageable pageable){
        return userRepository.findAll(userFilter.toSpecification(), pageable).map(userMapper::toResponse);
    }

    @Transactional
    public UserResponseDTO deactivateTechnician(Long userId) {
        User user = findById(userId);
        if (user.getType() != UserType.TECNICO) {
            throw new RuleConflit("Somente técnicos podem ser desativados por esta operação");
        }
        user.setActive(false);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponseDTO change(Long userId, UserRequestDTO data) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        boolean isEmail = userRepository.existsByEmailAndUserIdNot(data.email(), userId);

        if(isEmail){
            throw new RuleConflit("Já existe usuário com esse e-mail cadastrado");
        }

        userMapper.updateAdministrativeFields(data, user);

        if (data.type() != null) {
            try {
                user.setType(UserType.valueOf(data.type().trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException exception) {
                throw new RuleConflit("O tipo do usuário deve ser 'TECNICO', 'ADMINISTRADOR' ou 'SOLICITANTE'");
            }
        }

        if (data.password() != null) {
            user.setPassword(passwordEncoder.encode(data.password()));
        }

        if (data.sectorId() != null) {
            Sector sector = sectorService.findId(data.sectorId());
            user.setSector(sector);
        } else {
            user.setSector(null);
        }

        user = userRepository.save(user);
        return userMapper.toResponse(user);
    }

    public Page<TicketResponseDTO> tickets(Long userId, Status status, Pageable pageable, User principal) {
        if ((principal.getType() == UserType.SOLICITANTE || principal.getType() == UserType.TECNICO)
                && !principal.getUserId().equals(userId)) {
            throw new AccessDeniedException("Acesso não permitido aos chamados de outro usuário");
        }
        findById(userId);
        return ticketRepository.findByUserAndStatus(userId, status, pageable).map(ticketMapper::toResponseDTO);
    }
}
