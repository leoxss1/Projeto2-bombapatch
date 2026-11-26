package projetoIntegrador.prototico;
 
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
 
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
 
import projetoIntegrador.prototico.controller.AutenticacaoController;
import projetoIntegrador.prototico.model.TipoUsuario;
import projetoIntegrador.prototico.model.Usuario;
 
@ExtendWith(MockitoExtension.class)
class AutenticacaoControllerTest {
 
    private MockMvc mockMvc;
 
    @Mock
    private AuthenticationManager manager;
 
    @InjectMocks
    private AutenticacaoController autenticacaoController;
 
    private Usuario usuario;
 
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(autenticacaoController).build();
 
        usuario = new Usuario(
                "Maria Silva",
                "11999999999",
                "maria@email.com",
                "senha-criptografada",
                "Rua A, 100",
                TipoUsuario.CLIENTE);
        usuario.setId(1L);
    }
 
    @AfterEach
    void limparContexto() {
        // o login grava no SecurityContextHolder; limpamos para não vazar para outros testes
        SecurityContextHolder.clearContext();
    }
 
    // POST /api/auth/login - sucesso
    @Test
    void deveEfetuarLoginComCredenciaisValidas() throws Exception {
        Authentication autenticado = UsernamePasswordAuthenticationToken
                .authenticated(usuario, null, usuario.getAuthorities());
 
        when(manager.authenticate(any(Authentication.class))).thenReturn(autenticado);
 
        String body = """
                {"email":"maria@email.com","senha":"123456"}
                """;
 
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Maria Silva"))
                .andExpect(jsonPath("$.email").value("maria@email.com"))
                .andExpect(jsonPath("$.tipoUsuario").value("CLIENTE"))
                .andExpect(jsonPath("$.senha").doesNotExist());
 
        verify(manager).authenticate(any(Authentication.class));
    }
 
    // POST /api/auth/login - credenciais erradas
    @Test
    void naoDeveEfetuarLoginComCredenciaisInvalidas() throws Exception {
        when(manager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Credenciais inválidas"));
 
        String body = """
                {"email":"maria@email.com","senha":"errada"}
                """;
 
        // No MockMvc "standalone" não existe a cadeia do Spring Security que converte
        // essa exceção em 401, então ela chega até o teste.
        assertThrows(Exception.class, () -> mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)));
 
        verify(manager).authenticate(any(Authentication.class));
    }
 
    // POST /api/auth/login - e-mail inválido (validação do LoginRequest)
    @Test
    void deveRetornar400QuandoEmailDoLoginForInvalido() throws Exception {
        String body = """
                {"email":"isso-nao-e-email","senha":"123456"}
                """;
 
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest());
 
        verifyNoInteractions(manager);
    }
 
    // POST /api/auth/logout - com sessão ativa
    @Test
    void deveEfetuarLogoutInvalidandoASessao() throws Exception {
        MockHttpSession session = new MockHttpSession();
 
        mockMvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isNoContent());
 
        assertTrue(session.isInvalid());
    }
 
    // POST /api/auth/logout - sem sessão
    @Test
    void deveEfetuarLogoutMesmoSemSessao() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isNoContent());
    }
}
 
 