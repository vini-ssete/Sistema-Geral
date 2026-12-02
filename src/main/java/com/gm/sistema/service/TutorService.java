package com.gm.sistema.service;

import com.gm.sistema.domain.exception.DomainException;
import com.gm.sistema.domain.model.Tutor;
import com.gm.sistema.repository.TutorRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class TutorService {

    private final TutorRepository tutorRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public TutorService(TutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    public Tutor cadastrar(Tutor tutor) {
        if (tutorRepository.existsByEmail(tutor.getEmail())) {
            throw new DomainException("Já existe um tutor cadastrado com este e-mail.");
        }

        // Criptografa a senha antes de salvar no banco
        String senhaCriptografada = passwordEncoder.encode(tutor.getSenha());
        tutor.setSenha(senhaCriptografada);

        return tutorRepository.save(tutor);
    }

    public Tutor login(String email, String senha) {
        Tutor tutor = tutorRepository.findByEmail(email)
                .orElseThrow(() -> new DomainException("E-mail ou senha inválidos."));

        // Compara a senha digitada com o hash salvo no banco
        if (!passwordEncoder.matches(senha, tutor.getSenha())) {
            throw new DomainException("E-mail ou senha inválidos.");
        }

        return tutor;
    }
}