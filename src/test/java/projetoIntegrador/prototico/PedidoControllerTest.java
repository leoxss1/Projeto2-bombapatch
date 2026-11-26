package projetoIntegrador.prototico;
 
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
 
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
 
import projetoIntegrador.prototico.controller.PedidoController;
import projetoIntegrador.prototico.dto.PedidoRequest;
import projetoIntegrador.prototico.model.ItemPedido;
import projetoIntegrador.prototico.model.Pedido;
import projetoIntegrador.prototico.model.Produto;
import projetoIntegrador.prototico.model.TipoStatusPagamento;
import projetoIntegrador.prototico.model.TipoUsuario;
import projetoIntegrador.prototico.model.Usuario;
import projetoIntegrador.prototico.service.PedidoService;
 
@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {
 
    private MockMvc mockMvc;
 
    @Mock
    private PedidoService service;
 
    @InjectMocks
    private PedidoController pedidoController;
 
    private Pedido pedido;
 
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(pedidoController).build();
 
        Usuario usuario = new Usuario(
                "Maria Silva", "11999999999", "maria@email.com",
                "senha-criptografada", "Rua A, 100", TipoUsuario.CLIENTE);
        usuario.setId(1L);
 
        Produto produto = new Produto();
        produto.setId(1L);
        produto.setNome("Bolo de chocolate");
        produto.setPreco(20.0);
 
        ItemPedido item = new ItemPedido();
        item.setId(1L);
        item.setProduto(produto);
        item.setQuantidade(2);
        item.setPrecoUnitario(new BigDecimal("20.00"));
        item.setSubtotal(new BigDecimal("40.00"));
 
        pedido = new Pedido();
        pedido.setId(1L);
        pedido.setUsuario(usuario);
        pedido.setEnderecoEntrega("Rua A, 100");
        pedido.setValorTotal(new BigDecimal("40.00"));
        pedido.setStatusPagamento(TipoStatusPagamento.PENDENTE);
        pedido.setItens(new ArrayList<>(List.of(item)));
    }
 
    // GET /api/pedidos
    @Test
    void deveListarTodosOsPedidos() throws Exception {
        when(service.listar()).thenReturn(List.of(pedido));
 
        mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].valorTotal").value(40.0))
                .andExpect(jsonPath("$[0].statusPagamento").value("PENDENTE"));
 
        verify(service).listar();
    }
 
    // GET /api/pedidos/{id}
    @Test
    void deveBuscarPedidoPorId() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(pedido);
 
        mockMvc.perform(get("/api/pedidos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.enderecoEntrega").value("Rua A, 100"))
                .andExpect(jsonPath("$.itens[0].quantidade").value(2))
                .andExpect(jsonPath("$.itens[0].produto.nome").value("Bolo de chocolate"));
 
        verify(service).buscarPorId(1L);
    }
 
    @Test
    void deveRetornar404QuandoPedidoNaoExistir() throws Exception {
        when(service.buscarPorId(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado"));
 
        mockMvc.perform(get("/api/pedidos/99"))
                .andExpect(status().isNotFound());
    }
 
    // POST /api/pedidos
    @Test
    void deveCadastrarPedido() throws Exception {
        when(service.cadastrar(any(PedidoRequest.class))).thenReturn(pedido);
 
        String body = """
                {
                  "usuarioId": 1,
                  "enderecoEntrega": "Rua A, 100",
                  "itens": [ { "produtoId": 1, "quantidade": 2 } ]
                }
                """;
 
        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.valorTotal").value(40.0));
 
        // confere se o JSON foi convertido corretamente no PedidoRequest
        ArgumentCaptor<PedidoRequest> captor = ArgumentCaptor.forClass(PedidoRequest.class);
        verify(service).cadastrar(captor.capture());
 
        PedidoRequest enviado = captor.getValue();
        assertEquals(1L, enviado.getUsuarioId());
        assertEquals("Rua A, 100", enviado.getEnderecoEntrega());
        assertEquals(1, enviado.getItens().size());
        assertEquals(1L, enviado.getItens().get(0).getProdutoId());
        assertEquals(2, enviado.getItens().get(0).getQuantidade());
    }
 
    @Test
    void deveRetornar400AoCadastrarPedidoSemItens() throws Exception {
        String body = """
                {"usuarioId":1,"enderecoEntrega":"Rua A, 100","itens":[]}
                """;
 
        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest());
 
        verifyNoInteractions(service);
    }
 
    @Test
    void deveRetornar400AoCadastrarPedidoSemEndereco() throws Exception {
        String body = """
                {"usuarioId":1,"enderecoEntrega":"","itens":[{"produtoId":1,"quantidade":2}]}
                """;
 
        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest());
 
        verifyNoInteractions(service);
    }
 
    // PUT /api/pedidos/{id}/confirmar-pagamento
    @Test
    void deveConfirmarPagamentoDoPedido() throws Exception {
        pedido.setStatusPagamento(TipoStatusPagamento.APROVADO);
        when(service.confirmarPagamento(1L)).thenReturn(pedido);
 
        mockMvc.perform(put("/api/pedidos/1/confirmar-pagamento"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.statusPagamento").value("APROVADO"));
 
        verify(service).confirmarPagamento(1L);
    }
 
    @Test
    void deveRetornar400AoConfirmarPagamentoDePedidoNaoPendente() throws Exception {
        when(service.confirmarPagamento(1L))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este pedido não está pendente"));
 
        mockMvc.perform(put("/api/pedidos/1/confirmar-pagamento"))
                .andExpect(status().isBadRequest());
    }
 
    // DELETE /api/pedidos/{id}
    @Test
    void deveExcluirPedido() throws Exception {
        mockMvc.perform(delete("/api/pedidos/1"))
                .andExpect(status().isNoContent());
 
        verify(service).excluir(1L);
    }
 
    @Test
    void deveRetornar404AoExcluirPedidoInexistente() throws Exception {
        org.mockito.Mockito.doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado"))
                .when(service).excluir(99L);
 
        mockMvc.perform(delete("/api/pedidos/99"))
                .andExpect(status().isNotFound());
    }
}
 
 