package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.EsqueciSenhaRequest;
import br.pucminas.matriculas.dto.LoginRequest;
import br.pucminas.matriculas.dto.Mensagem;
import br.pucminas.matriculas.dto.RedefinirSenhaRequest;
import br.pucminas.matriculas.dto.SessaoResponse;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.service.AuthService;
import br.pucminas.matriculas.service.RecuperacaoSenhaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;
    private final RecuperacaoSenhaService recuperacao;

    public AuthController(AuthService service, RecuperacaoSenhaService recuperacao) {
        this.service = service;
        this.recuperacao = recuperacao;
    }

    @PostMapping("/login")
    public SessaoResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req.login(), req.senha());
    }

    @PostMapping("/senha/esqueci")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mensagem esqueciSenha(@Valid @RequestBody EsqueciSenhaRequest req) {
        return new Mensagem(recuperacao.solicitar(req.identificacao()));
    }

    @PostMapping("/senha/redefinir")
    public Mensagem redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest req) {
        return new Mensagem(recuperacao.redefinir(req.identificacao(), req.codigo(), req.novaSenha()));
    }

    @GetMapping("/eu")
    public Usuario eu(@AuthenticationPrincipal Jwt jwt) {
        return service.usuario(jwt.getSubject());
    }
}
