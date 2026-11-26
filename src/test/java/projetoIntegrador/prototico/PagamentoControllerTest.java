package projetoIntegrador.prototico;
 
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
 
import java.math.BigDecimal;
import java.util.List;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
 
import projetoIntegrador.prototico.controller.PagamentoController;
import projetoIntegrador.prototico.model.Pagamento;
import projetoIntegrador.prototico.model.Pedido;
import projetoIntegrador.prototico.model.TipoPagamento;
import projetoIntegrador.prototico.model.TipoStatusPagamento;
import projetoIntegrador.prototico.service.PagamentoService;
 
@ExtendWith(MockitoExtension.class)
class PagamentoControllerTest {
 
    private MockMvc mockMvc;
 
    @Mock
    private PagamentoService service;
 
    @InjectMocks
    private PagamentoController pagamentoController;
 
    private Pedido pedido;
    private Pagamento pagamento;
 
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(pagamentoController).build();
 
        pedido = new Pedido();
        pedido.setId(1L);
 
        pagamento = new Pagamento(pedido, new BigDecimal("50.00"), TipoPagamento.PIX);
        // Pagamento não tem setId(), então o id é definido por reflexão
        ReflectionTestUtils.setField(pagamento, "id", 1L);
    }
 
    // GET /api/pagamentos
    @Test
    void deveListarTodosOsPagamentos() throws Exception {
        when(service.listar()).thenReturn(List.of(pagamento));
 
        mockMvc.perform(get("/api/pagamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].valor").value(50.0))
                .andExpect(jsonPath("$[0].tipoPagamento").value("PIX"))
                .andExpect(jsonPath("$[0].status").value("PENDENTE"));
 
        verify(service).listar();
    }
 
    // GET /api/pagamentos/{id}
    @Test
    void deveBuscarPagamentoPorId() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(pagamento);
 
        mockMvc.perform(get("/api/pagamentos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.valor").value(50.0))
                .andExpect(jsonPath("$.pedido.id").value(1));
 
        verify(service).buscarPorId(1L);
    }
 
    // GET /api/pagamentos/pedido/{pedidoId}
    @Test
    void deveBuscarPagamentoPorPedido() throws Exception {
        when(service.buscarPorPedido(1L)).thenReturn(pagamento);
 
        mockMvc.perform(get("/api/pagamentos/pedido/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.pedido.id").value(1));
 
        verify(service).buscarPorPedido(1L);
    }
 
    // POST /api/pagamentos
    @Test
    void deveCadastrarPagamento() throws Exception {
        when(service.cadastrar(any(Pagamento.class))).thenReturn(pagamento);
 
        String body = """
                {"pedido":{"id":1},"valor":50.00,"tipoPagamento":"PIX","status":"PENDENTE"}
                """;
 
        mockMvc.perform(post("/api/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk()) // o controller não usa @ResponseStatus(CREATED)
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.valor").value(50.0))
                .andExpect(jsonPath("$.tipoPagamento").value("PIX"));
 
        verify(service).cadastrar(any(Pagamento.class));
    }
 
    // PUT /api/pagamentos/{id}
    @Test
    void deveAtualizarPagamentoPorId() throws Exception {
        Pagamento atualizado = new Pagamento(pedido, new BigDecimal("80.00"), TipoPagamento.CARTAO_CREDITO);
        ReflectionTestUtils.setField(atualizado, "id", 1L);
        atualizado.setStatus(TipoStatusPagamento.APROVADO);
 
        when(service.atualizar(eq(1L), any(Pagamento.class))).thenReturn(atualizado);
 
        String body = """
                {"valor":80.00,"tipoPagamento":"CARTAO_CREDITO","status":"APROVADO"}
                """;
 
        mockMvc.perform(put("/api/pagamentos/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.valor").value(80.0))
                .andExpect(jsonPath("$.tipoPagamento").value("CARTAO_CREDITO"))
                .andExpect(jsonPath("$.status").value("APROVADO"));
 
        verify(service).atualizar(eq(1L), any(Pagamento.class));
    }
 
    // DELETE /api/pagamentos/{id}
    @Test
    void deveExcluirPagamentoPorId() throws Exception {
        mockMvc.perform(delete("/api/pagamentos/1"))
                .andExpect(status().isOk()); // método void sem @ResponseStatus devolve 200
 
        verify(service).excluir(1L);
    }
}
 
 