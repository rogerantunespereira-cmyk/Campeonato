// =========================================================
// Topo das páginas: menu, busca e perfil
// =========================================================
const LINKS_MENU = [
  ['corpo.html', 'Início', 'inicio'],
  ['times.html', 'Times', 'times'],
  ['jogadores.html', 'Jogadores', 'jogadores'],
  ['estadios.html', 'Estádios', 'estadios'],
  ['jogos.html', 'Jogos', 'jogos'],
  ['tabela.html', 'Tabela', 'tabela'],
  ['aovivo.html', 'Ao vivo', 'aovivo']
];

async function montarTopo() {
  const topo = document.getElementById('topo');
  if (!topo) return;

  const pagina = topo.dataset.pagina || '';

  // Variante usada em notícias e podcast (voltar | frase | perfil)
  if (topo.dataset.estilo === 'simples') {
    topo.outerHTML = `
      <div class="topo" id="topo">
        <a href="corpo.html">voltar</a>
        <span>se mantenha por dentro das novidades!</span>
        <div class="lado-direito">${htmlPerfil()}</div>
      </div>`;
  } else {
    const links = LINKS_MENU.map(([href, texto, chave]) =>
      `<a href="${href}" class="${chave === pagina ? 'ativo' : ''}">${texto}</a>`
    ).join('');

    topo.outerHTML = `
      <nav id="topo">
        ${links}
        <div class="lado-direito">
          <div class="busca">
            <input type="search" id="campo-busca" placeholder="Buscar time ou jogador"
                   autocomplete="off" aria-label="Buscar time ou jogador">
            <div class="resultados-busca escondido" id="resultados-busca"></div>
          </div>
          ${htmlPerfil()}
        </div>
      </nav>`;
    ligarBusca();
  }

  await ligarPerfil();
}

function htmlPerfil() {
  return `
    <div style="position:relative">
      <button type="button" class="perfil" id="botao-perfil" aria-label="Perfil">👤</button>
      <div class="menu-perfil escondido" id="menu-perfil"></div>
    </div>`;
}

async function ligarPerfil() {
  const botao = document.getElementById('botao-perfil');
  const menu = document.getElementById('menu-perfil');
  if (!botao) return;

  const usuario = await usuarioAtual();

  if (usuario) {
    botao.textContent = (usuario.nome || '?').trim().charAt(0).toUpperCase();
    botao.classList.add('logado');
    botao.title = usuario.nome;
    menu.innerHTML = `
      <p><strong>${esc(usuario.nome)}</strong><small>${esc(usuario.email)}</small>
        ${usuario.timeFavoritoNome ? `<small>Torce para ${esc(usuario.timeFavoritoNome)}</small>` : ''}</p>
      <a href="perfil.html">Meu perfil</a>
      ${ehAdmin(usuario) ? '<a href="admin.html">Administração</a>' : ''}
      <button type="button" id="botao-sair">Sair</button>`;
    document.getElementById('botao-sair').addEventListener('click', sair);
  } else {
    menu.innerHTML = `
      <p>Você está como visitante.</p>
      <a href="index.html">Entrar</a>
      <a href="index.html?aba=cadastro">Criar conta</a>`;
  }

  botao.addEventListener('click', e => {
    e.stopPropagation();
    menu.classList.toggle('escondido');
  });
  document.addEventListener('click', e => {
    if (!menu.contains(e.target)) menu.classList.add('escondido');
  });
}

// ---------------------------------------------------------
// Busca geral (times e jogadores)
// ---------------------------------------------------------
function ligarBusca() {
  const campo = document.getElementById('campo-busca');
  const caixa = document.getElementById('resultados-busca');
  if (!campo) return;

  let espera;
  let ultimaBusca = 0;

  campo.addEventListener('input', () => {
    clearTimeout(espera);
    const termo = campo.value.trim();

    if (termo.length < 2) {
      caixa.classList.add('escondido');
      return;
    }

    espera = setTimeout(async () => {
      const numero = ++ultimaBusca;
      try {
        const resultados = await api('/api/busca?q=' + encodeURIComponent(termo));
        if (numero !== ultimaBusca) return; // chegou uma busca mais nova

        if (!resultados.length) {
          caixa.innerHTML = '<p>Nada encontrado.</p>';
        } else {
          caixa.innerHTML = resultados.map(r => {
            const link = r.tipo === 'TIME'
              ? `jogadores.html?time=${r.id}`
              : `jogadores.html?jogador=${r.id}`;
            return `<a href="${link}">
                <span class="tipo">${r.tipo === 'TIME' ? 'TIME' : 'JOGADOR'}</span>
                ${esc(r.nome)}
                ${r.detalhe ? `<small>${esc(r.detalhe)}</small>` : ''}
              </a>`;
          }).join('');
        }
      } catch (e) {
        caixa.innerHTML = `<p>${esc(e.message)}</p>`;
      }
      caixa.classList.remove('escondido');
    }, 250);
  });

  campo.addEventListener('keydown', e => {
    if (e.key === 'Escape') caixa.classList.add('escondido');
    if (e.key === 'Enter') {
      const primeiro = caixa.querySelector('a');
      if (primeiro) location.href = primeiro.href;
    }
  });

  document.addEventListener('click', e => {
    if (!caixa.contains(e.target) && e.target !== campo) caixa.classList.add('escondido');
  });
}

document.addEventListener('DOMContentLoaded', montarTopo);
