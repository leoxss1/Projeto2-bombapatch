package projetoIntegrador.prototico;
 
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
 
import java.util.List;
import java.util.Optional;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
 
import projetoIntegrador.prototico.controller.CarrinhoController;
import projetoIntegrador.prototico.model.Carrinho;
import projetoIntegrador.prototico.model.Produto;
import projetoIntegrador.prototico.repository.CarrinhoRepository;
import projetoIntegrador.prototico.repository.ProdutoRepository;
 
@ExtendWith(MockitoExtension.class)
class CarrinhoControllerTest {
 
    private MockMvc mockMvc;
 
    @Mock
    private CarrinhoRepository carrinhoRepository;
 
    @Mock
    private ProdutoRepository produtoRepository;
 
    @InjectMocks
    private CarrinhoController carrinhoController;
 
    private Produto produto;
    private Carrinho carrinho;
 
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(carrinhoController).build();
 
        produto = new Produto();
        produto.setId(1L);
        produto.setNome("Bolo de chocolate");
        produto.setPreco(20.0);
        produto.setQuantidade(10);
 
        carrinho = new Carrinho();
        carrinho.setId(1L);
        carrinho.setProduto(produto);
        carrinho.setQuantidade(2);
        carrinho.setPrecoUni(20.0);
        carrinho.setSubTotal(40.0);
    }
 
    // O Carrinho tem @NotNull em precoUni e subTotal, então o JSON precisa enviá-los
    private String corpo(Long produtoId, int quantidade) {
        return """
                {"produto":{"id":%d},"quantidade":%d,"precoUni":20.0,"subTotal":40.0}
                """.formatted(produtoId, quantidade);
    }
 
    // GET /api/carrinho
    @Test
    void deveListarTodosOsItensDoCarrinho() throws Exception {
        when(carrinhoRepository.findAll()).thenReturn(List.of(carrinho));
 
        mockMvc.perform(get("/api/carrinho"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].quantidade").value(2))
                .andExpect(jsonPath("$[0].subTotal").value(40.0));
 
        verify(carrinhoRepository).findAll();
    }
 
    // GET /api/carrinho/{id}
    @Test
    void deveBuscarItemPorId() throws Exception {
        when(carrinhoRepository.findById(1L)).thenReturn(Optional.of(carrinho));
 
        mockMvc.perform(get("/api/carrinho/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.quantidade").value(2))
                .andExpect(jsonPath("$.produto.nome").value("Bolo de chocolate"));
 
        verify(carrinhoRepository).findById(1L);
    }
 
    @Test
    void deveRetornar404QuandoItemNaoExistirNaBusca() throws Exception {
        when(carrinhoRepository.findById(99L)).thenReturn(Optional.empty());
 
        mockMvc.perform(get("/api/carrinho/99"))
                .andExpect(status().isNotFound());
    }
 
    // POST /api/carrinho
    @Test
    void deveCriarItemNoCarrinho() throws Exception {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(carrinhoRepository.save(any(Carrinho.class))).then(returnsFirstArg());
 
        mockMvc.perform(post("/api/carrinho")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo(1L, 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantidade").value(2))
                .andExpect(jsonPath("$.precoUni").value(20.0))
                .andExpect(jsonPath("$.subTotal").value(40.0))
                .andExpect(jsonPath("$.produto.nome").value("Bolo de chocolate"));
 
        verify(carrinhoRepository).save(any(Carrinho.class));
    }
 
    @Test
    void deveRetornar400AoCriarItemSemProduto() throws Exception {
        String semProduto = """
                {"quantidade":2,"precoUni":20.0,"subTotal":40.0}
                """;
 
        mockMvc.perform(post("/api/carrinho")
                .contentType(MediaType.APPLICATION_JSON)
                .content(semProduto))
                .andExpect(status().isBadRequest());
 
        verify(carrinhoRepository, never()).save(any(Carrinho.class));
    }
 
    @Test
    void deveRetornar404AoCriarItemComProdutoInexistente() throws Exception {
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());
 
        mockMvc.perform(post("/api/carrinho")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo(99L, 2)))
                .andExpect(status().isNotFound());
 
        verify(carrinhoRepository, never()).save(any(Carrinho.class));
    }
 
    @Test
    void deveRetornar400AoCriarItemComQuantidadeMaiorQueOEstoque() throws Exception {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto)); // estoque = 10
 
        mockMvc.perform(post("/api/carrinho")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo(1L, 11)))
                .andExpect(status().isBadRequest());
 
        verify(carrinhoRepository, never()).save(any(Carrinho.class));
    }
 
    // PUT /api/carrinho/{id}
    @Test
    void deveAtualizarItemDoCarrinho() throws Exception {
        when(carrinhoRepository.findById(1L)).thenReturn(Optional.of(carrinho));
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(carrinhoRepository.save(any(Carrinho.class))).then(returnsFirstArg());
 
        mockMvc.perform(put("/api/carrinho/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo(1L, 3)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.quantidade").value(3))
                .andExpect(jsonPath("$.subTotal").value(60.0));
 
        verify(carrinhoRepository).save(any(Carrinho.class));
    }
 
    @Test
    void deveRetornar404AoAtualizarItemInexistente() throws Exception {
        when(carrinhoRepository.findById(99L)).thenReturn(Optional.empty());
 
        mockMvc.perform(put("/api/carrinho/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo(1L, 3)))
                .andExpect(status().isNotFound());
 
        verify(carrinhoRepository, never()).save(any(Carrinho.class));
    }
 
    @Test
    void deveRetornar400AoAtualizarComQuantidadeZero() throws Exception {
        mockMvc.perform(put("/api/carrinho/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo(1L, 0)))
                .andExpect(status().isBadRequest());
 
        verify(carrinhoRepository, never()).save(any(Carrinho.class));
    }
 
    @Test
    void deveRetornar400AoAtualizarComQuantidadeMaiorQueOEstoque() throws Exception {
        when(carrinhoRepository.findById(1L)).thenReturn(Optional.of(carrinho));
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto)); // estoque = 10
 
        mockMvc.perform(put("/api/carrinho/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo(1L, 11)))
                .andExpect(status().isBadRequest());
 
        verify(carrinhoRepository, never()).save(any(Carrinho.class));
    }
 
    // DELETE /api/carrinho/{id}
    @Test
    void deveExcluirItemDoCarrinho() throws Exception {
        when(carrinhoRepository.existsById(1L)).thenReturn(true);
 
        mockMvc.perform(delete("/api/carrinho/1"))
                .andExpect(status().isNoContent());
 
        verify(carrinhoRepository).deleteById(1L);
    }
 
    @Test
    void deveRetornar404AoExcluirItemInexistente() throws Exception {
        when(carrinhoRepository.existsById(99L)).thenReturn(false);
 
        mockMvc.perform(delete("/api/carrinho/99"))
                .andExpect(status().isNotFound());
 
        verify(carrinhoRepository, never()).deleteById(any());
    }
}
 
 