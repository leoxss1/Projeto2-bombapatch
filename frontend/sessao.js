// Controle da sessão no cabeçalho: mostra quem está logado e permite sair.
(function () {

    const API_LOGOUT = "http://localhost:8080/api/auth/logout";

    const ROTULOS = {
        ADMIN: "Admin",
        VENDEDOR: "Vendedor",
        CLIENTE: "Cliente"
    };

    function obterUsuarioLogado() {
        try {
            return JSON.parse(sessionStorage.getItem("usuarioLogado"));
        } catch (erro) {
            return null;
        }
    }

    async function sair(botao) {

        botao.disabled = true;
        botao.textContent = "Saindo...";

        try {
            await fetch(API_LOGOUT, {
                method: "POST",
                credentials: "include"
            });
        } catch (erro) {
            // Mesmo sem conseguir falar com o servidor, encerra a sessão local.
            console.error("Erro ao encerrar a sessão no servidor:", erro);
        }

        sessionStorage.removeItem("usuarioLogado");

        window.location.replace("login.html");
    }

    // Mostra no menu apenas o que o perfil do usuário pode acessar.
    function aplicarPermissoesMenu(usuario) {

        const tipo = usuario ? usuario.tipoUsuario : null;

        const linkProdutos = document.getElementById("linkGerenciarProdutos");
        const linkUsuarios = document.getElementById("linkGerenciarUsuarios");

        // Produtos: ADMIN e VENDEDOR
        if (linkProdutos) {
            linkProdutos.style.display =
                (tipo === "ADMIN" || tipo === "VENDEDOR") ? "" : "none";
        }

        // Usuários: somente ADMIN
        if (linkUsuarios) {
            linkUsuarios.style.display = tipo === "ADMIN" ? "" : "none";
        }
    }

    function iniciar() {

        aplicarPermissoesMenu(obterUsuarioLogado());

        const linkEntrar = document.getElementById("linkEntrar");
        const areaUsuario = document.getElementById("areaUsuario");
        const nomeUsuario = document.getElementById("usuarioNome");
        const tipoUsuario = document.getElementById("usuarioTipo");
        const btnSair = document.getElementById("btnSair");

        if (!linkEntrar || !areaUsuario) {
            return;
        }

        const usuario = obterUsuarioLogado();

        if (!usuario || !usuario.nome) {
            linkEntrar.style.display = "";
            areaUsuario.style.display = "none";
            return;
        }

        const primeiroNome = String(usuario.nome).trim().split(" ")[0];

        nomeUsuario.textContent = `Olá, ${primeiroNome}`;
        tipoUsuario.textContent = ROTULOS[usuario.tipoUsuario] || usuario.tipoUsuario || "";

        linkEntrar.style.display = "none";
        areaUsuario.style.display = "flex";

        btnSair.addEventListener("click", () => sair(btnSair));
    }

    document.addEventListener("DOMContentLoaded", iniciar);
})();
