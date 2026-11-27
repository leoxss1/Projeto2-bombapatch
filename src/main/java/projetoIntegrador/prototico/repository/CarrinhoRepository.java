package projetoIntegrador.prototico.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import projetoIntegrador.prototico.model.Carrinho;

public interface CarrinhoRepository extends JpaRepository<Carrinho, Long> {

    boolean existsByProduto_Id(Long produtoId);

    List<Carrinho> findByUsuario_Id(Long usuarioId);

    Optional<Carrinho> findByIdAndUsuario_Id(Long id, Long usuarioId);

}
