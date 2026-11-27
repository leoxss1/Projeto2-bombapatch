const formulario = document.getElementById("cadastroForm");

const campoNome = document.getElementById("nome");
const campoTelefone = document.getElementById("telefone");
const campoEmail = document.getElementById("email");
const campoEndereco = document.getElementById("endereco");
const campoSenha = document.getElementById("senha");
const campoConfirmarSenha = document.getElementById("confirmarSenha");

// Regras (devem ficar iguais às do backend: CadastroUsuarioRequest)
const REGEX_EMAIL = /^[A-Za-z0-9]+(?:[._%+-][A-Za-z0-9]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\.)+[A-Za-z]{2,}$/;
const EMAIL_MAX = 254;
const SENHA_MIN = 8;
const SENHA_MAX = 72;

// Aplica a máscara (00) 00000-0000 enquanto a pessoa digita.
function formatarTelefone(valor) {

    const d = valor.replace(/\D/g, "").slice(0, 11);

    if (d.length === 0) return "";
    if (d.length <= 2) return `(${d}`;
    if (d.length <= 6) return `(${d.slice(0, 2)}) ${d.slice(2)}`;
    if (d.length <= 10) return `(${d.slice(0, 2)}) ${d.slice(2, 6)}-${d.slice(6)}`;

    return `(${d.slice(0, 2)}) ${d.slice(2, 7)}-${d.slice(7)}`;
}

campoTelefone.addEventListener("input", () => {
    campoTelefone.value = formatarTelefone(campoTelefone.value);
});

// Telefone: DDD + número, 10 dígitos (fixo) ou 11 dígitos (celular com 9).
function telefoneValido(valor) {

    const d = valor.replace(/\D/g, "");

    if (!/^[1-9][1-9]/.test(d)) return false;

    if (d.length === 11) return d[2] === "9";
    if (d.length === 10) return /[2-9]/.test(d[2]);

    return false;
}

// Mostra a mensagem de erro no próprio campo (balão do navegador).
function mostrarErro(campo, mensagem) {
    campo.setCustomValidity(mensagem);
    campo.reportValidity();
    campo.focus();
}

// Limpa a mensagem de erro assim que a pessoa volta a digitar.
[campoNome, campoTelefone, campoEmail, campoEndereco, campoSenha, campoConfirmarSenha]
    .forEach(campo => campo.addEventListener("input", () => campo.setCustomValidity("")));

// Valida todos os campos. Retorna true se estiver tudo certo.
function validarFormulario() {

    const nome = campoNome.value.trim();
    const telefone = campoTelefone.value.trim();
    const email = campoEmail.value.trim();
    const endereco = campoEndereco.value.trim();
    const senha = campoSenha.value;
    const confirmarSenha = campoConfirmarSenha.value;

    if (!nome) {
        mostrarErro(campoNome, "Informe o seu nome completo.");
        return false;
    }

    if (!telefone) {
        mostrarErro(campoTelefone, "Informe o telefone.");
        return false;
    }

    if (!telefoneValido(telefone)) {
        mostrarErro(campoTelefone,
            "Telefone inválido. Informe o DDD + número, ex.: (11) 91234-5678.");
        return false;
    }

    if (!email) {
        mostrarErro(campoEmail, "Informe o e-mail.");
        return false;
    }

    if (email.length > EMAIL_MAX || !REGEX_EMAIL.test(email)) {
        mostrarErro(campoEmail, "E-mail inválido. Use o formato nome@exemplo.com.");
        return false;
    }

    if (!endereco) {
        mostrarErro(campoEndereco, "Informe o endereço.");
        return false;
    }

    if (senha.length < SENHA_MIN) {
        mostrarErro(campoSenha, `A senha deve ter pelo menos ${SENHA_MIN} caracteres.`);
        return false;
    }

    if (senha.length > SENHA_MAX) {
        mostrarErro(campoSenha, `A senha deve ter no máximo ${SENHA_MAX} caracteres.`);
        return false;
    }

    if (!/[A-Za-z]/.test(senha) || !/\d/.test(senha)) {
        mostrarErro(campoSenha, "A senha deve conter pelo menos uma letra e um número.");
        return false;
    }

    if (senha !== confirmarSenha) {
        mostrarErro(campoConfirmarSenha, "As senhas não coincidem!");
        return false;
    }

    return true;
}

formulario.addEventListener("submit", async function(event) {

    event.preventDefault();

    if (!validarFormulario()) {
        return;
    }

    // Montando o objeto para enviar ao Spring Boot
    const usuario = {
        nome: campoNome.value.trim(),
        telefone: campoTelefone.value.trim(),
        email: campoEmail.value.trim().toLowerCase(),
        endereco: campoEndereco.value.trim(),
        senha: campoSenha.value
    };

    try {

        // Enviando os dados para o backend
        const resposta = await fetch("http://localhost:8080/api/usuarios", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(usuario)

        });

        if (resposta.ok) {

            const texto = await resposta.text();
            const dados = texto ? JSON.parse(texto) : null;

            alert("Usuário cadastrado com sucesso!");

            console.log("Usuário salvo:", dados);

            formulario.reset();

        } else {

            const erro = await resposta.text();

            if (resposta.status === 409) {
                mostrarErro(campoEmail, "Este e-mail já está cadastrado.");
            } else {
                alert("Erro ao cadastrar usuário: " + (erro || "tente novamente."));
            }

            console.error("Erro:", erro);

        }

    } catch (erro) {

        console.error("Erro na comunicação com o servidor:", erro);

        alert("Não foi possível conectar ao servidor. Verifique se o Spring Boot está rodando.");

    }

});
