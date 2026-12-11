// =========================================================
// Área administrativa
// =========================================================
let times = [];
let jogadores = [];
let partidas = [];
let rodadaAdmin = null;

// ---------------------------------------------------------
// Abas
// ---------------------------------------------------------
const botoesAbas = document.querySelectorAll('.abas-admin button');
const secoes = document.querySelectorAll('[data-secao]');

function abrirAba(nome) {
  botoesAbas.forEach(b => b.classList.toggle('ativa', b.dataset.aba === nome));
  secoes.forEach(s => s.classList.toggle('escondido', s.dataset.secao !== nome));
  history.replaceState(null, '', '#' + nome);
}

botoesAbas.forEach(b => b.addEventListener('click', () => abrirAba(b.dataset.aba)));

function preencherSelectTimes(select) {
  times.forEach(t => select.insertAdjacentHTML('beforeend',
    `<option value="${t.id}">${esc(t.nome)}</option>`));
}

function siglaDoTime(id) {
  const t = times.find(x => x.id === id);
  return t ? t.sigla : '';
}

// =========================================================
// PARTIDAS
// =========================================================
const listaPartidas = document.getElementById('lista-partidas');
const barraRodadasAdmin = document.getElementById('rodadas-admin');

async function carregarPartidas() {
  try {
    partidas = await api('/api/partidas');
    if (rodadaAdmin === null) rodadaAdmin = rodadaAtual(partidas);
    desenharPartidas();
  } catch (e) {
    listaPartidas.innerHTML = blocoErro(e);
  }
}

function desenharPartidas() {
  if (!partidas.length) {
    barraRodadasAdmin.innerHTML = '';
    listaPartidas.innerHTML =
      '<p class="vazio">Nenhuma partida. Gere o calendário na aba Campeonato.</p>';
    return;
  }

  const numeros = [...new Set(partidas.map(p => p.rodada))].sort((a, b) => a - b);
  barraRodadasAdmin.innerHTML = numeros.map(n => {
    const pendentes = partidas.some(p => p.rodada === n && p.status !== 'FINALIZADA');
    return `<button type="button" data-rodada="${n}" class="${n === rodadaAdmin ? 'ativa' : ''}"
              title="${pendentes ? 'Tem jogos pendentes' : 'Rodada encerrada'}">${n}ª${pendentes ? '' : ' ✓'}</button>`;
  }).join('');

  const daRodada = partidas.filter(p => p.rodada === rodadaAdmin);

  listaPartidas.innerHTML = daRodada.map(p => {
    const temPlacar = p.golsMandante !== null && p.golsMandante !== undefined;
    const finalizada = p.status === 'FINALIZADA';
    return `
      <div class="item-admin">
        <div class="time-cel">${escudo(siglaDoTime(p.idTimeMandante), p.timeMandante)}${escudo(siglaDoTime(p.idTimeVisitante), p.timeVisitante)}</div>
        <div class="info">
          <strong>${esc(p.timeMandante)} ${temPlacar ? `${p.golsMandante} x ${p.golsVisitante}` : 'x'} ${esc(p.timeVisitante)}</strong>
          <small>${formatarDataHora(p.dataHora)} · ${esc(p.estadio || '')}</small>
        </div>
        <span class="status ${esc(p.status)}">${nomeStatus(p.status)}</span>
        <div class="botoes">
          ${finalizada ? '' : `<button type="button" class="botao-sec" data-finalizar="${p.id}">Finalizar</button>`}
        </div>
      </div>`;
  }).join('');
}

barraRodadasAdmin.addEventListener('click', e => {
  const botao = e.target.closest('button');
  if (!botao) return;
  rodadaAdmin = Number(botao.dataset.rodada);
  desenharPartidas();
});

listaPartidas.addEventListener('click', e => {
  const botao = e.target.closest('[data-finalizar]');
  if (botao) abrirModalFinalizar(Number(botao.dataset.finalizar));
});

// ---------------------------------------------------------
// Modal de finalizar partida
// ---------------------------------------------------------
const modal = document.getElementById('modal-finalizar');
const linhasGols = document.getElementById('linhas-gols');
const placarPrevia = document.getElementById('placar-previa');
const msgFinalizar = document.getElementById('msg-finalizar');
let partidaEmEdicao = null;

