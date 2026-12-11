// Elencos: todos os jogadores ou só os de um time
const ORDEM_POSICOES = ['goleiro', 'zagueiro', 'lateral', 'volante', 'meia', 'meio-campo', 'atacante'];

const filtroTime = document.getElementById('filtro-time');
const filtroNome = document.getElementById('filtro-nome');
const lista = document.getElementById('lista-jogadores');
const titulo = document.getElementById('titulo');

let jogadores = [];
let times = [];
let destaqueId = null;

function ordemPosicao(posicao) {
  const p = (posicao || '').toLowerCase();
  const i = ORDEM_POSICOES.findIndex(o => p.startsWith(o));
  return i === -1 ? ORDEM_POSICOES.length : i;
}

function normalizar(texto) {
  return (texto || '').normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase();
}

function linhaJogador(j) {
  const idade = calcularIdade(j.dataNascimento);
  const time = j.time || {};
  return `
    <div class="linha ${j.id === destaqueId ? 'destaque' : ''}" id="jogador-${j.id}">
      <span class="camisa">${j.numeroCamisa ?? '–'}</span>
      <div>
        <div class="nome">${esc(j.nome)}</div>
        <div class="detalhe">${esc(j.posicao || '')}${idade !== null ? ` · ${idade} anos` : ''}</div>
      </div>
      <div class="direita-linha">${escudo(time.sigla, time.nome)} ${esc(time.sigla || '')}</div>
    </div>`;
}

function desenhar() {
  const timeId = filtroTime.value ? Number(filtroTime.value) : null;
  const termo = normalizar(filtroNome.value.trim());

  let filtrados = jogadores.filter(j =>
    (!timeId || (j.time && j.time.id === timeId)) &&
    (!termo || normalizar(j.nome).includes(termo))
  );

  const time = times.find(t => t.id === timeId);
  titulo.textContent = time ? time.nome : 'Jogadores';
  document.title = time ? `Elenco - ${time.nome}` : 'Jogadores';

  if (!filtrados.length) {
    lista.innerHTML = '<p class="vazio">Nenhum jogador encontrado.</p>';
    return;
  }

  if (timeId) {
    // Elenco de um time: agrupa por posição
    filtrados.sort((a, b) =>
      ordemPosicao(a.posicao) - ordemPosicao(b.posicao) ||
      (a.numeroCamisa ?? 999) - (b.numeroCamisa ?? 999));

    const grupos = {};
    filtrados.forEach(j => {
      const chave = j.posicao || 'Sem posição';
      (grupos[chave] = grupos[chave] || []).push(j);
    });

    lista.innerHTML = Object.entries(grupos).map(([posicao, js]) =>
      `<h2>${esc(posicao)}</h2>${js.map(linhaJogador).join('')}`
    ).join('');
  } else {
    lista.innerHTML = filtrados.map(linhaJogador).join('');
  }

  if (destaqueId) {
    const el = document.getElementById('jogador-' + destaqueId);
    if (el) el.scrollIntoView({ block: 'center' });
  }
}

async function carregar() {
  try {
    [jogadores, times] = await Promise.all([api('/api/jogadores'), carregarTimes()]);

    times.forEach(t => filtroTime.insertAdjacentHTML('beforeend',
      `<option value="${t.id}">${esc(t.nome)}</option>`));

    const timeParam = parametro('time');
    const jogadorParam = parametro('jogador');

    if (jogadorParam) {
      destaqueId = Number(jogadorParam);
      const jogador = jogadores.find(j => j.id === destaqueId);
      if (jogador && jogador.time) filtroTime.value = jogador.time.id;
    } else if (timeParam) {
      filtroTime.value = timeParam;
    }

    desenhar();
  } catch (e) {
    lista.innerHTML = blocoErro(e);
  }
}

filtroTime.addEventListener('change', () => {
  destaqueId = null;
  const url = new URL(location.href);
  url.search = filtroTime.value ? '?time=' + filtroTime.value : '';
  history.replaceState(null, '', url);
  desenhar();
});
filtroNome.addEventListener('input', desenhar);

carregar();
