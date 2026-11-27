package projetoIntegrador.prototico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroUsuarioRequest(

        @NotBlank(message = "Informe o nome.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String nome,

        // DDD + número (10 ou 11 dígitos). Aceita com ou sem máscara.
        // Fixo: 8 dígitos começando de 2 a 9. Celular: 9 + 8 dígitos.
        @NotBlank(message = "Informe o telefone.")
        @Pattern(
                regexp = "^\\(?[1-9][1-9]\\)?\\s?(?:9\\d{4}|[2-9]\\d{3})-?\\d{4}$",
                message = "Telefone inválido. Informe DDD + número, ex.: (11) 91234-5678.")
        String telefone,

        @NotBlank(message = "Informe o e-mail.")
        @Size(max = 254, message = "O e-mail deve ter no máximo 254 caracteres.")
        @Pattern(
                regexp = "^[A-Za-z0-9]+(?:[._%+-][A-Za-z0-9]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$",
                message = "E-mail inválido. Use o formato nome@exemplo.com.")
        String email,

        @NotBlank(message = "Informe o endereço.")
        @Size(max = 255, message = "O endereço deve ter no máximo 255 caracteres.")
        String endereco,

        @NotBlank(message = "Informe a senha.")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
                message = "A senha deve conter pelo menos uma letra e um número.")
        String senha) {
}