function opcoesJogadores(partida) {
  const grupo = (timeId, nome) => {
    const elenco = jogadores
      .filter(j => j.time && j.time.id === timeId)
      .sort((a, b) => (a.numeroCamisa ?? 99) - (b.numeroCamisa ?? 99));
    return `<optgroup label="${esc(nome)}">${elenco.map(j =>
      `<option value="${j.id}" data-time="${timeId}">${j.numeroCamisa ?? ''} - ${esc(j.nome)}</option>`
    ).join('')}</optgroup>`;
  };
  return '<option value="">quem fez o gol?</option>' +
    grupo(partida.idTimeMandante, partida.timeMandante) +
    grupo(partida.idTimeVisitante, partida.timeVisitante);
}

function adicionarLinhaGol() {
  const linha = document.createElement('div');
  linha.className = 'linha-gol';
  linha.innerHTML = `
    <select class="gol-jogador" aria-label="Jogador">${opcoesJogadores(partidaEmEdicao)}</select>
    <input type="number" class="gol-minuto" min="1" max="120" placeholder="min" aria-label="Minuto">
    <input type="number" class="gol-acrescimos" min="0" max="30" placeholder="+acr." aria-label="Acréscimos">
    <label><input type="checkbox" class="gol-contra"> contra</label>
    <button type="button" class="botao-sec botao-perigo remover" aria-label="Remover gol">✕</button>`;
  linhasGols.appendChild(linha);
  linha.querySelector('select').focus();
  atualizarPrevia();
}

function lerGols() {
  return [...linhasGols.querySelectorAll('.linha-gol')].map(linha => {
    const select = linha.querySelector('.gol-jogador');
    const opcao = select.selectedOptions[0];
    const acrescimos = linha.querySelector('.gol-acrescimos').value;
    return {
      jogadorId: select.value ? Number(select.value) : null,
      timeId: opcao && opcao.dataset.time ? Number(opcao.dataset.time) : null,
      minuto: linha.querySelector('.gol-minuto').value ? Number(linha.querySelector('.gol-minuto').value) : null,
      acrescimos: acrescimos === '' ? null : Number(acrescimos),
      golContra: linha.querySelector('.gol-contra').checked
    };
  });
}

function atualizarPrevia() {
  let m = 0, v = 0;
  lerGols().forEach(g => {
    if (!g.timeId) return;
    const doMandante = g.timeId === partidaEmEdicao.idTimeMandante;
    if (doMandante !== g.golContra) m++; else v++;
  });
  placarPrevia.textContent =
    `${partidaEmEdicao.timeMandante} ${m} x ${v} ${partidaEmEdicao.timeVisitante}`;
}

function abrirModalFinalizar(id) {
  partidaEmEdicao = partidas.find(p => p.id === id);
  if (!partidaEmEdicao) return;

  document.getElementById('info-modal').textContent =
    `Rodada ${partidaEmEdicao.rodada} · ${formatarDataHora(partidaEmEdicao.dataHora)}. ` +
    'Adicione um gol por linha. Sem gols, a partida termina 0 x 0.';
  linhasGols.innerHTML = '';
  esconderMensagem(msgFinalizar);
  atualizarPrevia();
  modal.classList.remove('escondido');
}

function fecharModal() {
  modal.classList.add('escondido');
  partidaEmEdicao = null;
}

linhasGols.addEventListener('input', atualizarPrevia);
linhasGols.addEventListener('change', atualizarPrevia);
linhasGols.addEventListener('click', e => {
  if (e.target.closest('.remover')) {
    e.target.closest('.linha-gol').remove();
    atualizarPrevia();
  }
});

document.getElementById('adicionar-gol').addEventListener('click', adicionarLinhaGol);
document.getElementById('cancelar-finalizar').addEventListener('click', fecharModal);
modal.addEventListener('click', e => { if (e.target === modal) fecharModal(); });
document.addEventListener('keydown', e => {
  if (e.key === 'Escape' && !modal.classList.contains('escondido')) fecharModal();
});

