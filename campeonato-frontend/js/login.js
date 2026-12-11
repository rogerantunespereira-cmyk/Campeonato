// Tela de entrada: login e cadastro
const formLogin = document.getElementById('form-login');
const formCadastro = document.getElementById('form-cadastro');
const mensagem = document.getElementById('mensagem');
const botoesAba = document.querySelectorAll('.abas button');

// Para onde ir depois de entrar (ex.: index.html?voltar=perfil.html)
function destinoDepoisDoLogin() {
  const voltar = parametro('voltar');
  // só aceita páginas do próprio site
  if (voltar && /^[\w-]+\.html(\?.*)?$/.test(voltar)) return voltar;
  return 'corpo.html';
}

function trocarAba(aba) {
  botoesAba.forEach(b => b.classList.toggle('ativa', b.dataset.aba === aba));
  formLogin.classList.toggle('escondido', aba !== 'login');
  formCadastro.classList.toggle('escondido', aba !== 'cadastro');
  esconderMensagem(mensagem);
}

botoesAba.forEach(b => b.addEventListener('click', () => trocarAba(b.dataset.aba)));

formLogin.addEventListener('submit', async e => {
  e.preventDefault();
  const botao = formLogin.querySelector('button');
  const dados = Object.fromEntries(new FormData(formLogin));

  botao.disabled = true;
  esconderMensagem(mensagem);

  try {
    await api('/api/auth/login', {
      method: 'POST',
      body: { email: dados.email.trim(), senha: dados.senha }
    });
    location.href = destinoDepoisDoLogin();
  } catch (erro) {
    mostrarMensagem(mensagem, erro.message);
    botao.disabled = false;
  }
});

formCadastro.addEventListener('submit', async e => {
  e.preventDefault();
  const botao = formCadastro.querySelector('button');
  const dados = Object.fromEntries(new FormData(formCadastro));

  if (dados.senha.length < 8) {
    mostrarMensagem(mensagem, 'A senha deve possuir pelo menos 8 caracteres.');
    return;
  }

  botao.disabled = true;
  esconderMensagem(mensagem);

  try {
    await api('/api/auth/registrar', {
      method: 'POST',
      body: {
        nome: dados.nome.trim(),
        email: dados.email.trim(),
        senha: dados.senha,
        timeFavoritoId: dados.timeFavoritoId ? Number(dados.timeFavoritoId) : null
      }
    });

    // Conta criada: já faz o login direto
    await api('/api/auth/login', {
      method: 'POST',
      body: { email: dados.email.trim(), senha: dados.senha }
    });
    location.href = destinoDepoisDoLogin();
  } catch (erro) {
    mostrarMensagem(mensagem, erro.message);
    botao.disabled = false;
  }
});

document.getElementById('trocar-conta').addEventListener('click', async () => {
  try { await api('/api/auth/logout', { method: 'POST' }); } catch (e) { /* ignora */ }
  location.href = 'index.html';
});

async function iniciar() {
  if (parametro('aba') === 'cadastro') trocarAba('cadastro');

  const usuario = await usuarioAtual();
  if (usuario) {
    document.getElementById('card-acesso').classList.add('escondido');
    document.getElementById('ja-logado').classList.remove('escondido');
    document.getElementById('texto-logado').textContent =
      `Você já entrou como ${usuario.nome}.`;
  }

  try {
    const times = await carregarTimes();
    const select = document.getElementById('select-time');
    times.forEach(t => select.insertAdjacentHTML('beforeend',
      `<option value="${t.id}">${esc(t.nome)}</option>`));
  } catch (e) {
    // sem times, o cadastro funciona sem o time do coração
  }
}

iniciar();
