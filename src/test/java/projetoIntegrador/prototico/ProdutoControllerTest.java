package projetoIntegrador.prototico;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import projetoIntegrador.prototico.controller.ProdutoController;
import projetoIntegrador.prototico.model.Produto;
import projetoIntegrador.prototico.model.TipoProduto;
import projetoIntegrador.prototico.repository.CarrinhoRepository;
import projetoIntegrador.prototico.service.ProdutoService;

@ExtendWith(MockitoExtension.class)
public class ProdutoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProdutoService service;

    @Mock
    private CarrinhoRepository carrinhoRepository;

    @InjectMocks
    private ProdutoController produtoController;

    private Produto produto;

    private static final String BODY_VALIDO = """
            {
              "nome": "Bolo de chocolate",
              "preco": 20.0,
              "descricao": "Bolo caseiro",
              "quantidade": 10,
              "dataValidade": "2099-12-31",
              "tipoProduto": "DOCE",
              "imagem": "https://exemplo.com/bolo.jpg"
            }
            """;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(produtoController).build();

        produto = new Produto(
                "Bolo de chocolate",
                20.0,
                "Bolo caseiro",
                10,
                LocalDate.of(2099, 12, 31),
                TipoProduto.DOCE,
                "https://exemplo.com/bolo.jpg");
        produto.setId(1L);
    }

    // GET /api/produtos
    @Test
    void deveListarTodosOsProdutos() throws Exception {
        when(service.listar()).thenReturn(List.of(produto));

        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Bolo de chocolate"))
                .andExpect(jsonPath("$[0].preco").value(20.0))
                .andExpect(jsonPath("$[0].tipoProduto").value("DOCE"));

        verify(service).listar();
    }

    // GET /api/produtos/{id}
    @Test
    void deveBuscarProdutoPorId() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(produto);

        mockMvc.perform(get("/api/produtos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Bolo de chocolate"))
                .andExpect(jsonPath("$.quantidade").value(10));

        verify(service).buscarPorId(1L);
    }

    @Test
    void deveRetornar404QuandoProdutoNaoExistir() throws Exception {
        when(service.buscarPorId(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado."));

        mockMvc.perform(get("/api/produtos/99"))
                .andExpect(status().isNotFound());
    }

    // POST /api/produtos
    @Test
    void deveCadastrarProduto() throws Exception {
        when(service.cadastrar(any(Produto.class))).thenReturn(produto);

        mockMvc.perform(post("/api/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Bolo de chocolate"));

        verify(service).cadastrar(any(Produto.class));
    }

    @Test
    void deveRetornar400AoCadastrarProdutoSemNome() throws Exception {
        String semNome = """
                {
                  "nome": "",
                  "preco": 20.0,
                  "descricao": "Bolo caseiro",
                  "quantidade": 10,
                  "dataValidade": "2099-12-31",
                  "tipoProduto": "DOCE",
                  "imagem": "https://exemplo.com/bolo.jpg"
                }
                """;

        mockMvc.perform(post("/api/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(semNome))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void deveRetornar400QuandoServiceRejeitarOProduto() throws Exception {
        when(service.cadastrar(any(Produto.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "O preço deve ser maior que zero."));

        mockMvc.perform(post("/api/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY_VALIDO))
                .andExpect(status().isBadRequest());
    }

    // PUT /api/produtos/{id}
    @Test
    void deveAtualizarProduto() throws Exception {
        produto.setNome("Bolo de cenoura");
        produto.setPreco(25.0);

        when(service.atualizar(eq(1L), any(Produto.class))).thenReturn(produto);

        mockMvc.perform(put("/api/produtos/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Bolo de cenoura"))
                .andExpect(jsonPath("$.preco").value(25.0));

        verify(service).atualizar(eq(1L), any(Produto.class));
    }

    @Test
    void deveRetornar404AoAtualizarProdutoInexistente() throws Exception {
        when(service.atualizar(eq(99L), any(Produto.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado."));

        mockMvc.perform(put("/api/produtos/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY_VALIDO))
                .andExpect(status().isNotFound());
    }

    // DELETE /api/produtos/{id}
    @Test
    void deveExcluirProduto() throws Exception {
        mockMvc.perform(delete("/api/produtos/1"))
                .andExpect(status().isNoContent());

        verify(service).excluir(1L);
    }

    @Test
    void deveRetornar404AoExcluirProdutoInexistente() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado."))
                .when(service).excluir(99L);

        mockMvc.perform(delete("/api/produtos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar409AoExcluirProdutoAssociadoACarrinho() throws Exception {
        when(carrinhoRepository.existsByProduto_Id(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/produtos/1"))
                .andExpect(status().isConflict());

        verifyNoInteractions(service);
    }
}
