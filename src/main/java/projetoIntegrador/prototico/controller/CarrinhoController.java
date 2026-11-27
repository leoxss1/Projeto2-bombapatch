package projetoIntegrador.prototico.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import projetoIntegrador.prototico.model.Carrinho;
import projetoIntegrador.prototico.model.Produto;
import projetoIntegrador.prototico.model.Usuario;
import projetoIntegrador.prototico.repository.CarrinhoRepository;
import projetoIntegrador.prototico.repository.ProdutoRepository;

@RestController
@RequestMapping("/api/carrinho")
@CrossOrigin(
    origins = {
        "http://localhost:5500",
        "http://127.0.0.1:5500"
    },
    allowCredentials = "true"
)
public class CarrinhoController {

    private final CarrinhoRepository carrinhoRepository;
    private final ProdutoRepository produtoRepository;

    public CarrinhoController(
            CarrinhoRepository carrinhoRepository,
            ProdutoRepository produtoRepository) {

        this.carrinhoRepository = carrinhoRepository;
        this.produtoRepository = produtoRepository;
    }

    @GetMapping
    public List<Carrinho> listar(@AuthenticationPrincipal Usuario logado) {
        return carrinhoRepository.findByUsuario_Id(exigirLogado(logado).getId());
    }

    @GetMapping("/{id}")
    public Carrinho buscarPorId(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario logado) {

        return buscarItemDoUsuario(id, logado);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Carrinho criar(
            @RequestBody @Valid Carrinho carrinho,
            @AuthenticationPrincipal Usuario logado) {

        exigirLogado(logado);

        if (carrinho.getProduto() == null ||
                carrinho.getProduto().getId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Produto não informado."
            );
        }

        Produto produto = produtoRepository
                .findById(carrinho.getProduto().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Produto não encontrado."
                ));

        if (carrinho.getQuantidade() > produto.getQuantidade()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantidade maior que o estoque disponível."
            );
        }

        carrinho.setId(null);
        carrinho.setUsuario(logado);
        carrinho.setProduto(produto);
        carrinho.setPrecoUni(produto.getPreco());
        carrinho.setSubTotal(
                produto.getPreco() * carrinho.getQuantidade()
        );

        return carrinhoRepository.save(carrinho);
    }

    @PutMapping("/{id}")
    public Carrinho atualizar(
            @PathVariable Long id,
            @RequestBody @Valid Carrinho carrinho,
            @AuthenticationPrincipal Usuario logado) {

        Carrinho existente = buscarItemDoUsuario(id, logado);

        if (carrinho.getQuantidade() < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A quantidade deve ser maior que zero."
            );
        }

        Produto produto = produtoRepository
                .findById(existente.getProduto().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Produto não encontrado."
                ));

        if (carrinho.getQuantidade() > produto.getQuantidade()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantidade maior que o estoque disponível."
            );
        }

        existente.setProduto(produto);
        existente.setQuantidade(carrinho.getQuantidade());
        existente.setPrecoUni(produto.getPreco());
        existente.setSubTotal(
                produto.getPreco() * carrinho.getQuantidade()
        );

        return carrinhoRepository.save(existente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario logado) {

        Carrinho item = buscarItemDoUsuario(id, logado);

        carrinhoRepository.delete(item);

        return ResponseEntity.noContent().build();
    }

    // Garante que existe um usuário autenticado.
    private Usuario exigirLogado(Usuario logado) {

        if (logado == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não autenticado."
            );
        }

        return logado;
    }

    // Busca um item somente se ele pertencer ao usuário logado.
    // Item de outro usuário é tratado como inexistente (404).
    private Carrinho buscarItemDoUsuario(Long id, Usuario logado) {

        return carrinhoRepository
                .findByIdAndUsuario_Id(id, exigirLogado(logado).getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Item não encontrado."
                ));
    }
}
