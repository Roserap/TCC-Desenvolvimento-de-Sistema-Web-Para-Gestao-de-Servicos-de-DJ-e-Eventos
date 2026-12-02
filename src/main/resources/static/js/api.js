// Camada unica de comunicacao com a API. Todas as telas usam essas funcoes,
// em vez de chamar fetch() diretamente - assim, se algo mudar no back-end
// (ex: como tratamos erro), corrige em um lugar so.

const API_BASE = "/api";

async function chamarApi(caminho, opcoes = {}) {
  const resposta = await fetch(API_BASE + caminho, {
    ...opcoes,
    credentials: "include", // manda o cookie de sessao em toda chamada
    headers: {
      "Content-Type": "application/json",
      ...(opcoes.headers || {}),
    },
  });

  // Tenta ler o corpo mesmo em erro, porque o GlobalExceptionHandler
  // devolve {"erro": "mensagem"} que queremos mostrar na tela.
  let corpo = null;
  const texto = await resposta.text();
  if (texto) {
    try {
      corpo = JSON.parse(texto);
    } catch (e) {
      corpo = null;
    }
  }

  if (!resposta.ok) {
    const mensagem = (corpo && corpo.erro) ? corpo.erro : `Erro ${resposta.status}`;
    const erro = new Error(mensagem);
    erro.status = resposta.status;
    throw erro;
  }

  return corpo;
}

function apiGet(caminho) {
  return chamarApi(caminho, { method: "GET" });
}

function apiPost(caminho, dados) {
  return chamarApi(caminho, { method: "POST", body: JSON.stringify(dados) });
}

function apiPut(caminho, dados) {
  return chamarApi(caminho, { method: "PUT", body: JSON.stringify(dados) });
}

function apiPatch(caminho) {
  return chamarApi(caminho, { method: "PATCH" });
}

// ===== Sessao no navegador (guardamos so o que a tela precisa saber) =====

function salvarSessaoLocal(perfil, dados) {
  sessionStorage.setItem("perfil", perfil);
  sessionStorage.setItem("usuario", JSON.stringify(dados));
}

function obterPerfilLogado() {
  return sessionStorage.getItem("perfil");
}

function obterUsuarioLogado() {
  const bruto = sessionStorage.getItem("usuario");
  return bruto ? JSON.parse(bruto) : null;
}

function encerrarSessaoLocal() {
  sessionStorage.removeItem("perfil");
  sessionStorage.removeItem("usuario");
}

// Protege uma pagina: se nao tiver perfil salvo localmente, manda pro login.
// (Isso e so uma conveniencia de navegacao - a seguranca de verdade e
// sempre validada pelo back-end em cada chamada, nao por isso aqui.)
function exigirLogin(perfilEsperado) {
  const perfil = obterPerfilLogado();
  if (!perfil) {
    window.location.href = "/login.html";
    return false;
  }
  if (perfilEsperado && perfil !== perfilEsperado) {
    window.location.href = "/login.html";
    return false;
  }
  return true;
}

async function sair() {
  try {
    await fetch("/logout", { method: "POST", credentials: "include" });
  } catch (e) {
    // mesmo se falhar a chamada, limpamos o lado do navegador
  }
  encerrarSessaoLocal();
  window.location.href = "/login.html";
}