document.getElementById('confirmar-finalizar').addEventListener('click', async () => {
  const gols = lerGols();

  const incompleto = gols.find(g => !g.jogadorId || !g.minuto);
  if (incompleto) {
    mostrarMensagem(msgFinalizar, 'Preencha o jogador e o minuto de todos os gols.');
    return;
  }

  const confirmar = window.confirm(
    `Confirmar o resultado: ${placarPrevia.textContent}?\nDepois de finalizada, a partida não pode ser alterada.`);
  if (!confirmar) return;

  const botao = document.getElementById('confirmar-finalizar');
  botao.disabled = true;
  try {
    await api(`/api/partidas/${partidaEmEdicao.id}/finalizar`, {
      method: 'POST',
      body: {
        gols: gols.map(g => ({
          jogadorId: g.jogadorId,
          minuto: g.minuto,
          acrescimos: g.acrescimos,
          golContra: g.golContra
        }))
      }
    });
    fecharModal();
    await carregarPartidas();
  } catch (erro) {
    mostrarMensagem(msgFinalizar, erro.message);
  } finally {
    botao.disabled = false;
  }
});

// =========================================================
// JOGADORES
// =========================================================
const listaJogadores = document.getElementById('lista-jogadores');
const filtroTimeJogadores = document.getElementById('filtro-time-jogadores');
const formJogador = document.getElementById('form-jogador');
const msgJogador = document.getElementById('msg-jogador');

async function carregarJogadores() {
  try {
    jogadores = await api('/api/jogadores');
    desenharJogadores();
  } catch (e) {
    listaJogadores.innerHTML = blocoErro(e);
  }
}

function desenharJogadores() {
  const timeId = filtroTimeJogadores.value ? Number(filtroTimeJogadores.value) : null;
  const filtrados = jogadores.filter(j => !timeId || (j.time && j.time.id === timeId));

  listaJogadores.innerHTML = filtrados.length ? filtrados.map(j => `
    <div class="item-admin">
      <span class="time-cel">${escudo(j.time && j.time.sigla, j.time && j.time.nome)}</span>
      <div class="info">
        <strong>${j.numeroCamisa ?? ''} - ${esc(j.nome)}</strong>
        <small>${esc(j.posicao || '')} · ${esc(j.time ? j.time.nome : '')}</small>
      </div>
      <div class="botoes">
        <button type="button" class="botao-sec" data-editar-jogador="${j.id}">Editar</button>
        <button type="button" class="botao-sec botao-perigo" data-excluir-jogador="${j.id}">Excluir</button>
      </div>
    </div>`).join('') : '<p class="vazio">Nenhum jogador.</p>';
}

function limparFormJogador() {
  formJogador.reset();
  formJogador.elements.id.value = '';
  if (filtroTimeJogadores.value) formJogador.elements.timeId.value = filtroTimeJogadores.value;
  document.getElementById('titulo-form-jogador').textContent = 'Novo jogador';
  esconderMensagem(msgJogador);
}

