package br.ifrn.edu.sici.services;

import br.ifrn.edu.sici.dtos.requests.LoginRequestDTO;
import br.ifrn.edu.sici.dtos.requests.RegisterRequestDTO;
import br.ifrn.edu.sici.dtos.responses.TokenResponseDTO;
import br.ifrn.edu.sici.enums.UserType;
import br.ifrn.edu.sici.exceptions.RuleConflit;
import br.ifrn.edu.sici.models.User;
import br.ifrn.edu.sici.mappers.AuthMapper;
import br.ifrn.edu.sici.repositories.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthMapper authMapper;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService, AuthMapper authMapper) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.authMapper = authMapper;
    }

    @Transactional
    public void register(RegisterRequestDTO data) {
        if (users.existsByEmail(data.email())) throw new RuleConflit("E-mail já cadastrado");
        if (users.existsByRegistration(data.registration())) throw new RuleConflit("Matrícula já cadastrada");
        User user = authMapper.toUser(data);
        user.setPassword(passwordEncoder.encode(data.password()));
        users.save(user);
    }

    public TokenResponseDTO login(LoginRequestDTO data) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(data.email(), data.password()));
        User user = users.findByEmail(data.email()).orElseThrow();
        return authMapper.toTokenResponse(jwtService.generateToken(user), jwtService.getExpirationSeconds());
    }
}