function editarJogador(id) {
  const j = jogadores.find(x => x.id === id);
  if (!j) return;
  const f = formJogador.elements;

  f.id.value = j.id;
  f.nome.value = j.nome;
  f.dataNascimento.value = paraInputData(j.dataNascimento);
  f.numeroCamisa.value = j.numeroCamisa ?? '';

  // posição que não está na lista (ex.: "Ponta") vira opção nova
  if (j.posicao && ![...f.posicao.options].some(o => o.value === j.posicao)) {
    f.posicao.insertAdjacentHTML('beforeend', `<option>${esc(j.posicao)}</option>`);
  }
  f.posicao.value = j.posicao || '';
  f.timeId.value = j.time ? j.time.id : '';

  document.getElementById('titulo-form-jogador').textContent = 'Editar jogador';
  esconderMensagem(msgJogador);
  formJogador.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

filtroTimeJogadores.addEventListener('change', desenharJogadores);
document.getElementById('limpar-jogador').addEventListener('click', limparFormJogador);

listaJogadores.addEventListener('click', async e => {
  const editar = e.target.closest('[data-editar-jogador]');
  const excluir = e.target.closest('[data-excluir-jogador]');

  if (editar) editarJogador(Number(editar.dataset.editarJogador));

  if (excluir) {
    const id = Number(excluir.dataset.excluirJogador);
    const j = jogadores.find(x => x.id === id);
    if (!window.confirm(`Excluir ${j ? j.nome : 'o jogador'}?`)) return;
    try {
      await api('/api/jogadores/' + id, { method: 'DELETE' });
      if (Number(formJogador.elements.id.value) === id) limparFormJogador();
      await carregarJogadores();
    } catch (erro) {
      alert(erro.message);
    }
  }
});

formJogador.addEventListener('submit', async e => {
  e.preventDefault();
  const f = formJogador.elements;
  const id = f.id.value;

  const corpo = {
    nome: f.nome.value.trim(),
    dataNascimento: f.dataNascimento.value,
    posicao: f.posicao.value,
    numeroCamisa: Number(f.numeroCamisa.value),
    timeId: Number(f.timeId.value)
  };

  try {
    await api(id ? '/api/jogadores/' + id : '/api/jogadores', {
      method: id ? 'PUT' : 'POST',
      body: corpo
    });
    const texto = id ? 'Jogador atualizado.' : 'Jogador cadastrado.';
    await carregarJogadores();
    limparFormJogador();
    mostrarMensagem(msgJogador, texto, 'ok');
  } catch (erro) {
    mostrarMensagem(msgJogador, erro.message);
  }
});

// =========================================================
// NOTÍCIAS
// =========================================================
const listaNoticias = document.getElementById('lista-noticias');
const formNoticia = document.getElementById('form-noticia');
const msgNoticia = document.getElementById('msg-noticia');
let noticias = [];

async function carregarNoticias() {
  try {
    noticias = await api('/api/noticias/administracao');
    listaNoticias.innerHTML = noticias.length ? noticias.map(n => `
      <div class="item-admin">
        <div class="info">
          <strong>${esc(n.titulo)}</strong>
          <small>${formatarData(n.dataPublicacao)}${n.timeRelacionado && n.timeRelacionado.nome ? ' · ' + esc(n.timeRelacionado.nome) : ''}</small>
        </div>
        <span class="selo ${n.publicada ? '' : 'rascunho'}">${n.publicada ? 'publicada' : 'rascunho'}</span>
        <div class="botoes">
          <button type="button" class="botao-sec" data-editar-noticia="${n.id}">Editar</button>
          <button type="button" class="botao-sec botao-perigo" data-excluir-noticia="${n.id}">Excluir</button>
        </div>
      </div>`).join('') : '<p class="vazio">Nenhuma notícia cadastrada.</p>';
  } catch (e) {
    listaNoticias.innerHTML = blocoErro(e);
  }
}

function limparFormNoticia() {
  formNoticia.reset();
  formNoticia.elements.id.value = '';
  formNoticia.elements.publicada.checked = true;
  document.getElementById('titulo-form-noticia').textContent = 'Nova notícia';
  esconderMensagem(msgNoticia);
}

function editarNoticia(id) {
  const n = noticias.find(x => x.id === id);
  if (!n) return;
  const f = formNoticia.elements;

  f.id.value = n.id;
  f.titulo.value = n.titulo || '';
  f.resumo.value = n.resumo || '';
  f.conteudo.value = n.conteudo || '';
  f.imagemUrl.value = n.imagemUrl || '';
  f.fonteUrl.value = n.fonteUrl || '';
  f.timeId.value = n.timeRelacionado ? n.timeRelacionado.id : '';
  f.dataPublicacao.value = paraInputDataHora(n.dataPublicacao);
  f.publicada.checked = !!n.publicada;

  document.getElementById('titulo-form-noticia').textContent = 'Editar notícia';
  esconderMensagem(msgNoticia);
  formNoticia.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

document.getElementById('limpar-noticia').addEventListener('click', limparFormNoticia);

listaNoticias.addEventListener('click', async e => {
  const editar = e.target.closest('[data-editar-noticia]');
  const excluir = e.target.closest('[data-excluir-noticia]');

  if (editar) editarNoticia(Number(editar.dataset.editarNoticia));

  if (excluir) {
    const id = Number(excluir.dataset.excluirNoticia);
    if (!window.confirm('Excluir esta notícia?')) return;
    try {
      await api('/api/noticias/' + id, { method: 'DELETE' });
      if (Number(formNoticia.elements.id.value) === id) limparFormNoticia();
      await carregarNoticias();
    } catch (erro) {
      alert(erro.message);
    }
  }
});

formNoticia.addEventListener('submit', async e => {
  e.preventDefault();
  const f = formNoticia.elements;
  const id = f.id.value;

  const corpo = {
    titulo: f.titulo.value.trim(),
    resumo: f.resumo.value.trim() || null,
    conteudo: f.conteudo.value,
    imagemUrl: f.imagemUrl.value.trim() || null,
    fonteUrl: f.fonteUrl.value.trim() || null,
    publicada: f.publicada.checked,
    dataPublicacao: f.dataPublicacao.value ? f.dataPublicacao.value + ':00' : null,
    timeRelacionado: f.timeId.value ? { id: Number(f.timeId.value) } : null
  };

  try {
    await api(id ? '/api/noticias/' + id : '/api/noticias', {
      method: id ? 'PUT' : 'POST',
      body: corpo
    });
    const texto = id ? 'Notícia atualizada.' : 'Notícia cadastrada.';
    await carregarNoticias();
    limparFormNoticia();
    mostrarMensagem(msgNoticia, texto, 'ok');
  } catch (erro) {
    mostrarMensagem(msgNoticia, erro.message);
  }
});

// =========================================================
// CAMPEONATO E CALENDÁRIO
// =========================================================
const formCampeonato = document.getElementById('form-campeonato');
const msgCampeonato = document.getElementById('msg-campeonato');
const formCalendario = document.getElementById('form-calendario');
const msgCalendario = document.getElementById('msg-calendario');

async function carregarCampeonato() {
  try {
    const campeonatos = await api('/api/campeonatos');
    const c = campeonatos[0];
    const f = formCampeonato.elements;

    if (c) {
      f.id.value = c.id;
      f.nome.value = c.nome || '';
      f.ano.value = c.ano || '';
      f.formato.value = c.formato || 'PONTOS_CORRIDOS';
      f.status.value = c.status || 'NAO_INICIADO';
      f.dataInicio.value = paraInputData(c.dataInicio);
      f.dataFim.value = paraInputData(c.dataFim);
      document.getElementById('titulo-form-campeonato').textContent = 'Editar campeonato';
    } else {
      f.ano.value = new Date().getFullYear();
      document.getElementById('titulo-form-campeonato').textContent = 'Cadastrar campeonato';
    }
  } catch (e) {
    mostrarMensagem(msgCampeonato, e.message);
  }
}

formCampeonato.addEventListener('submit', async e => {
  e.preventDefault();
  const f = formCampeonato.elements;
  const id = f.id.value;

  const corpo = {
    nome: f.nome.value.trim(),
    ano: Number(f.ano.value),
    formato: f.formato.value,
    status: f.status.value,
    dataInicio: f.dataInicio.value || null,
    dataFim: f.dataFim.value || null
  };

  try {
    await api(id ? '/api/campeonatos/' + id : '/api/campeonatos', {
      method: id ? 'PUT' : 'POST',
      body: corpo
    });
    await carregarCampeonato();
    mostrarMensagem(msgCampeonato, 'Campeonato salvo.', 'ok');
  } catch (erro) {
    mostrarMensagem(msgCampeonato, erro.message);
  }
});

formCalendario.addEventListener('submit', async e => {
  e.preventDefault();
  const id = formCampeonato.elements.id.value;

  if (!id) {
    mostrarMensagem(msgCalendario, 'Cadastre o campeonato antes de gerar o calendário.');
    return;
  }

  const data = formCalendario.elements.dataPrimeiraRodada.value;
  try {
    const resposta = await api(`/api/calendarios/campeonatos/${id}/gerar`, {
      method: 'POST',
      body: { dataPrimeiraRodada: data + ':00' }
    });
    mostrarMensagem(msgCalendario,
      `${resposta.mensagem} ${resposta.totalPartidas} partidas criadas.`, 'ok');
    rodadaAdmin = null;
    await carregarPartidas();
  } catch (erro) {
    mostrarMensagem(msgCalendario, erro.message);
  }
});

// =========================================================
// Início
// =========================================================
async function iniciar() {
  const usuario = await exigirLogin();
  if (!usuario) return;

  if (!ehAdmin(usuario)) {
    document.getElementById('sem-permissao').classList.remove('escondido');
    return;
  }

  document.getElementById('area-admin').classList.remove('escondido');

  const aba = location.hash.replace('#', '');
  if (['partidas', 'jogadores', 'noticias', 'campeonato'].includes(aba)) abrirAba(aba);

  try {
    times = await carregarTimes();
    preencherSelectTimes(filtroTimeJogadores);
    preencherSelectTimes(document.getElementById('select-time-jogador'));
    preencherSelectTimes(document.getElementById('select-time-noticia'));
  } catch (e) {
    // segue sem times; as listas mostram o erro de cada rota
  }

  // jogadores primeiro: o modal de finalizar precisa deles
  await carregarJogadores();
  carregarPartidas();
  carregarNoticias();
  carregarCampeonato();
}

iniciar();
